package InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth;

import UseCases.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthOutputBoundary;
import UseCases.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthOutputData;

public class InitiateSpotifyAuthPresenter implements InitiateSpotifyAuthOutputBoundary {
    private final InitiateSpotifyAuthViewModel viewModel;

    public InitiateSpotifyAuthPresenter(InitiateSpotifyAuthViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(InitiateSpotifyAuthOutputData outputData) {
        InitiateSpotifyAuthState state = viewModel.getState();
        state.setAuthorizationUrl(outputData.getAuthorizationUrl());
        state.setState(outputData.getState());
        state.setErrorMessage(null);
        viewModel.notifyStateChanged();
    }
}
