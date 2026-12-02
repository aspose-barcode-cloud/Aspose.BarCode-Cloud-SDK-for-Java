package com.aspose.barcode.cloud;

import static org.junit.Assert.*;

import okhttp3.Interceptor;
import okhttp3.logging.HttpLoggingInterceptor;

import org.junit.Test;

public class ApiClientHttpClientTest {

    @Test
    public void setReadTimeoutKeepsDebugLogging() {
        ApiClient client = new ApiClient("fake-token");
        client.setDebugging(true);

        client.setReadTimeout(1234);

        assertTrue(client.isDebugging());
        assertTrue(hasLoggingInterceptor(client));
        assertEquals(1234, client.getReadTimeout());
    }

    @Test
    public void setDebuggingKeepsReadTimeout() {
        ApiClient client = new ApiClient("fake-token");
        client.setReadTimeout(1234);

        client.setDebugging(true);
        assertTrue(hasLoggingInterceptor(client));
        assertEquals(1234, client.getReadTimeout());

        client.setDebugging(false);
        assertFalse(hasLoggingInterceptor(client));
        assertEquals(1234, client.getReadTimeout());
    }

    @Test
    public void constructorUsesGivenReadTimeout() {
        assertEquals(5_000, new ApiClient(5_000L).getReadTimeout());
        assertEquals(60_000, new ApiClient("fake-token").getReadTimeout());
    }

    private static boolean hasLoggingInterceptor(ApiClient client) {
        for (Interceptor interceptor : client.getHttpClient().interceptors()) {
            if (interceptor instanceof HttpLoggingInterceptor) {
                return true;
            }
        }
        return false;
    }
}
