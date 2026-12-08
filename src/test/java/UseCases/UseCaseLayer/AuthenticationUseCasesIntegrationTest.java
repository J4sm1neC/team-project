package UseCases.UseCaseLayer;

import DataAccess.UserProfileDataAccessInterface;
import DataAccess.UserInfoDataAccessInterface;
import DataAccess.UserMatchingDataAccessInterface;
import Entities.User;
import Entities.UserProfile;
import UseCases.Core.UserMatchingData;
import UseCases.Core.UserQuestionnaireData;
import UseCases.Core.UseCaseManager;
import UseCases.Login.LoginInputData;
import UseCases.Login.LoginInteractor;
import UseCases.Login.LoginOutputBoundary;
import UseCases.Login.LoginUserDataAccessInterface;
import UseCases.Logout.LogoutInteractor;
import UseCases.Logout.LogoutOutputBoundary;
import UseCases.Logout.LogoutOutputData;
import UseCases.Logout.LogoutUserDataAccessInterface;
import UseCases.SignUp.SignUpInputData;
import UseCases.SignUp.SignUpInteractor;
import UseCases.SignUp.SignUpOutputBoundary;
import UseCases.SignUp.SignUpOutputData;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AuthenticationUseCasesIntegrationTest {

    @Before
    public void resetCurrentUser() {
        UseCaseManager.getInstance().setCurrentUser(null);
        UseCaseManager.getInstance().setUserContainers(new HashMap<>());
    }

    @Test
    public void signupLoginAndLogoutSharePersistedUserAndSessionState() {
        InMemoryUserDataAccess userDataAccess = new InMemoryUserDataAccess();
        InMemoryUserProfileDataAccess profileDataAccess = new InMemoryUserProfileDataAccess();
        SignUpOutputSpy signUpOutput = new SignUpOutputSpy();

        SignUpInteractor signUpInteractor = new SignUpInteractor(
                userDataAccess, profileDataAccess, signUpOutput);
        signUpInteractor.execute(new SignUpInputData(
                "alex",
                "secret",
                "secret",
                "Alex",
                "Morgan",
                29,
                "Other",
                "Engineer",
                "Enjoys solving problems",
                "https://example.test/alex",
                "https://example.test/alex.png"));

        assertTrue(signUpOutput.failures.isEmpty());
        assertEquals("alex", signUpOutput.createdUsername);
        assertEquals("alex", signUpOutput.joinOrganizationUsername);
        assertEquals("Alex", profileDataAccess.profiles.get("alex").getFirstName());

        InMemoryUserInfoDataAccess userInfoDataAccess = new InMemoryUserInfoDataAccess();
        userInfoDataAccess.create(new UserQuestionnaireData.UserQuestionnaireDataBuilder("alex")
                .setWorkHabit("Balanced")
                .setFavDrink("Coffee")
                .setEveningHabit("Stay in")
                .setFavConvo("Travel")
                .setFavDestination("Beach")
                .setSleepHabit("Early bird")
                .setMilkCereal("Cereal")
                .build());
        InMemoryUserMatchingDataAccess userMatchingDataAccess = new InMemoryUserMatchingDataAccess();
        userMatchingDataAccess.create(new UserMatchingData("alex"));

        LoginOutputSpy loginOutput = new LoginOutputSpy();
        LoginInteractor loginInteractor = new LoginInteractor(
                userDataAccess,
                profileDataAccess,
                userInfoDataAccess,
                userMatchingDataAccess,
                loginOutput);
        loginInteractor.execute(new LoginInputData("alex", "secret"));

        assertEquals(1, loginOutput.successCount);
        assertNull(loginOutput.failure);
        assertEquals("alex", userDataAccess.currentUsername);

        LogoutOutputSpy logoutOutput = new LogoutOutputSpy();
        LogoutInteractor logoutInteractor = new LogoutInteractor(userDataAccess, logoutOutput);
        logoutInteractor.execute();

        assertNull(userDataAccess.currentUsername);
        assertNull(UseCaseManager.getInstance().getCurrentUser());
        assertEquals("alex", logoutOutput.loggedOutUsername);
    }

    @Test
    public void loginWithWrongPasswordReportsFailureWithoutStartingSession() {
        InMemoryUserDataAccess userDataAccess = new InMemoryUserDataAccess();
        userDataAccess.create(User.UserFactory("alex", "secret", null));
        LoginOutputSpy loginOutput = new LoginOutputSpy();
        LoginInteractor loginInteractor = new LoginInteractor(
                userDataAccess,
                new InMemoryUserProfileDataAccess(),
                new InMemoryUserInfoDataAccess(),
                new InMemoryUserMatchingDataAccess(),
                loginOutput);

        loginInteractor.execute(new LoginInputData("alex", "wrong"));

        assertEquals("Incorrect password.", loginOutput.failure);
        assertEquals(0, loginOutput.successCount);
        assertNull(userDataAccess.currentUsername);
    }

    private static final class InMemoryUserDataAccess
            implements LoginUserDataAccessInterface, LogoutUserDataAccessInterface {
        private final Map<String, User> users = new HashMap<>();
        private String currentUsername;

        @Override
        public void create(User user) {
            users.put(user.getUsername(), user);
        }

        @Override
        public void update(String username, User user) {
            users.put(username, user);
        }

        @Override
        public Optional<User> findByUsername(String username) {
            return Optional.ofNullable(users.get(username));
        }

        @Override
        public boolean doesUserExist(String username) {
            return users.containsKey(username);
        }

        @Override
        public String getCurrentUsername() {
            return currentUsername;
        }

        @Override
        public void setCurrentUsername(String username) {
            currentUsername = username;
        }
    }

    private static final class InMemoryUserProfileDataAccess
            implements UserProfileDataAccessInterface {
        private final Map<String, UserProfile> profiles = new HashMap<>();

        @Override
        public void create(String username, UserProfile profile) {
            profiles.put(username, profile);
        }

        @Override
        public void update(String username, UserProfile profile) {
            profiles.put(username, profile);
        }

        @Override
        public Optional<UserProfile> findByUsername(String username) {
            return Optional.ofNullable(profiles.get(username));
        }

        @Override
        public boolean deleteByUsername(String username) {
            return profiles.remove(username) != null;
        }
    }

    private static final class InMemoryUserInfoDataAccess implements UserInfoDataAccessInterface {
        private final Map<String, UserQuestionnaireData> data = new HashMap<>();

        @Override
        public void create(UserQuestionnaireData questionnaireData) {
            data.put(questionnaireData.getUsername(), questionnaireData);
        }

        @Override
        public void update(UserQuestionnaireData questionnaireData) {
            data.put(questionnaireData.getUsername(), questionnaireData);
        }

        @Override
        public Optional<UserQuestionnaireData> findByUsername(String username) {
            return Optional.ofNullable(data.get(username));
        }
    }

    private static final class InMemoryUserMatchingDataAccess implements UserMatchingDataAccessInterface {
        private final Map<String, UserMatchingData> data = new HashMap<>();

        @Override
        public void create(UserMatchingData matchingData) {
            data.put(matchingData.getUsername(), matchingData);
        }

        @Override
        public void update(UserMatchingData matchingData) {
            data.put(matchingData.getUsername(), matchingData);
        }

        @Override
        public void updatePreferences(UserMatchingData matchingData) {
            data.put(matchingData.getUsername(), matchingData);
        }

        @Override
        public Optional<UserMatchingData> findByUsername(String username) {
            return Optional.ofNullable(data.get(username));
        }
    }

    private static final class SignUpOutputSpy implements SignUpOutputBoundary {
        private String createdUsername;
        private String joinOrganizationUsername;
        private final List<String> failures = new ArrayList<>();

        @Override
        public void prepareSuccessView(SignUpOutputData outputData) {
            createdUsername = outputData.getUsername();
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failures.add(errorMessage);
        }

        @Override
        public void switchToJoinOrganizationView(String username) {
            joinOrganizationUsername = username;
        }
    }

    private static final class LoginOutputSpy implements LoginOutputBoundary {
        private int successCount;
        private String failure;

        @Override
        public void prepareSuccessView() {
            successCount++;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failure = errorMessage;
        }
    }

    private static final class LogoutOutputSpy implements LogoutOutputBoundary {
        private String loggedOutUsername;

        @Override
        public void prepareSuccessView(LogoutOutputData outputData) {
            loggedOutUsername = outputData.getUsername();
        }
    }
}
