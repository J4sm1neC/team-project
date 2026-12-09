package UseCases.UseCaseLayer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import DataAccess.DepartmentDataAccessInterface;
import DataAccess.SpotifyMusicProfileDataAccessInterface;
import DataAccess.UserInfoDataAccessInterface;
import DataAccess.UserMatchingDataAccessInterface;
import DataAccess.UserProfileDataAccessInterface;
import Entities.Department;
import Entities.Organization;
import Entities.User;
import Entities.UserProfile;
import UseCases.Core.CachedMusicProfile;
import UseCases.Core.MusicProfile;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserMatchingData;
import UseCases.Core.UserQuestionnaireData;
import UseCases.InitializeDomain.InitializeDomainInteractor;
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
import java.sql.SQLException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.After;
import org.junit.Test;

public class AuthenticationFailurePathsTest {
    @After
    public void clearCurrentUser() {
        UseCaseManager.getInstance().setCurrentUser(null);
        UseCaseManager.getInstance().setCurrentOrg(null);
        UseCaseManager.getInstance().setUserContainers(null);
    }

    @Test
    public void signupRejectsEachMissingOrInvalidRequiredFieldBeforeSaving() {
        List<SignupCase> cases = List.of(
                new SignupCase(signup(null, "pw", "pw", "Alex", "Smith", 30, "Engineer"),
                        "Username is required."),
                new SignupCase(signup(" ", "pw", "pw", "Alex", "Smith", 30, "Engineer"),
                        "Username is required."),
                new SignupCase(signup("alex", null, "pw", "Alex", "Smith", 30, "Engineer"),
                        "Passwords don't match."),
                new SignupCase(signup("alex", "pw", "other", "Alex", "Smith", 30, "Engineer"),
                        "Passwords don't match."),
                new SignupCase(signup("alex", "", "", "Alex", "Smith", 30, "Engineer"),
                        "Password is required."),
                new SignupCase(signup("alex", "pw", "pw", null, "Smith", 30, "Engineer"),
                        "First name is required."),
                new SignupCase(signup("alex", "pw", "pw", " ", "Smith", 30, "Engineer"),
                        "First name is required."),
                new SignupCase(signup("alex", "pw", "pw", "Alex", null, 30, "Engineer"),
                        "Last name is required."),
                new SignupCase(signup("alex", "pw", "pw", "Alex", "", 30, "Engineer"),
                        "Last name is required."),
                new SignupCase(signup("alex", "pw", "pw", "Alex", "Smith", null, "Engineer"),
                        "Age is required."),
                new SignupCase(signup("alex", "pw", "pw", "Alex", "Smith", -1, "Engineer"),
                        "Enter a valid age."),
                new SignupCase(signup("alex", "pw", "pw", "Alex", "Smith", 30, null),
                        "Occupation is required."),
                new SignupCase(signup("alex", "pw", "pw", "Alex", "Smith", 30, " "),
                        "Occupation is required."));

        for (SignupCase invalidCase : cases) {
            MemoryUserAccess users = new MemoryUserAccess();
            SignupPresenter presenter = new SignupPresenter();
            new SignUpInteractor(users, new MemoryProfiles(), presenter).execute(invalidCase.input);

            assertEquals(invalidCase.expectedFailure, presenter.failure);
            assertEquals(0, users.findCount);
            assertTrue(users.users.isEmpty());
        }
    }

    @Test
    public void signupRejectsDuplicateUsernameWithoutCreatingRecords() {
        MemoryUserAccess users = new MemoryUserAccess();
        users.create(User.UserFactory("alex", "pw", null));
        SignupPresenter presenter = new SignupPresenter();

        new SignUpInteractor(users, new MemoryProfiles(), presenter)
                .execute(signup("alex", "pw", "pw", "Alex", "Smith", 30, "Engineer"));

        assertEquals("Username already exists.", presenter.failure);
        assertEquals(1, users.users.size());
    }

    @Test
    public void signupSurfacesUsernameLookupFailures() {
        MemoryUserAccess users = new MemoryUserAccess();
        users.failLookup = true;

        try {
            new SignUpInteractor(users, new MemoryProfiles(), new SignupPresenter())
                    .execute(signup("alex", "pw", "pw", "Alex", "Smith", 30, "Engineer"));
        } catch (RuntimeException expected) {
            assertEquals("Could not check whether the username is available.", expected.getMessage());
            assertEquals("database unavailable", expected.getCause().getMessage());
            return;
        }
        throw new AssertionError("Expected failed username lookup to be surfaced.");
    }

    @Test
    public void loginReportsMissingAccountAndUnavailableProfile() {
        MemoryUserAccess users = new MemoryUserAccess();
        MemoryProfiles profiles = new MemoryProfiles();
        MemoryQuestionnaires questionnaires = new MemoryQuestionnaires();
        MemoryMatchingData matchingData = new MemoryMatchingData();
        LoginPresenter presenter = new LoginPresenter();
        LoginInteractor interactor = new LoginInteractor(
                users, profiles, questionnaires, matchingData,
                createDomainInitializer(users, profiles, questionnaires, matchingData), presenter);

        interactor.execute(new LoginInputData("missing", "pw"));
        assertEquals("missing: Account does not exist.", presenter.failure);

        users.create(User.UserFactory("alex", "pw", null));
        interactor.execute(new LoginInputData("alex", "pw"));
        assertEquals("User profile data is unavailable.", presenter.failure);
        assertNull(users.currentUsername);
    }

    @Test
    public void loginRejectsMissingUsernameOrPasswordBeforeLookup() {
        MemoryUserAccess users = new MemoryUserAccess();
        LoginPresenter presenter = new LoginPresenter();
        MemoryProfiles profiles = new MemoryProfiles();
        MemoryQuestionnaires questionnaires = new MemoryQuestionnaires();
        MemoryMatchingData matchingData = new MemoryMatchingData();
        LoginInteractor interactor = new LoginInteractor(
                users, profiles, questionnaires, matchingData,
                createDomainInitializer(users, profiles, questionnaires, matchingData), presenter);

        interactor.execute(new LoginInputData(null, "pw"));
        assertEquals("Username is required.", presenter.failure);
        interactor.execute(new LoginInputData(" ", "pw"));
        assertEquals("Username is required.", presenter.failure);
        interactor.execute(new LoginInputData("alex", null));
        assertEquals("Password is required.", presenter.failure);
        interactor.execute(new LoginInputData("alex", ""));
        assertEquals("Password is required.", presenter.failure);
        assertEquals(0, users.findCount);
    }

    @Test
    public void loginPresentsFailureWhenAccountLookupThrows() {
        MemoryUserAccess users = new MemoryUserAccess();
        users.failLookup = true;
        LoginPresenter presenter = new LoginPresenter();
        MemoryProfiles profiles = new MemoryProfiles();
        MemoryQuestionnaires questionnaires = new MemoryQuestionnaires();
        MemoryMatchingData matchingData = new MemoryMatchingData();
        new LoginInteractor(
                users, profiles, questionnaires, matchingData,
                createDomainInitializer(users, profiles, questionnaires, matchingData), presenter)
                .execute(new LoginInputData("alex", "pw"));

        assertEquals("Unable to load account data.", presenter.failure);
        assertNull(users.currentUsername);
    }

    @Test
    public void loginRequiresQuestionnaireAndMatchingDataBeforeStartingSession() {
        MemoryUserAccess users = new MemoryUserAccess();
        User user = User.UserFactory("alex", "pw", profile("alex"));
        users.create(user);
        MemoryProfiles profiles = new MemoryProfiles();
        profiles.profiles.put("alex", user.getUserProfile());
        MemoryQuestionnaires questionnaires = new MemoryQuestionnaires();
        MemoryMatchingData matchingData = new MemoryMatchingData();
        LoginPresenter presenter = new LoginPresenter();
        LoginInteractor interactor = new LoginInteractor(
                users, profiles, questionnaires, matchingData,
                createDomainInitializer(users, profiles, questionnaires, matchingData), presenter);

        interactor.execute(new LoginInputData("alex", "pw"));
        assertEquals("Questionnaire data is unavailable.", presenter.failure);
        assertNull(users.currentUsername);

        questionnaires.data.put("alex", new UserQuestionnaireData("alex"));
        interactor.execute(new LoginInputData("alex", "pw"));
        assertEquals("Matching data is unavailable.", presenter.failure);
        assertNull(users.currentUsername);
    }

    @Test
    public void logoutRequiresAnActiveSession() {
        LogoutPresenter presenter = new LogoutPresenter();
        try {
            new LogoutInteractor(new MemoryUserAccess(), presenter).execute();
        } catch (IllegalStateException expected) {
            assertEquals("There is no signed-in user to log out.", expected.getMessage());
            assertNull(presenter.output);
            return;
        }
        throw new AssertionError("Expected logout without a signed-in user to fail.");
    }

    private static SignUpInputData signup(
            String username, String password, String confirmation, String firstName, String lastName,
            Integer age, String occupation) {
        return new SignUpInputData(
                username, password, confirmation, firstName, lastName, age,
                "Other", occupation, "Bio", "", "");
    }

    private static UserProfile profile(String username) {
        return UserProfile.UserProfileFactory(
                username, "Alex", "Smith", 30, "Other", "Engineer", "", "", "", null);
    }

    private static InitializeDomainInteractor createDomainInitializer(
            MemoryUserAccess users,
            MemoryProfiles profiles,
            MemoryQuestionnaires questionnaires,
            MemoryMatchingData matchingData) {
        return new InitializeDomainInteractor(
                users,
                profiles,
                questionnaires,
                matchingData,
                new DepartmentDataAccessInterface() {
                    @Override
                    public void create(Department department) {
                    }

                    @Override
                    public List<Department> findByOrganization(Organization organization) {
                        return List.of();
                    }

                    @Override
                    public List<Department> findByUser(String username) {
                        return List.of();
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
                },
                new SpotifyMusicProfileDataAccessInterface() {
                    @Override
                    public Optional<CachedMusicProfile> findByUsername(String username) {
                        return Optional.empty();
                    }

                    @Override
                    public void save(String username, MusicProfile profile, Instant fetchedAt) {
                    }
                });
    }

    private static final class SignupCase {
        private final SignUpInputData input;
        private final String expectedFailure;

        private SignupCase(SignUpInputData input, String expectedFailure) {
            this.input = input;
            this.expectedFailure = expectedFailure;
        }
    }

    private static final class MemoryUserAccess implements
            LoginUserDataAccessInterface, LogoutUserDataAccessInterface {
        private final Map<String, User> users = new HashMap<>();
        private String currentUsername;
        private int findCount;
        private boolean failLookup;

        @Override
        public void create(User user) {
            users.put(user.getUsername(), user);
        }

        @Override
        public void update(String username, User user) {
            users.put(username, user);
        }

        @Override
        public Optional<User> findByUsername(String username) throws SQLException {
            findCount++;
            if (failLookup) {
                throw new SQLException("database unavailable");
            }
            return Optional.ofNullable(users.get(username));
        }

        @Override
        public List<User> findByOrganization(String organizationName) {
            return List.of();
        }

        @Override
        public boolean doesUserExist(String username) {
            return users.containsKey(username);
        }

        @Override
        public void setCurrentUsername(String username) {
            currentUsername = username;
        }

        @Override
        public String getCurrentUsername() {
            return currentUsername;
        }
    }

    private static final class MemoryProfiles implements UserProfileDataAccessInterface {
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

    private static final class MemoryQuestionnaires implements UserInfoDataAccessInterface {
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

    private static final class MemoryMatchingData implements UserMatchingDataAccessInterface {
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

    private static final class SignupPresenter implements SignUpOutputBoundary {
        private String failure;

        @Override
        public void prepareSuccessView(SignUpOutputData outputData) {
            throw new AssertionError("Invalid signup must not succeed.");
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failure = errorMessage;
        }

        @Override
        public void switchToJoinOrganizationView(String username) {
            throw new AssertionError("Invalid signup must not navigate.");
        }
    }

    private static final class LoginPresenter implements LoginOutputBoundary {
        private String failure;

        @Override
        public void prepareSuccessView() {
            throw new AssertionError("The tested login path must fail.");
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failure = errorMessage;
        }
    }

    private static final class LogoutPresenter implements LogoutOutputBoundary {
        private LogoutOutputData output;

        @Override
        public void prepareSuccessView(LogoutOutputData outputData) {
            output = outputData;
        }
    }
}
