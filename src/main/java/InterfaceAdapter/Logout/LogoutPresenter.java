package InterfaceAdapter.Logout;

import InterfaceAdapter.Login.LoginState;
import InterfaceAdapter.Login.LoginViewModel;
import InterfaceAdapter.LoggedIn.LoggedInState;
import InterfaceAdapter.LoggedIn.LoggedInViewModel;
import UseCases.Logout.LogoutOutputBoundary;
import UseCases.Logout.LogoutOutputData;

public class LogoutPresenter implements LogoutOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final LoggedInViewModel loggedInViewModel;

    public LogoutPresenter(
            LoginViewModel loginViewModel,
            LoggedInViewModel loggedInViewModel) {
        this.loginViewModel = loginViewModel;
        this.loggedInViewModel = loggedInViewModel;
    }

    @Override
    public void prepareSuccessView(LogoutOutputData outputData) {
        loggedInViewModel.setState(new LoggedInState());
        loggedInViewModel.notifyStateChanged();

        LoginState loginState = new LoginState();
        loginState.setUsername(outputData.getUsername());
        loginViewModel.setState(loginState);
        loginViewModel.notifyStateChanged();
    }
}
