package SpotifyApi;

import java.net.URI;

public class SpotifyConfig {
    private static final String DEFAULT_CLIENT_ID = "b35d82ba6c844a83b07b3cb18628601e";
    private static final String DEFAULT_REDIRECT_URI = "http://127.0.0.1:8888/callback";

    private final String clientId;
    private final URI redirectUri;

    public SpotifyConfig() {
        this(System.getenv().getOrDefault("SPOTIFY_CLIENT_ID", DEFAULT_CLIENT_ID),
                URI.create(System.getenv().getOrDefault("SPOTIFY_REDIRECT_URI", DEFAULT_REDIRECT_URI)));
    }

    public SpotifyConfig(String clientId, URI redirectUri) {
        if (clientId == null || clientId.trim().isEmpty()) {
            throw new IllegalArgumentException("SPOTIFY_CLIENT_ID must be configured.");
        }
        if (redirectUri == null) {
            throw new IllegalArgumentException("Spotify redirect URI must be configured.");
        }
        this.clientId = clientId;
        this.redirectUri = redirectUri;
    }

    public String getClientId() {
        return clientId;
    }

    public URI getRedirectUri() {
        return redirectUri;
    }
}
