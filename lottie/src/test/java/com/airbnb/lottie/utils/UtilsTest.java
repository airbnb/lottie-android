package com.airbnb.lottie.utils;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;

public class UtilsTest {
  @Test
  public void clampBitmapSizeLeavesNormalDimensionsUnchanged() {
    int[] size = Utils.clampBitmapSize(1920, 1080);
    assertThat(size[0], is(1920));
    assertThat(size[1], is(1080));
  }

  @Test
  public void clampBitmapSizeLeavesDimensionsAtTheCapUnchanged() {
    int[] size = Utils.clampBitmapSize(10000, 5000);
    assertThat(size[0], is(10000));
    assertThat(size[1], is(5000));
  }

  @Test
  public void clampBitmapSizeCapsAttackerControlledDimensions() {
    // A 692-byte .lottie file declaring a 100000x100000 image asset used to request
    // a 40 GB ARGB_8888 allocation in Bitmap.createScaledBitmap.
    int[] size = Utils.clampBitmapSize(100000, 100000);
    assertThat(size[0], is(7071));
    assertThat(size[1], is(7071));
    assertThat((long) size[0] * (long) size[1] <= Utils.MAX_BITMAP_PIXELS, is(true));
  }

  @Test
  public void clampBitmapSizeCapsExtremeAspectRatios() {
    int[] wide = Utils.clampBitmapSize(Integer.MAX_VALUE, 2);
    assertThat((long) wide[0] * (long) wide[1] <= Utils.MAX_BITMAP_PIXELS, is(true));
    assertThat(wide[1], is(1));

    int[] tall = Utils.clampBitmapSize(1, Integer.MAX_VALUE);
    assertThat((long) tall[0] * (long) tall[1] <= Utils.MAX_BITMAP_PIXELS, is(true));
    assertThat(tall[0], is(1));
  }

  @Test
  public void clampBitmapSizeLeavesNonPositiveDimensionsUnchanged() {
    int[] size = Utils.clampBitmapSize(0, 100);
    assertThat(size[0], is(0));
    assertThat(size[1], is(100));
  }
}
