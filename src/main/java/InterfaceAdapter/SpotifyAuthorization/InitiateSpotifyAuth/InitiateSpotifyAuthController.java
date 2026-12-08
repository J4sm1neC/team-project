package InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth;

import UseCases.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthInputBoundary;
import UseCases.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthInputData;

public class InitiateSpotifyAuthController {
    private final InitiateSpotifyAuthInputBoundary interactor;

    public InitiateSpotifyAuthController(InitiateSpotifyAuthInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String userId) {
        interactor.execute(new InitiateSpotifyAuthInputData(userId));
    }
}
