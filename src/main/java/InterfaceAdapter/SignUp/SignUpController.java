package InterfaceAdapter.SignUp;

import UseCases.SignUp.SignUpInputBoundary;
import UseCases.SignUp.SignUpInputData;

public class SignUpController {
    private final SignUpInputBoundary signUpInteractor;

    public SignUpController(SignUpInputBoundary signUpInteractor) {
        this.signUpInteractor = signUpInteractor;
    }

    public void execute(
            String username,
            String password,
            String confirmPassword,
            String firstName,
            String lastName,
            Integer age,
            String gender,
            String occupation,
            String biography,
            String contactUrl,
            String profilePictureUrl) {
        SignUpInputData inputData = new SignUpInputData(
                username,
                password,
                confirmPassword,
                firstName,
                lastName,
                age,
                gender,
                occupation,
                biography,
                contactUrl,
                profilePictureUrl);
        signUpInteractor.execute(inputData);
    }

    public void switchToJoinOrganizationView(String username) {
        signUpInteractor.switchToJoinOrganizationView(username);
    }
}
