package InterfaceAdapter.SpotifyAuthorization.CompleteSpotifyAuth;

import UseCases.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthInputBoundary;
import UseCases.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthInputData;

public class CompleteSpotifyAuthController {
    private final CompleteSpotifyAuthInputBoundary interactor;

    public CompleteSpotifyAuthController(CompleteSpotifyAuthInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String code, String returnedState, String expectedState) {
        interactor.execute(new CompleteSpotifyAuthInputData(code, returnedState, expectedState));
    }
}
