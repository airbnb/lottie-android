package com.airbnb.lottie.compose

import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.LottieTask
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.util.concurrent.Executor

@RunWith(RobolectricTestRunner::class)
class LottieCompositionExecutorTest {

    private val originalExecutor = LottieTask.EXECUTOR
    private val originalProperty = System.getProperty(LottieTask.DIRECT_EXECUTOR_PROPERTY_NAME)

    @Before
    fun setup() {
        System.setProperty(LottieTask.DIRECT_EXECUTOR_PROPERTY_NAME, "true")
        LottieTask.EXECUTOR = Executor(Runnable::run)
        LottieCompositionFactory.clearCache(RuntimeEnvironment.getApplication())
    }

    @After
    fun teardown() {
        LottieTask.EXECUTOR = originalExecutor
        if (originalProperty == null) {
            System.clearProperty(LottieTask.DIRECT_EXECUTOR_PROPERTY_NAME)
        } else {
            System.setProperty(LottieTask.DIRECT_EXECUTOR_PROPERTY_NAME, originalProperty)
        }
    }

    @Test
    fun testDirectExecutorLoadsEmbeddedImagesWithoutLeavingTheCaller() = runTest {
        val context = RuntimeEnvironment.getApplication()
        val composition = async {
            lottieComposition(context, LottieCompositionSpec.JsonString(CompositionFixtures.EmbeddedImage))
        }

        runCurrent()

        assertTrue(composition.isCompleted)
        assertNotNull(composition.getCompleted().images.values.single().bitmap)
    }
}
