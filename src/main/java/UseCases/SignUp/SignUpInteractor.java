package UseCases.SignUp;

import Entities.User;
import Entities.UserProfile;
import DataAccess.UserDataAccessInterface;
import DataAccess.UserProfileDataAccessInterface;
import UseCases.Core.MatchingManager;
import UseCases.Core.UseCaseManager;

import java.util.Optional;
import java.sql.SQLException;
import java.util.HashMap;

public class SignUpInteractor implements SignUpInputBoundary {
    private final UserDataAccessInterface userDataAccessObject;
    private final UserProfileDataAccessInterface userProfileDataAccessObject;
    private final SignUpOutputBoundary userPresenter;

    public SignUpInteractor(
            UserDataAccessInterface userDataAccessObject,
            UserProfileDataAccessInterface userProfileDataAccessObject,
            SignUpOutputBoundary signUpOutputBoundary) {
        this.userDataAccessObject = userDataAccessObject;
        this.userProfileDataAccessObject = userProfileDataAccessObject;
        this.userPresenter = signUpOutputBoundary;
    }

    @Override
    public void execute(SignUpInputData signUpInputData) {
        String validationError = getValidationError(signUpInputData);
        Optional<User> optUser = Optional.empty();
        if (validationError == null) {
            try {
                optUser = userDataAccessObject.findByUsername(signUpInputData.getUsername());
            } catch (SQLException e) {
                throw new RuntimeException("Could not check whether the username is available.", e);
            }
            if (optUser.isPresent()) {
                validationError = "Username already exists.";
            }
        }

        if (validationError != null) {
            userPresenter.prepareFailView(validationError);
        } else {
            final UserProfile profile = UserProfile.UserProfileFactory(
                    signUpInputData.getUsername(),
                    signUpInputData.getFirstName(),
                    signUpInputData.getLastName(),
                    signUpInputData.getAge(),
                    signUpInputData.getGender(),
                    signUpInputData.getOccupation(),
                    signUpInputData.getBiography(),
                    signUpInputData.getContactUrl(),
                    signUpInputData.getProfilePictureUrl(),
                    null);
            final User user = User.UserFactory(
                    signUpInputData.getUsername(), signUpInputData.getPassword(), profile);
            try {
                userDataAccessObject.create(user);
                userProfileDataAccessObject.create(user.getUsername(), profile);
            } catch (SQLException e) {
                throw new RuntimeException("Could not save user signup data.", e);
            }

            UseCaseManager manager = UseCaseManager.getInstance();
            manager.setCurrentUser(user);
            manager.setCurrentOrg(null);
            manager.setUserContainers(new HashMap<>());
            MatchingManager.getInstance().clearCandidates();

            final SignUpOutputData signUpOutputData = new SignUpOutputData(user.getUsername());
            userPresenter.prepareSuccessView(signUpOutputData);
            switchToJoinOrganizationView(user.getUsername());
        }
    }

    private String getValidationError(SignUpInputData inputData) {
        if (inputData.getUsername() == null || inputData.getUsername().trim().isEmpty()) {
            return "Username is required.";
        }
        if (inputData.getPassword() == null
                || !inputData.getPassword().equals(inputData.getPasswordConfirm())) {
            return "Passwords don't match.";
        }
        if (inputData.getPassword().isEmpty()) {
            return "Password is required.";
        }
        if (inputData.getFirstName() == null || inputData.getFirstName().trim().isEmpty()) {
            return "First name is required.";
        }
        if (inputData.getLastName() == null || inputData.getLastName().trim().isEmpty()) {
            return "Last name is required.";
        }
        if (inputData.getAge() == null) {
            return "Age is required.";
        }
        if (inputData.getAge() < 0) {
            return "Enter a valid age.";
        }
        if (inputData.getOccupation() == null || inputData.getOccupation().trim().isEmpty()) {
            return "Occupation is required.";
        }
        return null;
    }

    @Override
    public void switchToJoinOrganizationView(String username) {
        userPresenter.switchToJoinOrganizationView(username);
    }
}
