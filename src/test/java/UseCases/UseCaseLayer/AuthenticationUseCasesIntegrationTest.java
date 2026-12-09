package UseCases.UseCaseLayer;

import DataAccess.UserProfileDataAccessInterface;
import DataAccess.UserInfoDataAccessInterface;
import DataAccess.UserMatchingDataAccessInterface;
import DataAccess.DepartmentDataAccessInterface;
import DataAccess.SpotifyMusicProfileDataAccessInterface;
import Entities.Department;
import Entities.Organization;
import Entities.User;
import Entities.UserProfile;
import UseCases.Core.CachedMusicProfile;
import UseCases.Core.MatchingManager;
import UseCases.Core.MusicProfile;
import UseCases.InitializeDomain.InitializeDomainInteractor;
import UseCases.Core.UserMatchingData;
import UseCases.Core.UserQuestionnaireData;
import UseCases.Core.UseCaseManager;
import UseCases.FillQuestionnaire.FillQuestionnaireInputData;
import UseCases.FillQuestionnaire.FillQuestionnaireInteractor;
import UseCases.FillQuestionnaire.FillQuestionnaireOutputBoundary;
import UseCases.Login.LoginInputData;
import UseCases.Login.LoginInteractor;
import UseCases.Login.LoginOutputBoundary;
import UseCases.Login.LoginUserDataAccessInterface;
import UseCases.MatchingSystem.BasicMatching;
import UseCases.Logout.LogoutInteractor;
import UseCases.Logout.LogoutOutputBoundary;
import UseCases.Logout.LogoutOutputData;
import UseCases.Logout.LogoutUserDataAccessInterface;
import UseCases.SignUp.SignUpInputData;
import UseCases.SignUp.SignUpInteractor;
import UseCases.SignUp.SignUpOutputBoundary;
import UseCases.SignUp.SignUpOutputData;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.time.Instant;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AuthenticationUseCasesIntegrationTest {

    @Before
    public void resetCurrentUser() {
        UseCaseManager.getInstance().setCurrentUser(null);
        UseCaseManager.getInstance().setCurrentOrg(null);
        UseCaseManager.getInstance().setUserContainers(new HashMap<>());
        MatchingManager.getInstance().clearCandidates();
    }

    @After
    public void clearMatchingState() {
        MatchingManager.getInstance().clearCandidates();
        MatchingManager.getInstance().setMatchingSystemObject(null);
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
                createDomainInitializer(
                        userDataAccess, profileDataAccess, userInfoDataAccess, userMatchingDataAccess),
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
        InMemoryUserProfileDataAccess profileDataAccess = new InMemoryUserProfileDataAccess();
        InMemoryUserInfoDataAccess userInfoDataAccess = new InMemoryUserInfoDataAccess();
        InMemoryUserMatchingDataAccess userMatchingDataAccess = new InMemoryUserMatchingDataAccess();
        userDataAccess.create(User.UserFactory("alex", "secret", null));
        LoginOutputSpy loginOutput = new LoginOutputSpy();
        LoginInteractor loginInteractor = new LoginInteractor(
                userDataAccess,
                profileDataAccess,
                userInfoDataAccess,
                userMatchingDataAccess,
                createDomainInitializer(
                        userDataAccess,
                        profileDataAccess,
                        userInfoDataAccess,
                        userMatchingDataAccess),
                loginOutput);

        loginInteractor.execute(new LoginInputData("alex", "wrong"));

        assertEquals("Incorrect password.", loginOutput.failure);
        assertEquals(0, loginOutput.successCount);
        assertNull(userDataAccess.currentUsername);
    }

    @Test
    public void loginLoadsOrganizationUsersIntoMatchingManagers() {
        InMemoryUserDataAccess userDataAccess = new InMemoryUserDataAccess();
        InMemoryUserProfileDataAccess profileDataAccess = new InMemoryUserProfileDataAccess();
        InMemoryUserInfoDataAccess userInfoDataAccess = new InMemoryUserInfoDataAccess();
        InMemoryUserMatchingDataAccess userMatchingDataAccess = new InMemoryUserMatchingDataAccess();
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User alice = User.UserFactory("alice", "secret", null);
        User bob = User.UserFactory("bob", "secret", null);
        alice.setOrganization(organization);
        bob.setOrganization(organization);
        userDataAccess.create(alice);
        userDataAccess.create(bob);

        for (String username : new String[] {"alice", "bob"}) {
            profileDataAccess.create(username, createProfile(username));
            userInfoDataAccess.create(createQuestionnaire(username));
            userMatchingDataAccess.create(new UserMatchingData(username));
        }

        MatchingManager.getInstance().setMatchingSystemObject(new BasicMatching());
        LoginOutputSpy loginOutput = new LoginOutputSpy();
        LoginInteractor loginInteractor = new LoginInteractor(
                userDataAccess,
                profileDataAccess,
                userInfoDataAccess,
                userMatchingDataAccess,
                createDomainInitializer(
                        userDataAccess, profileDataAccess, userInfoDataAccess, userMatchingDataAccess),
                loginOutput);
        loginInteractor.execute(new LoginInputData("alice", "secret"));

        assertEquals(1, loginOutput.successCount);
        assertEquals(2, UseCaseManager.getInstance().getUserContainers().size());
        assertTrue(UseCaseManager.getInstance().getCurrentOrg().getMembers().containsKey("bob"));
        assertEquals("bob", MatchingManager.getInstance()
                .getCandidates().get(0).getCandidate().getUsername());
    }

    @Test
    public void questionnaireCompletionLoadsOrganizationSuggestionsWithoutRelogin() {
        InMemoryUserDataAccess userDataAccess = new InMemoryUserDataAccess();
        InMemoryUserProfileDataAccess profileDataAccess = new InMemoryUserProfileDataAccess();
        InMemoryUserInfoDataAccess userInfoDataAccess = new InMemoryUserInfoDataAccess();
        InMemoryUserMatchingDataAccess userMatchingDataAccess = new InMemoryUserMatchingDataAccess();
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User alice = User.UserFactory("alice", "secret", createProfile("alice"));
        User bob = User.UserFactory("bob", "secret", createProfile("bob"));
        alice.setOrganization(organization);
        bob.setOrganization(organization);
        userDataAccess.create(alice);
        userDataAccess.create(bob);
        profileDataAccess.create("bob", createProfile("bob"));
        userInfoDataAccess.create(createQuestionnaire("bob"));
        userMatchingDataAccess.create(new UserMatchingData("bob"));
        UseCaseManager.getInstance().setCurrentUser(alice);

        MatchingManager.getInstance().setMatchingSystemObject(new BasicMatching());
        LoginOutputSpy.FillQuestionnaireOutputSpy output =
                new LoginOutputSpy.FillQuestionnaireOutputSpy();
        FillQuestionnaireInteractor interactor = new FillQuestionnaireInteractor(
                userInfoDataAccess,
                userMatchingDataAccess,
                createDomainInitializer(
                        userDataAccess, profileDataAccess, userInfoDataAccess, userMatchingDataAccess),
                output);
        interactor.execute(new FillQuestionnaireInputData(
                "Balanced", "Coffee", "Stay in", "Travel", "Beach", "Early bird", "Cereal"));

        assertEquals(1, output.successCount);
        assertEquals(2, UseCaseManager.getInstance().getUserContainers().size());
        assertEquals("bob", MatchingManager.getInstance()
                .getCandidates().get(0).getCandidate().getUsername());
    }

    private static InitializeDomainInteractor createDomainInitializer(
            InMemoryUserDataAccess userDataAccess,
            InMemoryUserProfileDataAccess profileDataAccess,
            InMemoryUserInfoDataAccess userInfoDataAccess,
            InMemoryUserMatchingDataAccess userMatchingDataAccess) {
        return new InitializeDomainInteractor(
                userDataAccess,
                profileDataAccess,
                userInfoDataAccess,
                userMatchingDataAccess,
                new InMemoryDepartmentDataAccess(),
                new InMemorySpotifyMusicProfileDataAccess());
    }

    private static UserProfile createProfile(String username) {
        return UserProfile.UserProfileFactory(
                username, username, "Test", 30, "Other", "Engineer", "", "", "", null);
    }

    private static UserQuestionnaireData createQuestionnaire(String username) {
        return new UserQuestionnaireData.UserQuestionnaireDataBuilder(username)
                .setWorkHabit("Balanced")
                .setFavDrink("Coffee")
                .setEveningHabit("Stay in")
                .setFavConvo("Travel")
                .setFavDestination("Beach")
                .setSleepHabit("Early bird")
                .setMilkCereal("Cereal")
                .build();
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
        public List<User> findByOrganization(String organizationName) {
            List<User> organizationUsers = new ArrayList<>();
            for (User user : users.values()) {
                if (user.getOrganization() != null
                        && organizationName.equals(user.getOrganization().getName())) {
                    organizationUsers.add(user);
                }
            }
            return organizationUsers;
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

    private static final class InMemoryDepartmentDataAccess implements DepartmentDataAccessInterface {
        @Override
        public void create(Department department) {
        }

        @Override
        public List<Department> findByOrganization(Organization organization) {
            return new ArrayList<>();
        }

        @Override
        public List<Department> findByUser(String username) {
            return new ArrayList<>();
        }

        @Override
        public boolean assignToUser(String username, Department department) {
            return false;
        }

        @Override
        public boolean unassignFromUser(String username, Department department) {
            return false;
        }

        @Override
        public boolean delete(Department department) {
            return false;
        }
    }

    private static final class InMemorySpotifyMusicProfileDataAccess
            implements SpotifyMusicProfileDataAccessInterface {
        @Override
        public Optional<CachedMusicProfile> findByUsername(String username) {
            return Optional.empty();
        }

        @Override
        public void save(String username, MusicProfile profile, Instant fetchedAt) {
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

        private static final class FillQuestionnaireOutputSpy implements FillQuestionnaireOutputBoundary {
            private int successCount;

            @Override
            public void prepareSuccessView() {
                successCount++;
            }

            @Override
            public void prepareFailView(String errorMessage) {
                throw new AssertionError(errorMessage);
            }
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
