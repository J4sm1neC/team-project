package SpotifyApi;

import InterfaceAdapter.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthController;
import InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthViewModel;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class SpotifyAuthorizationCallbackServer {
    private static final Logger LOGGER =
            Logger.getLogger(SpotifyAuthorizationCallbackServer.class.getName());

    private final HttpServer server;
    private final CompleteSpotifyAuthController controller;
    private final InitiateSpotifyAuthViewModel initiateAuthViewModel;

    public SpotifyAuthorizationCallbackServer(
            CompleteSpotifyAuthController controller,
            InitiateSpotifyAuthViewModel initiateAuthViewModel) throws IOException {
        this.controller = controller;
        this.initiateAuthViewModel = initiateAuthViewModel;
        this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8888), 0);
        this.server.createContext("/callback", this::handleCallback);
    }

    public void start() {
        server.start();
    }

    private void handleCallback(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            respond(exchange, 405, "Spotify authorization callback requires GET.");
            return;
        }

        Map<String, String> parameters;
        try {
            parameters = parseQuery(exchange.getRequestURI().getRawQuery());
        } catch (IllegalArgumentException exception) {
            respond(exchange, 400, "Invalid Spotify authorization callback.");
            return;
        }

        String error = parameters.get("error");
        if (error != null) {
            respond(exchange, 400, "Spotify authorization was not completed: " + error);
            return;
        }

        String code = parameters.get("code");
        String returnedState = parameters.get("state");
        String expectedState = initiateAuthViewModel.getState().getState();
        if (code == null || returnedState == null || expectedState == null) {
            respond(exchange, 400, "Spotify callback is missing authorization details.");
            return;
        }

        try {
            controller.execute(code, returnedState, expectedState);
            respond(exchange, 200, "Spotify login completed. You may return to the application.");
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Spotify authorization callback failed.", exception);
            String detail = exception.getMessage();
            if (detail == null || detail.trim().isEmpty()) {
                detail = exception.getClass().getSimpleName();
            }
            respond(exchange, 500, "Spotify login could not be completed: " + detail
                    + ". Check the application console for details.");
        }
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> parameters = new HashMap<>();
        if (query == null || query.isEmpty()) {
            return parameters;
        }
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length == 2
                    ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                    : "";
            if (parameters.putIfAbsent(key, value) != null) {
                throw new IllegalArgumentException("Duplicate callback parameter.");
            }
        }
        return parameters;
    }

    private static void respond(HttpExchange exchange, int status, String message) throws IOException {
        byte[] response = ("<!doctype html><html><body><p>" + escapeHtml(message)
                + "</p></body></html>").getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(status, response.length);
        try (java.io.OutputStream body = exchange.getResponseBody()) {
            body.write(response);
        }
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
