package InterfaceAdapter.SignUp;

import UseCases.SignUp.SignUpOutputBoundary;
import UseCases.SignUp.SignUpOutputData;

public class SignUpPresenter implements SignUpOutputBoundary {
    private final SignUpViewModel signUpViewModel;

    public SignUpPresenter(SignUpViewModel signUpViewModel) {
        this.signUpViewModel = signUpViewModel;
    }

    @Override
    public void prepareSuccessView(SignUpOutputData outputData) {
        SignUpState signUpState = signUpViewModel.getState();
        signUpState.setPassword("");
        signUpState.setConfirmPassword("");
        signUpState.setErrorMessage(null);
        signUpState.setNextViewName(null);
        signUpState.setUsername(outputData.getUsername());
        signUpViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        signUpViewModel.getState().setErrorMessage(errorMessage);
        signUpViewModel.notifyStateChanged();
    }

    @Override
    public void switchToJoinOrganizationView(String username) {
        SignUpState signUpState = signUpViewModel.getState();
        signUpState.setUsername(username);
        signUpState.setNextViewName(SignUpViewModel.JOIN_ORGANIZATION_VIEW_NAME);
        signUpViewModel.notifyStateChanged();
    }
}
