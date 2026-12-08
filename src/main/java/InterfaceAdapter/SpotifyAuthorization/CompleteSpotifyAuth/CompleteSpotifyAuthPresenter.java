package InterfaceAdapter.SpotifyAuthorization.CompleteSpotifyAuth;

import InterfaceAdapter.Homepage.HomepageViewModel;
import InterfaceAdapter.ViewManagerModel;
import UseCases.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthOutputBoundary;
import UseCases.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthOutputData;

public class CompleteSpotifyAuthPresenter implements CompleteSpotifyAuthOutputBoundary {
    private final HomepageViewModel homepageViewModel;
    private final ViewManagerModel viewManagerModel;

    public CompleteSpotifyAuthPresenter(
            HomepageViewModel homepageViewModel,
            ViewManagerModel viewManagerModel) {
        this.homepageViewModel = homepageViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(CompleteSpotifyAuthOutputData outputData) {
        homepageViewModel.notifyStateChanged();
        viewManagerModel.setState(HomepageViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
