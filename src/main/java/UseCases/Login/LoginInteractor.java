package UseCases.Login;

import DataAccess.UserInfoDataAccessInterface;
import DataAccess.UserMatchingDataAccessInterface;
import DataAccess.UserProfileDataAccessInterface;
import Entities.User;
import Entities.UserProfile;
import UseCases.Core.MatchingManager;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserContainer;
import UseCases.Core.UserMatchingData;
import UseCases.Core.UserQuestionnaireData;
import UseCases.InitializeDomain.InitializeDomainInteractor;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Optional;

public class LoginInteractor implements LoginInputBoundary {
    private final LoginUserDataAccessInterface userDataAccessObject;
    private final UserProfileDataAccessInterface userProfileDataAccessObject;
    private final UserInfoDataAccessInterface userInfoDataAccessObject;
    private final UserMatchingDataAccessInterface userMatchingDataAccessObject;
    private final InitializeDomainInteractor initializeDomainInteractor;
    private final LoginOutputBoundary loginPresenter;

    public LoginInteractor(
                           LoginUserDataAccessInterface userDataAccessInterface,
                           UserProfileDataAccessInterface userProfileDataAccessObject,
                           UserInfoDataAccessInterface userInfoDataAccessObject,
                           UserMatchingDataAccessInterface userMatchingDataAccessObject,
                           InitializeDomainInteractor initializeDomainInteractor,
                           LoginOutputBoundary loginOutputBoundary) {
        this.userDataAccessObject = userDataAccessInterface;
        this.userProfileDataAccessObject = userProfileDataAccessObject;
        this.userInfoDataAccessObject = userInfoDataAccessObject;
        this.userMatchingDataAccessObject = userMatchingDataAccessObject;
        this.initializeDomainInteractor = initializeDomainInteractor;
        this.loginPresenter = loginOutputBoundary;
    }

    @Override
    public void execute(LoginInputData loginInputData) {
        final String username = loginInputData.getUsername();
        final String password = loginInputData.getPassword();
        Optional<User> optUser = Optional.empty();
        String failure = null;
        if (username == null || username.trim().isEmpty()) {
            failure = "Username is required.";
        } else if (password == null || password.isEmpty()) {
            failure = "Password is required.";
        } else {
            try {
                optUser = userDataAccessObject.findByUsername(username);
            } catch (SQLException e) {
                failure = "Unable to load account data.";
            }
        }
        if (failure != null) {
            loginPresenter.prepareFailView(failure);
        } else if (optUser.isEmpty()) {
            loginPresenter.prepareFailView(username + ": Account does not exist.");
        } else {
            final User user = optUser.orElseThrow();
            final String pwd = user.getPassword();
            if (!password.equals(pwd)) {
                loginPresenter.prepareFailView("Incorrect password.");
            }
            else {
                prepareSuccessfulLogin(user, username);
            }
        }
    }

    private void prepareSuccessfulLogin(User user, String username) {
        try {
            Optional<UserProfile> profile = userProfileDataAccessObject.findByUsername(username);
            if (profile.isEmpty()) {
                loginPresenter.prepareFailView("User profile data is unavailable.");
            } else {
                user.setUserProfile(profile.get());
                Optional<UserQuestionnaireData> questionnaireData =
                        userInfoDataAccessObject.findByUsername(username);
                Optional<UserMatchingData> matchingData =
                        userMatchingDataAccessObject.findByUsername(username);
                if (questionnaireData.isEmpty()) {
                    loginPresenter.prepareFailView("Questionnaire data is unavailable.");
                } else if (matchingData.isEmpty()) {
                    loginPresenter.prepareFailView("Matching data is unavailable.");
                } else {
                    UserContainer currentUserContainer = new UserContainer(
                            user,
                            questionnaireData.get(),
                            matchingData.get(),
                            null);
                    HashMap<String, UserContainer> userContainers =
                            initializeDomainInteractor.execute(user, currentUserContainer);
                    UseCaseManager manager = UseCaseManager.getInstance();
                    manager.setCurrentUser(user);
                    manager.setCurrentOrg(user.getOrganization());
                    manager.setUserContainers(userContainers);
                    MatchingManager.getInstance().clearCandidates();
                    userDataAccessObject.setCurrentUsername(username);
                    loginPresenter.prepareSuccessView();
                }
            }
        } catch (SQLException e) {
            loginPresenter.prepareFailView("Unable to load account profile and matching data.");
        }
    }
}
