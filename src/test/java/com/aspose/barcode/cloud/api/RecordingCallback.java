package com.aspose.barcode.cloud.api;

import static org.junit.Assert.assertTrue;

import com.aspose.barcode.cloud.ApiCallback;
import com.aspose.barcode.cloud.ApiException;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** An ApiCallback that records the outcome of an asynchronous call for a test to check. */
final class RecordingCallback<T> implements ApiCallback<T> {

    private static final long TIMEOUT_SECONDS = 10;

    private final CountDownLatch finished = new CountDownLatch(1);
    private volatile T result;
    private volatile ApiException failure;
    private volatile boolean downloadDone;

    @Override
    public void onFailure(ApiException e, int statusCode, Map<String, List<String>> headers) {
        failure = e;
        finished.countDown();
    }

    @Override
    public void onSuccess(T result, int statusCode, Map<String, List<String>> headers) {
        this.result = result;
        finished.countDown();
    }

    @Override
    public void onUploadProgress(long bytesWritten, long contentLength, boolean done) {}

    @Override
    public void onDownloadProgress(long bytesRead, long contentLength, boolean done) {
        if (done) {
            downloadDone = true;
        }
    }

    /**
     * Wait for the call to finish and return its result.
     *
     * @return The value passed to onSuccess
     * @throws ApiException The exception passed to onFailure
     * @throws InterruptedException If the wait is interrupted
     */
    T awaitResult() throws ApiException, InterruptedException {
        assertTrue(
                "the call did not finish in " + TIMEOUT_SECONDS + " s",
                finished.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        if (failure != null) {
            throw failure;
        }
        return result;
    }

    /** Whether onDownloadProgress reported the end of the response body. */
    boolean isDownloadDone() {
        return downloadDone;
    }
}
