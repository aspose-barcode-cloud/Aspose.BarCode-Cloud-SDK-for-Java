package com.aspose.barcode.cloud.api;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A loopback HTTP server that answers every request with the same canned response. */
final class LocalHttpServer implements AutoCloseable {

    private static final byte[] PNG_BYTES = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final String BARCODE_LIST_JSON =
            "{\"barcodes\":[{\"barcodeValue\":\"local-value\",\"type\":\"QR\"}]}";

    private final HttpServer server;
    private final List<String> requestPaths = Collections.synchronizedList(new ArrayList<>());

    private LocalHttpServer(String contentType, byte[] body) throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext(
                "/",
                exchange -> {
                    requestPaths.add(exchange.getRequestURI().getPath());
                    try (InputStream request = exchange.getRequestBody()) {
                        request.readAllBytes();
                    }
                    exchange.getResponseHeaders().set("Content-Type", contentType);
                    exchange.sendResponseHeaders(200, body.length);
                    try (OutputStream response = exchange.getResponseBody()) {
                        response.write(body);
                    }
                });
        server.start();
    }

    /** Start a server that returns a PNG image, as the generate operations do. */
    static LocalHttpServer png() throws IOException {
        return new LocalHttpServer("image/png", PNG_BYTES.clone());
    }

    /** Start a server that returns a barcode list, as the recognize and scan operations do. */
    static LocalHttpServer barcodeList() throws IOException {
        return new LocalHttpServer(
                "application/json", BARCODE_LIST_JSON.getBytes(StandardCharsets.UTF_8));
    }

    /** The base URL to pass to {@link LocalApiClient}. */
    String baseUrl() {
        InetSocketAddress address = server.getAddress();
        return "http://" + address.getAddress().getHostAddress() + ":" + address.getPort();
    }

    /** The paths of the requests received so far. */
    List<String> requestPaths() {
        synchronized (requestPaths) {
            return new ArrayList<>(requestPaths);
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
