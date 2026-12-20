package com.airbnb.lottie.network;

import androidx.annotation.NonNull;
import androidx.annotation.RestrictTo;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

@RestrictTo(RestrictTo.Scope.LIBRARY)
public class DefaultLottieNetworkFetcher implements LottieNetworkFetcher {

  // Without timeouts HttpURLConnection defaults to waiting forever, so a server that accepts
  // the connection and then never responds would pin a LottieTask worker thread indefinitely.
  static final int CONNECT_TIMEOUT_MS = 15_000;
  static final int READ_TIMEOUT_MS = 15_000;

  @Override
  @NonNull
  public LottieFetchResult fetchSync(@NonNull String url) throws IOException {
    final HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
    connection.setRequestMethod("GET");
    connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
    connection.setReadTimeout(READ_TIMEOUT_MS);
    connection.connect();
    return new DefaultLottieFetchResult(connection);
  }
}
