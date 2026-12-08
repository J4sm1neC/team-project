package InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth;

import InterfaceAdapter.State;

public class InitiateSpotifyAuthState implements State {
    private String authorizationUrl;
    private String state;
    private String errorMessage;

    public String getAuthorizationUrl() {
        return authorizationUrl;
    }

    public void setAuthorizationUrl(String authorizationUrl) {
        this.authorizationUrl = authorizationUrl;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
