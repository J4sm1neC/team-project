package InterfaceAdapter.Login;

import UseCases.Login.LoginInputBoundary;
import UseCases.Login.LoginInputData;

public class LoginController {
    private final LoginInputBoundary loginInteractor;

    public LoginController(LoginInputBoundary loginInteractor) {
        this.loginInteractor = loginInteractor;
    }

    public void execute(String username, String password) {
        loginInteractor.execute(new LoginInputData(username, password));
    }
}
