package InterfaceAdapter.JoinOrganization;

import InterfaceAdapter.ViewManagerModel;
import InterfaceAdapter.FillQuestionnaire.FillQuestionnaireViewModel;
import UseCases.JoinOrganization.JoinOrganizationOutputBoundary;
import java.util.List;

public class JoinOrganizationPresenter implements JoinOrganizationOutputBoundary{
    private final JoinOrganizationViewModel joinOrganizationViewModel;
    private final FillQuestionnaireViewModel fillQuestionnaireViewModel;
    private final ViewManagerModel viewManagerModel;

    public JoinOrganizationPresenter(JoinOrganizationViewModel joinOrganizationViewModel, FillQuestionnaireViewModel
        fillQuestionnaireViewModel, ViewManagerModel viewManagerModel) {
        this.joinOrganizationViewModel = joinOrganizationViewModel;
        this.fillQuestionnaireViewModel = fillQuestionnaireViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView() {
        ((JoinOrganizationState) joinOrganizationViewModel.getState()).setJoinOrganizationError(null);
        joinOrganizationViewModel.notifyStateChanged();
        fillQuestionnaireViewModel.notifyStateChanged(); 

        viewManagerModel.setState(FillQuestionnaireViewModel.VIEW_NAME); 
        viewManagerModel.notifyViewChanged();
    }

    @Override 
    public void prepareFailView(String error) {
        final JoinOrganizationState joinOrganizationState = (JoinOrganizationState) joinOrganizationViewModel.getState();
        joinOrganizationState.setJoinOrganizationError(error);
        joinOrganizationViewModel.notifyStateChanged();
        
    }

    @Override
    public void prepareOrganizationOptions(List<String> organizationNames) {
        JoinOrganizationState state = (JoinOrganizationState) joinOrganizationViewModel.getState();
        state.setOrganizationNames(organizationNames);
        state.setJoinOrganizationError(null);
        joinOrganizationViewModel.notifyStateChanged();
    }

    @Override
    public void prepareDepartmentOptions(List<String> departmentNames) {
        JoinOrganizationState state = (JoinOrganizationState) joinOrganizationViewModel.getState();
        state.setDepartmentNames(departmentNames);
        state.setJoinOrganizationError(null);
        joinOrganizationViewModel.notifyStateChanged();
    }
}
