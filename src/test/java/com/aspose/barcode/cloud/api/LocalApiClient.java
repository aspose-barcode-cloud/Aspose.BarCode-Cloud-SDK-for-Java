package com.aspose.barcode.cloud.api;

import com.aspose.barcode.cloud.ApiClient;

/** An ApiClient that sends requests to a local server with a fixed access token. */
final class LocalApiClient extends ApiClient {

    LocalApiClient(String baseUrl) {
        super("unused-client-id", "unused-client-secret", baseUrl, baseUrl + "/connect/token");
        setAccessToken("fake-test-token");
    }
}
