package com.airbnb.lottie.network;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class NetworkCacheTest {

  @Rule public TemporaryFolder temporaryFolder = new TemporaryFolder();

  private NetworkCache newCache() {
    File cacheDir = temporaryFolder.getRoot();
    return new NetworkCache(() -> cacheDir);
  }

  @Test
  public void writeTempCacheFileWritesBodyUnderLimit() throws IOException {
    byte[] body = new byte[2048];
    File file = newCache().writeTempCacheFile(
        "https://example.com/animation.json", new ByteArrayInputStream(body), FileExtension.JSON, 4096);
    assertTrue(file.exists());
    assertEquals(body.length, Files.readAllBytes(file.toPath()).length);
  }

  @Test
  public void writeTempCacheFileRejectsBodyOverLimitAndDeletesPartialFile() throws IOException {
    NetworkCache cache = newCache();
    try {
      cache.writeTempCacheFile(
          "https://example.com/animation.json",
          new ByteArrayInputStream(new byte[8192]),
          FileExtension.JSON,
          4096);
      fail("Expected IOException for a download over the size limit");
    } catch (IOException expected) {
      assertTrue(expected.getMessage().contains("exceeds maximum size"));
    }
    File[] leftovers = temporaryFolder.getRoot().listFiles();
    assertTrue(leftovers == null || leftovers.length == 0);
  }

  @Test
  public void defaultFetcherSetsFiniteTimeouts() {
    assertTrue(DefaultLottieNetworkFetcher.CONNECT_TIMEOUT_MS > 0);
    assertTrue(DefaultLottieNetworkFetcher.READ_TIMEOUT_MS > 0);
  }
}
