package InterfaceAdapter.Login;

import InterfaceAdapter.LoggedIn.LoggedInState;
import InterfaceAdapter.LoggedIn.LoggedInViewModel;
import UseCases.Login.LoginOutputBoundary;
import UseCases.Login.LoginOutputData;

public class LoginPresenter implements LoginOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final LoggedInViewModel loggedInViewModel;

    public LoginPresenter(
            LoginViewModel loginViewModel,
            LoggedInViewModel loggedInViewModel) {
        this.loginViewModel = loginViewModel;
        this.loggedInViewModel = loggedInViewModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        LoggedInState loggedInState = new LoggedInState();
        loggedInState.setUsername(outputData.getUsername());
        loggedInViewModel.setState(loggedInState);
        loggedInViewModel.notifyStateChanged();

        loginViewModel.setState(new LoginState());
        loginViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        LoginState loginState = loginViewModel.getState();
        loginState.setErrorMessage(errorMessage);
        loginViewModel.notifyStateChanged();
    }
}
