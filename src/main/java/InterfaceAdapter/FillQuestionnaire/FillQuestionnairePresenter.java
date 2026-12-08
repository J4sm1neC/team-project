package InterfaceAdapter.FillQuestionnaire;

import InterfaceAdapter.ViewManagerModel;
import InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthViewModel;
import InterfaceAdapter.Homepage.HomepageViewModel;
import UseCases.FillQuestionnaire.FillQuestionnaireOutputBoundary;


public class FillQuestionnairePresenter implements FillQuestionnaireOutputBoundary{
    private final FillQuestionnaireViewModel fillQuestionnaireViewModel;
    private final HomepageViewModel homepageViewModel;
    private final ViewManagerModel viewManagerModel;

    public FillQuestionnairePresenter(ViewManagerModel viewManagerModel, FillQuestionnaireViewModel fillQuestionnaireViewModel,
        HomepageViewModel homepageViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.fillQuestionnaireViewModel = fillQuestionnaireViewModel;
        this.homepageViewModel = homepageViewModel;
    }

    @Override 
    public void prepareSuccessView() {
        ((FillQuestionnaireState) fillQuestionnaireViewModel.getState()).setFillQuestionnaireError(null);
        fillQuestionnaireViewModel.notifyStateChanged();
        homepageViewModel.notifyStateChanged();

        viewManagerModel.setState(InitiateSpotifyAuthViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override 
    public void prepareFailView(String error) {
        final FillQuestionnaireState fillQuestionnaireState = (FillQuestionnaireState) fillQuestionnaireViewModel.getState();
        fillQuestionnaireState.setFillQuestionnaireError(error);
        fillQuestionnaireViewModel.notifyStateChanged();
        
    }
    
}
