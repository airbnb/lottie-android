package com.airbnb.lottie.model.layer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import com.airbnb.lottie.BaseTest;
import com.airbnb.lottie.LottieComposition;
import com.airbnb.lottie.LottieCompositionFactory;
import com.airbnb.lottie.LottieDrawable;
import com.airbnb.lottie.parser.LayerParser;

import org.junit.Test;

public class TrackMatteTest extends BaseTest {

  private static final String TRANSFORM =
      "\"ks\":{\"o\":{\"a\":0,\"k\":100},\"r\":{\"a\":0,\"k\":0},\"p\":{\"a\":0,\"k\":[50,50,0]},"
          + "\"a\":{\"a\":0,\"k\":[0,0,0]},\"s\":{\"a\":0,\"k\":[100,100,100]}}";

  private static String layer(String extra) {
    return "{\"ddd\":0,\"ty\":4,\"sr\":1," + TRANSFORM + ",\"ao\":0,\"shapes\":[],"
        + "\"ip\":0,\"op\":25,\"st\":0,\"bm\":0," + extra + "}";
  }

  private static String composition(String layers) {
    return "{\"v\":\"5.12.1\",\"fr\":25,\"ip\":0,\"op\":25,\"w\":200,\"h\":100,\"assets\":[],"
        + "\"layers\":[" + layers + "]}";
  }

  private static CompositionLayer compositionLayer(String json) {
    LottieComposition composition =
        LottieCompositionFactory.fromJsonStringSync(json, null).getValue();
    assertNotNull(composition);
    return new CompositionLayer(
        new LottieDrawable(), LayerParser.parse(composition), composition.getLayers(),
        composition);
  }

  @Test
  public void sharedMatteReferencedByTpIsResolvedAndNotDrawn() {
    // The matte (ind 3, td 1) sits above two layers that both reference it with tp.
    // Neither matted layer is adjacent to it in the old sense for the second one.
    String json = composition(
        layer("\"ind\":3,\"nm\":\"clip\",\"td\":1") + ","
            + layer("\"ind\":1,\"nm\":\"left\",\"tt\":1,\"tp\":3") + ","
            + layer("\"ind\":2,\"nm\":\"right\",\"tt\":1,\"tp\":3"));

    CompositionLayer compositionLayer = compositionLayer(json);

    assertEquals(2, compositionLayer.getLayers().size());
    BaseLayer first = compositionLayer.getLayers().get(0);
    BaseLayer second = compositionLayer.getLayers().get(1);
    assertNotNull(first.getMatteLayer());
    assertEquals(3, first.getMatteLayer().getLayerModel().getId());
    assertSame(first.getMatteLayer(), second.getMatteLayer());
  }

  @Test
  public void matteWithoutTpFallsBackToLayerAbove() {
    String json = composition(
        layer("\"ind\":2,\"nm\":\"matte\"") + ","
            + layer("\"ind\":1,\"nm\":\"matted\",\"tt\":1"));

    CompositionLayer compositionLayer = compositionLayer(json);

    assertEquals(1, compositionLayer.getLayers().size());
    BaseLayer matted = compositionLayer.getLayers().get(0);
    assertNotNull(matted.getMatteLayer());
    assertEquals(2, matted.getMatteLayer().getLayerModel().getId());
  }

  @Test
  public void unresolvableTpFallsBackToLayerAbove() {
    String json = composition(
        layer("\"ind\":2,\"nm\":\"matte\",\"td\":1") + ","
            + layer("\"ind\":1,\"nm\":\"matted\",\"tt\":1,\"tp\":99"));

    CompositionLayer compositionLayer = compositionLayer(json);

    assertEquals(1, compositionLayer.getLayers().size());
    BaseLayer matted = compositionLayer.getLayers().get(0);
    assertNotNull(matted.getMatteLayer());
    assertEquals(2, matted.getMatteLayer().getLayerModel().getId());
  }
}
