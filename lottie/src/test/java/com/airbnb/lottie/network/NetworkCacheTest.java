package com.airbnb.lottie.network;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.IsNot.not;

public class NetworkCacheTest {

  @Test
  public void testFilenameForUrlDistinguishesUrlsThatOnlyDifferInSeparators() {
    // These two urls used to collapse onto the same cache file because every
    // non-word character was stripped before the filename was built.
    String first = NetworkCache.filenameForUrl(
        "https://static.my-cdn.com/animations/welcome.json", FileExtension.JSON, false);
    String second = NetworkCache.filenameForUrl(
        "https://static.mycdn.com/animations/welcome.json", FileExtension.JSON, false);
    assertThat(first, not(equalTo(second)));
  }

  @Test
  public void testFilenameForUrlDistinguishesQueryAndPathSeparators() {
    String first = NetworkCache.filenameForUrl(
        "https://example.com/animations/welcome.json?v=1", FileExtension.JSON, false);
    String second = NetworkCache.filenameForUrl(
        "https://example.com/animations/welcome.jsonv1", FileExtension.JSON, false);
    assertThat(first, not(equalTo(second)));
  }

  @Test
  public void testFilenameForUrlIsStableAndKeepsExtension() {
    String url = "https://example.com/animations/welcome.json";
    assertThat(NetworkCache.filenameForUrl(url, FileExtension.JSON, false),
        equalTo(NetworkCache.filenameForUrl(url, FileExtension.JSON, false)));
    assertThat(NetworkCache.filenameForUrl(url, FileExtension.JSON, false).endsWith(".json"),
        equalTo(true));
    assertThat(NetworkCache.filenameForUrl(url, FileExtension.ZIP, true).endsWith(".temp.zip"),
        equalTo(true));
  }

  @Test
  public void testFilenameForUrlStaysWithinFilenameLimitForLongUrls() {
    StringBuilder url = new StringBuilder("https://example.com/");
    for (int i = 0; i < 100; i++) {
      url.append("very/long/path/segment/");
    }
    url.append("welcome.json");
    String filename = NetworkCache.filenameForUrl(url.toString(), FileExtension.JSON, false);
    assertThat(filename.length() <= 255, equalTo(true));
  }
}
