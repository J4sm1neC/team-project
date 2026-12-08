package InterfaceAdapter.Login;

import InterfaceAdapter.LoggedIn.LoggedInState;
import InterfaceAdapter.LoggedIn.LoggedInViewModel;
import InterfaceAdapter.Homepage.HomepageViewModel;
import InterfaceAdapter.ViewManagerModel;
import UseCases.Login.LoginOutputBoundary;

public class LoginPresenter implements LoginOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final LoggedInViewModel loggedInViewModel;
    private final ViewManagerModel viewManagerModel;

    public LoginPresenter(
            LoginViewModel loginViewModel,
            LoggedInViewModel loggedInViewModel,
            ViewManagerModel viewManagerModel) {
        this.loginViewModel = loginViewModel;
        this.loggedInViewModel = loggedInViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView() {
        LoggedInState loggedInState = new LoggedInState();
        loggedInState.setUsername(loginViewModel.getState().getUsername());
        loggedInViewModel.setState(loggedInState);
        loggedInViewModel.notifyStateChanged();

        loginViewModel.setState(new LoginState());
        loginViewModel.notifyStateChanged();
        viewManagerModel.setState(HomepageViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        LoginState loginState = loginViewModel.getState();
        loginState.setErrorMessage(errorMessage);
        loginViewModel.notifyStateChanged();
    }
}
