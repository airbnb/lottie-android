package com.airbnb.lottie;

import android.content.Context;
import android.content.ContextWrapper;
import com.airbnb.lottie.model.LottieCompositionCache;
import com.airbnb.lottie.network.LottieFetchResult;
import com.airbnb.lottie.network.LottieNetworkFetcher;

import com.airbnb.lottie.parser.moshi.JsonReader;
import org.junit.Before;
import org.junit.Test;
import org.robolectric.RuntimeEnvironment;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertNotSame;
import static junit.framework.Assert.assertNull;
import static junit.framework.Assert.assertTrue;
import static okio.Okio.buffer;
import static okio.Okio.source;
import static org.junit.Assert.assertNotEquals;

import okio.Source;

@SuppressWarnings("ReferenceEquality")
public class LottieCompositionFactoryTest extends BaseTest {
    private static final String JSON = "{\"v\":\"4.11.1\",\"fr\":60,\"ip\":0,\"op\":180,\"w\":300,\"h\":300,\"nm\":\"Comp 1\",\"ddd\":0,\"assets\":[]," +
            "\"layers\":[{\"ddd\":0,\"ind\":1,\"ty\":4,\"nm\":\"Shape Layer 1\",\"sr\":1,\"ks\":{\"o\":{\"a\":0,\"k\":100,\"ix\":11},\"r\":{\"a\":0," +
            "\"k\":0,\"ix\":10},\"p\":{\"a\":0,\"k\":[150,150,0],\"ix\":2},\"a\":{\"a\":0,\"k\":[0,0,0],\"ix\":1},\"s\":{\"a\":0,\"k\":[100,100,100]," +
            "\"ix\":6}},\"ao\":0,\"shapes\":[{\"ty\":\"rc\",\"d\":1,\"s\":{\"a\":0,\"k\":[100,100],\"ix\":2},\"p\":{\"a\":0,\"k\":[0,0],\"ix\":3}," +
            "\"r\":{\"a\":0,\"k\":0,\"ix\":4},\"nm\":\"Rectangle Path 1\",\"mn\":\"ADBE Vector Shape - Rect\",\"hd\":false},{\"ty\":\"fl\"," +
            "\"c\":{\"a\":0,\"k\":[0.928262987324,0,0,1],\"ix\":4},\"o\":{\"a\":0,\"k\":100,\"ix\":5},\"r\":1,\"nm\":\"Fill 1\",\"mn\":\"ADBE Vector " +
            "Graphic - Fill\",\"hd\":false}],\"ip\":0,\"op\":180,\"st\":0,\"bm\":0}]}";

    private static final String NOT_JSON = "not json";

    @Before
    public void setup() {
        LottieCompositionCache.getInstance().clear();
        LottieCompositionCache.getInstance().resize(20);
    }

    @Test
    public void testLoadJsonString() {
        LottieResult<LottieComposition> result = LottieCompositionFactory.fromJsonStringSync(JSON, "json");
        assertNull(result.getException());
        assertNotNull(result.getValue());
    }

  @Test
  public void testLoadJsonStringHitsCache() {
    LottieResult<LottieComposition> result1 = LottieCompositionFactory.fromJsonStringSync(JSON, "json");
    LottieResult<LottieComposition> result2 = LottieCompositionFactory.fromJsonStringSync(JSON, "json");
    assertEquals(result1, result2);
  }

  @Test
  public void testLoadDifferentJsonStringsDoesntHitsCache() {
    LottieResult<LottieComposition> result1 = LottieCompositionFactory.fromJsonStringSync(JSON, "jso1");
    LottieResult<LottieComposition> result2 = LottieCompositionFactory.fromJsonStringSync(JSON, "json2");
    assertNotEquals(result1, result2);
  }

    @Test
    public void testLoadInvalidJsonString() {
        LottieResult<LottieComposition> result = LottieCompositionFactory.fromJsonStringSync(NOT_JSON, "not_json");
        assertNotNull(result.getException());
        assertNull(result.getValue());
    }

    @Test
    public void testLoadJsonSource() {
        Source source = source(new ByteArrayInputStream(JSON.getBytes()));
        LottieResult<LottieComposition> result = LottieCompositionFactory.fromJsonSourceSync(source, "json");
        assertNull(result.getException());
        assertNotNull(result.getValue());
    }

    @Test
    public void testLoadJsonReader() {
        JsonReader reader = JsonReader.of(buffer(source(new ByteArrayInputStream(JSON.getBytes()))));
        LottieResult<LottieComposition> result = LottieCompositionFactory.fromJsonReaderSync(reader, "json");
        assertNull(result.getException());
        assertNotNull(result.getValue());
    }

    @Test
    public void testLoadInvalidJsonReader() {
        JsonReader reader = JsonReader.of(buffer(source(new ByteArrayInputStream(NOT_JSON.getBytes()))));
        LottieResult<LottieComposition> result = LottieCompositionFactory.fromJsonReaderSync(reader, "json");
        assertNotNull(result.getException());
        assertNull(result.getValue());
    }

    @Test
    public void testLoadInvalidAssetName() {
        LottieResult<LottieComposition> result = LottieCompositionFactory.fromAssetSync(RuntimeEnvironment.application, "square2.json");
        assertEquals(FileNotFoundException.class, result.getException().getClass());
        assertNull(result.getValue());
    }

    @Test
    public void testNonJsonAssetFile() {
        LottieResult<LottieComposition> result = LottieCompositionFactory.fromAssetSync(RuntimeEnvironment.application, "not_json.txt");
        assertNotNull(result.getException());
        assertNull(result.getValue());
    }

    @Test
    public void testLoadInvalidRawResName() {
        LottieResult<LottieComposition> result = LottieCompositionFactory.fromRawResSync(RuntimeEnvironment.application, 0);
        assertNotNull(result.getException());
        assertNull(result.getValue());
    }

    @Test
    public void testNullMultipleTimesAsync() {
        JsonReader reader = JsonReader.of(buffer(source(getNeverCompletingInputStream())));
        LottieTask<LottieComposition> task1 = LottieCompositionFactory.fromJsonReader(reader, null);
        LottieTask<LottieComposition> task2 = LottieCompositionFactory.fromJsonReader(reader, null);
        assertNotSame(task1, task2);
    }

    @Test
    public void testNullMultipleTimesSync() {
        JsonReader reader = JsonReader.of(buffer(source(getNeverCompletingInputStream())));
        LottieResult<LottieComposition> task1 = LottieCompositionFactory.fromJsonReaderSync(reader, null);
        LottieResult<LottieComposition> task2 = LottieCompositionFactory.fromJsonReaderSync(reader, null);
        assertNotSame(task1, task2);
    }

    @Test
    public void testZeroCacheWorks() {
        JsonReader reader = JsonReader.of(buffer(source(getNeverCompletingInputStream())));
        LottieCompositionFactory.setMaxCacheSize(1);
        LottieResult<LottieComposition> taskFoo1 = LottieCompositionFactory.fromJsonReaderSync(reader, "foo");
        LottieResult<LottieComposition> taskFoo2 = LottieCompositionFactory.fromJsonReaderSync(reader, "foo");
        assertNotSame(taskFoo1, taskFoo2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCannotSetCacheSizeToZero() {
        LottieCompositionFactory.setMaxCacheSize(0);
    }

    @Test
    public void testFromUrlResolvesApplicationContextBeforeBackgroundExecution() {
        Executor originalExecutor = LottieTask.EXECUTOR;
        List<Runnable> pendingTasks = new ArrayList<>();
        AtomicInteger activityAppContextCalls = new AtomicInteger(0);
        AtomicInteger appContextCalls = new AtomicInteger(0);
        Context trackingAppContext = new ContextWrapper(RuntimeEnvironment.application) {
            @Override
            public Context getApplicationContext() {
                appContextCalls.incrementAndGet();
                return this;
            }
        };
        Context activityContext = new ContextWrapper(RuntimeEnvironment.application) {
            @Override
            public Context getApplicationContext() {
                activityAppContextCalls.incrementAndGet();
                return trackingAppContext;
            }
        };
        LottieNetworkFetcher fakeFetcher = url -> new LottieFetchResult() {
            @Override public boolean isSuccessful() { return true; }
            @Override public InputStream bodyByteStream() { return new ByteArrayInputStream(JSON.getBytes()); }
            @Override public String contentType() { return "application/json"; }
            @Override public String error() { return null; }
            @Override public void close() {}
        };
        try {
            LottieTask.EXECUTOR = pendingTasks::add;
            L.setFetcher(fakeFetcher);
            LottieTask<LottieComposition> task =
                    LottieCompositionFactory.fromUrl(activityContext, "https://example.com/test.json", null);
            assertEquals(1, activityAppContextCalls.get());
            assertEquals(1, pendingTasks.size());

            pendingTasks.get(0).run();
            assertEquals(1, activityAppContextCalls.get());
            assertNotNull(task.getResult());
            assertNotNull(task.getResult().getValue());
        } finally {
            LottieTask.EXECUTOR = originalExecutor;
            L.setFetcher(null);
        }
    }

    @Test
    public void testFromUrlFallsBackToContextWhenApplicationContextIsNull() {
        Executor originalExecutor = LottieTask.EXECUTOR;
        Context nullAppContext = new ContextWrapper(RuntimeEnvironment.application) {
            @Override
            public Context getApplicationContext() {
                return null;
            }
        };
        LottieNetworkFetcher fakeFetcher = url -> new LottieFetchResult() {
            @Override public boolean isSuccessful() { return true; }
            @Override public InputStream bodyByteStream() { return new ByteArrayInputStream(JSON.getBytes()); }
            @Override public String contentType() { return "application/json"; }
            @Override public String error() { return null; }
            @Override public void close() {}
        };
        try {
            LottieTask.EXECUTOR = Runnable::run;
            L.setNetworkCacheEnabled(false);
            L.setFetcher(fakeFetcher);
            LottieTask<LottieComposition> task =
                    LottieCompositionFactory.fromUrl(nullAppContext, "https://example.com/null_app_ctx.json", null);
            assertNotNull(task.getResult());
            assertNotNull(task.getResult().getValue());
            assertTrue(task.getResult().getException() == null);
        } finally {
            LottieTask.EXECUTOR = originalExecutor;
            L.setNetworkCacheEnabled(true);
            L.setFetcher(null);
        }
    }

    private static InputStream getNeverCompletingInputStream() {
        return new InputStream() {
            @Override public int read() throws IOException {
                return 100;
            }
        };
    }
}
