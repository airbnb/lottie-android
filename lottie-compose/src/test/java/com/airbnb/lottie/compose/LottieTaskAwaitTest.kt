package com.airbnb.lottie.compose

import android.os.Looper
import com.airbnb.lottie.LottieResult
import com.airbnb.lottie.LottieTask
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import java.util.concurrent.Callable
import java.util.concurrent.Executor

@RunWith(RobolectricTestRunner::class)
class LottieTaskAwaitTest {

    @Test
    fun await_alreadySucceededTask_removesAllListeners() = runTest {
        val task = LottieTask(Looper.getMainLooper(), "value")

        val result = task.await()

        assertEquals("value", result)
        assertListenersEmpty(task)
    }

    @Test
    fun await_alreadyFailedTask_removesAllListeners() = runTest {
        val expected = IllegalStateException("boom")
        val task = createManualTask { LottieResult<String>(expected) }.also { (_, run) ->
            run()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
        }.first

        try {
            task.await()
            fail("Expected exception")
        } catch (e: IllegalStateException) {
            assertEquals("boom", e.message)
        }
        assertListenersEmpty(task)
    }

    @Test
    fun await_asyncSuccess_removesAllListeners() = runTest {
        val (task, complete) = createManualTask { LottieResult("async-value") }

        val deferred = async(start = CoroutineStart.UNDISPATCHED) { task.await() }
        complete()
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        assertEquals("async-value", deferred.await())
        assertListenersEmpty(task)
    }

    @Test
    fun await_asyncFailure_removesAllListeners() = runTest {
        val expected = IllegalArgumentException("async-error")
        val (task, complete) = createManualTask { LottieResult<String>(expected) }

        supervisorScope {
            val deferred = async(start = CoroutineStart.UNDISPATCHED) { task.await() }
            complete()
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            try {
                deferred.await()
                fail("Expected exception")
            } catch (e: IllegalArgumentException) {
                assertEquals("async-error", e.message)
            }
        }
        assertListenersEmpty(task)
    }

    @Test
    fun await_cancelledWhileSuspended_removesAllListeners() = runTest {
        val (task, _) = createManualTask { LottieResult("never-runs") }

        val deferred = async(start = CoroutineStart.UNDISPATCHED) { task.await() }
        deferred.cancel()

        try {
            deferred.await()
            fail("Expected CancellationException")
        } catch (_: CancellationException) {
            // Expected.
        }
        assertListenersEmpty(task)
    }

    @Test
    fun await_preCancelledCoroutine_doesNotRetainListeners() = runTest {
        val (task, _) = createManualTask { LottieResult("never-runs") }
        var enteredAwait = false

        val deferred = async(start = CoroutineStart.UNDISPATCHED) {
            coroutineContext.cancel()
            enteredAwait = true
            task.await()
        }

        try {
            deferred.await()
            fail("Expected CancellationException")
        } catch (_: CancellationException) {
            // Expected.
        }
        assertTrue(enteredAwait)
        assertListenersEmpty(task)
    }

    private fun <T> createManualTask(callable: Callable<LottieResult<T>>): Pair<LottieTask<T>, () -> Unit> {
        val originalExecutor = LottieTask.EXECUTOR
        val pending = mutableListOf<Runnable>()
        LottieTask.EXECUTOR = Executor { pending.add(it) }
        val task = try {
            LottieTask(Looper.getMainLooper(), callable)
        } finally {
            LottieTask.EXECUTOR = originalExecutor
        }
        return task to { pending.forEach(Runnable::run) }
    }

    private fun assertListenersEmpty(task: LottieTask<*>) {
        val successField = LottieTask::class.java.getDeclaredField("successListeners").apply {
            isAccessible = true
        }
        val failureField = LottieTask::class.java.getDeclaredField("failureListeners").apply {
            isAccessible = true
        }
        val successListeners = successField.get(task) as Set<*>
        val failureListeners = failureField.get(task) as Set<*>
        assertTrue("Expected successListeners to be empty, was $successListeners", successListeners.isEmpty())
        assertTrue("Expected failureListeners to be empty, was $failureListeners", failureListeners.isEmpty())
    }
}
