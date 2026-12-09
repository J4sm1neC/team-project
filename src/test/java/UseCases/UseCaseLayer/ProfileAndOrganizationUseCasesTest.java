package UseCases.UseCaseLayer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import DataAccess.DepartmentDataAccessInterface;
import DataAccess.OrganizationDataAccessInterface;
import DataAccess.SpotifyMusicProfileDataAccessInterface;
import DataAccess.UserInfoDataAccessInterface;
import DataAccess.UserMatchingDataAccessInterface;
import DataAccess.UserProfileDataAccessInterface;
import Entities.Department;
import Entities.Organization;
import Entities.User;
import Entities.UserProfile;
import UseCases.Core.MatchingManager;
import UseCases.Core.CachedMusicProfile;
import UseCases.Core.MusicProfile;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserMatchingData;
import UseCases.Core.UserQuestionnaireData;
import UseCases.EditUserProfile.EditUserProfileInputData;
import UseCases.EditUserProfile.EditUserProfileInteractor;
import UseCases.EditUserProfile.EditUserProfileOutputBoundary;
import UseCases.EditUserProfile.EditUserProfileOutputData;
import UseCases.FillQuestionnaire.FillQuestionnaireInputData;
import UseCases.FillQuestionnaire.FillQuestionnaireInteractor;
import UseCases.FillQuestionnaire.FillQuestionnaireOutputBoundary;
import UseCases.InitializeDomain.InitializeDomainInteractor;
import UseCases.JoinOrganization.JoinOrganizationInputData;
import UseCases.JoinOrganization.JoinOrganizationInteractor;
import UseCases.JoinOrganization.JoinOrganizationOutputBoundary;
import UseCases.Login.LoginUserDataAccessInterface;
import java.sql.SQLException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class ProfileAndOrganizationUseCasesTest {
    private final UseCaseManager manager = UseCaseManager.getInstance();

    @Before
    public void resetSession() {
        manager.setCurrentUser(null);
        manager.setCurrentOrg(null);
        manager.setUserContainers(new HashMap<>());
        MatchingManager.getInstance().clearCandidates();
    }

    @After
    public void clearSession() {
        manager.setCurrentUser(null);
        manager.setCurrentOrg(null);
        manager.setUserContainers(null);
        MatchingManager.getInstance().clearCandidates();
    }

    @Test
    public void fillingQuestionnairePersistsAnswersAndInitializesMatchingState() {
        User user = userWithProfile("alice");
        manager.setCurrentUser(user);
        InMemoryUserInfoDataAccess questionnaireAccess = new InMemoryUserInfoDataAccess();
        InMemoryMatchingDataAccess matchingAccess = new InMemoryMatchingDataAccess();
        QuestionnairePresenter presenter = new QuestionnairePresenter();

        new FillQuestionnaireInteractor(
                questionnaireAccess, matchingAccess,
                createDomainInitializer(questionnaireAccess, matchingAccess), presenter)
                .execute(validQuestionnaire());

        assertEquals(1, presenter.successes);
        assertNull(presenter.failure);
        assertEquals("Coffee", questionnaireAccess.data.get("alice").getData("favDrink"));
        assertTrue(matchingAccess.data.containsKey("alice"));
        assertNotNull(manager.getUserContainer("alice"));
    }

    @Test
    public void incompleteQuestionnaireIsRejectedBeforePersistence() {
        manager.setCurrentUser(userWithProfile("alice"));
        InMemoryUserInfoDataAccess questionnaireAccess = new InMemoryUserInfoDataAccess();
        InMemoryMatchingDataAccess matchingAccess = new InMemoryMatchingDataAccess();
        QuestionnairePresenter presenter = new QuestionnairePresenter();

        FillQuestionnaireInputData incomplete =
                new FillQuestionnaireInputData("Balanced", null, "Stay in", "Travel",
                        "Beach", "Early bird", "Cereal");
        new FillQuestionnaireInteractor(
                questionnaireAccess, matchingAccess,
                createDomainInitializer(questionnaireAccess, matchingAccess), presenter).execute(incomplete);

        assertEquals("Please answer all questions.", presenter.failure);
        assertTrue(questionnaireAccess.data.isEmpty());
        assertTrue(matchingAccess.data.isEmpty());
    }

    @Test
    public void questionnaireRequiresAnActiveUserEvenWhenAllAnswersArePresent() {
        InMemoryUserInfoDataAccess questionnaireAccess = new InMemoryUserInfoDataAccess();
        InMemoryMatchingDataAccess matchingAccess = new InMemoryMatchingDataAccess();
        QuestionnairePresenter presenter = new QuestionnairePresenter();

        new FillQuestionnaireInteractor(
                questionnaireAccess, matchingAccess,
                createDomainInitializer(questionnaireAccess, matchingAccess), presenter)
                .execute(validQuestionnaire());

        assertEquals("A user must be signed up before submitting the questionnaire.", presenter.failure);
        assertTrue(questionnaireAccess.data.isEmpty());
        assertTrue(matchingAccess.data.isEmpty());
    }

    @Test
    public void questionnaireRejectsMissingInputAndEachUnansweredQuestion() {
        manager.setCurrentUser(userWithProfile("alice"));
        InMemoryUserInfoDataAccess questionnaireAccess = new InMemoryUserInfoDataAccess();
        InMemoryMatchingDataAccess matchingAccess = new InMemoryMatchingDataAccess();
        QuestionnairePresenter presenter = new QuestionnairePresenter();
        FillQuestionnaireInteractor interactor =
                new FillQuestionnaireInteractor(
                        questionnaireAccess, matchingAccess,
                        createDomainInitializer(questionnaireAccess, matchingAccess), presenter);

        interactor.execute(null);
        assertEquals("Please answer all questions.", presenter.failure);

        for (int missingAnswer = 0; missingAnswer < 7; missingAnswer++) {
            presenter.failure = null;
            interactor.execute(questionnaireWithMissingAnswer(missingAnswer));
            assertEquals("Please answer all questions.", presenter.failure);
        }

        assertTrue(questionnaireAccess.data.isEmpty());
        assertTrue(matchingAccess.data.isEmpty());
    }

    @Test
    public void questionnairePersistenceFailureIsPresentedWithoutSuccess() {
        manager.setCurrentUser(userWithProfile("alice"));
        InMemoryUserInfoDataAccess questionnaireAccess = new InMemoryUserInfoDataAccess();
        questionnaireAccess.failCreate = true;
        InMemoryMatchingDataAccess matchingAccess = new InMemoryMatchingDataAccess();
        QuestionnairePresenter presenter = new QuestionnairePresenter();

        new FillQuestionnaireInteractor(
                questionnaireAccess, matchingAccess,
                createDomainInitializer(questionnaireAccess, matchingAccess), presenter)
                .execute(validQuestionnaire());

        assertEquals("Unable to save questionnaire and matching data.", presenter.failure);
        assertEquals(0, presenter.successes);
        assertTrue(matchingAccess.data.isEmpty());
    }

    @Test
    public void editingProfilePersistsUpdatedFields() {
        User user = userWithProfile("alice");
        manager.setCurrentUser(user);
        InMemoryUserProfileDataAccess profileAccess = new InMemoryUserProfileDataAccess();
        EditProfilePresenter presenter = new EditProfilePresenter();

        new EditUserProfileInteractor(profileAccess, presenter).execute(
                new EditUserProfileInputData(
                        "Alicia", "Smith", 31, "Other", "Designer",
                        "Updated bio", "https://example.test/contact",
                        "https://example.test/profile.png"));

        assertEquals(1, profileAccess.updateCount);
        assertEquals("Alicia", user.getUserProfile().getFirstName());
        assertEquals("Designer", user.getUserProfile().getOccupation());
        assertEquals(1, presenter.successes);
        assertNull(presenter.failure);
    }

    @Test
    public void invalidProfileEditDoesNotPersist() {
        manager.setCurrentUser(userWithProfile("alice"));
        InMemoryUserProfileDataAccess profileAccess = new InMemoryUserProfileDataAccess();
        EditProfilePresenter presenter = new EditProfilePresenter();

        new EditUserProfileInteractor(profileAccess, presenter).execute(
                new EditUserProfileInputData(
                        "", "Smith", -1, "Other", "Designer", "", "", ""));

        assertEquals("First name is required.", presenter.failure);
        assertEquals(0, profileAccess.updateCount);
        assertEquals(0, presenter.successes);
    }

    @Test
    public void profileEditRejectsEachMissingRequiredField() {
        Object[][] cases = {
            {null, "Smith", 30, "Other", "Designer", "Bio", "", "", "First name is required."},
            {"Alice", " ", 30, "Other", "Designer", "Bio", "", "", "Last name is required."},
            {"Alice", "Smith", null, "Other", "Designer", "Bio", "", "", "Age is required."},
            {"Alice", "Smith", -1, "Other", "Designer", "Bio", "", "", "Enter a valid age."},
            {"Alice", "Smith", 30, "Other", " ", "Bio", "", "", "Occupation is required."}
        };

        for (Object[] invalidCase : cases) {
            manager.setCurrentUser(userWithProfile("alice"));
            InMemoryUserProfileDataAccess profileAccess = new InMemoryUserProfileDataAccess();
            EditProfilePresenter presenter = new EditProfilePresenter();
            new EditUserProfileInteractor(profileAccess, presenter).execute(
                    new EditUserProfileInputData(
                            (String) invalidCase[0],
                            (String) invalidCase[1],
                            (Integer) invalidCase[2],
                            (String) invalidCase[3],
                            (String) invalidCase[4],
                            (String) invalidCase[5],
                            (String) invalidCase[6],
                            (String) invalidCase[7]));

            assertEquals(invalidCase[8], presenter.failure);
            assertEquals(0, profileAccess.updateCount);
            assertEquals(0, presenter.successes);
        }
    }

    @Test
    public void profileEditRequiresAnExistingCurrentProfile() {
        InMemoryUserProfileDataAccess profileAccess = new InMemoryUserProfileDataAccess();
        EditProfilePresenter presenter = new EditProfilePresenter();
        EditUserProfileInteractor interactor = new EditUserProfileInteractor(profileAccess, presenter);
        EditUserProfileInputData validInput = new EditUserProfileInputData(
                "Alice", "Smith", 30, "Other", "Engineer", "Bio", "", "");

        manager.setCurrentUser(null);
        interactor.execute(validInput);
        assertEquals("There is no current user profile to update.", presenter.failure);

        manager.setCurrentUser(User.UserFactory("alice", "password", null));
        presenter.failure = null;
        interactor.execute(validInput);
        assertEquals("There is no current user profile to update.", presenter.failure);
        assertEquals(0, profileAccess.updateCount);
    }

    @Test
    public void profilePersistenceFailureIsPresentedWithoutSuccess() {
        manager.setCurrentUser(userWithProfile("alice"));
        InMemoryUserProfileDataAccess profileAccess = new InMemoryUserProfileDataAccess();
        profileAccess.failUpdate = true;
        EditProfilePresenter presenter = new EditProfilePresenter();

        new EditUserProfileInteractor(profileAccess, presenter).execute(
                new EditUserProfileInputData(
                        "Alicia", "Smith", 31, "Other", "Designer", "Bio", "", ""));

        assertEquals("Unable to update user profile.", presenter.failure);
        assertEquals(1, profileAccess.updateCount);
        assertEquals(0, presenter.successes);
    }

    @Test
    public void joiningOrganizationAssignsDepartmentAndUpdatesCurrentOrganization() {
        User user = userWithProfile("alice");
        manager.setCurrentUser(user);
        Organization organization = Organization.OrganizationFactory("Acme", null);
        Department department = new Department("Research", organization);
        InMemoryJoinUserDataAccess userAccess = new InMemoryJoinUserDataAccess();
        InMemoryOrganizationDataAccess organizationAccess = new InMemoryOrganizationDataAccess(organization);
        InMemoryDepartmentDataAccess departmentAccess = new InMemoryDepartmentDataAccess(department);
        JoinOrganizationPresenter presenter = new JoinOrganizationPresenter();

        new JoinOrganizationInteractor(userAccess, organizationAccess, departmentAccess, presenter)
                .execute(new JoinOrganizationInputData("Acme", "Research"));

        assertEquals(1, presenter.successes);
        assertNull(presenter.failure);
        assertEquals(1, userAccess.updateCount);
        assertEquals(organization, user.getOrganization());
        assertEquals(organization, manager.getCurrentOrg());
        assertTrue(user.getDepartments().containsKey("Research"));
        assertEquals(1, departmentAccess.assignmentCount);
    }

    @Test
    public void joiningUnknownDepartmentReportsFailureWithoutAssigningIt() {
        User user = userWithProfile("alice");
        manager.setCurrentUser(user);
        Organization organization = Organization.OrganizationFactory("Acme", null);
        InMemoryJoinUserDataAccess userAccess = new InMemoryJoinUserDataAccess();
        InMemoryOrganizationDataAccess organizationAccess = new InMemoryOrganizationDataAccess(organization);
        InMemoryDepartmentDataAccess departmentAccess =
                new InMemoryDepartmentDataAccess(new Department("Research", organization));
        JoinOrganizationPresenter presenter = new JoinOrganizationPresenter();

        new JoinOrganizationInteractor(userAccess, organizationAccess, departmentAccess, presenter)
                .execute(new JoinOrganizationInputData("Acme", "Unknown"));

        assertEquals("Department does not belong to the selected organization.", presenter.failure);
        assertEquals(0, presenter.successes);
        assertEquals(0, departmentAccess.assignmentCount);
    }

    @Test
    public void joiningOrganizationRequiresSignedInUser() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        JoinOrganizationPresenter presenter = new JoinOrganizationPresenter();

        new JoinOrganizationInteractor(
                new InMemoryJoinUserDataAccess(),
                new InMemoryOrganizationDataAccess(organization),
                new InMemoryDepartmentDataAccess(new Department("Research", organization)),
                presenter)
                .execute(new JoinOrganizationInputData("Acme", "Research"));

        assertEquals("A user must be signed up before joining an organization.", presenter.failure);
        assertEquals(0, presenter.successes);
    }

    @Test
    public void joiningOrganizationRejectsMissingInputAndUnknownOrganization() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        JoinOrganizationPresenter presenter = new JoinOrganizationPresenter();
        JoinOrganizationInteractor interactor = new JoinOrganizationInteractor(
                new InMemoryJoinUserDataAccess(),
                new InMemoryOrganizationDataAccess(organization),
                new InMemoryDepartmentDataAccess(),
                presenter);

        interactor.execute(null);
        assertEquals("Organization and department are required.", presenter.failure);
        interactor.execute(new JoinOrganizationInputData(null, "Research"));
        assertEquals("Organization and department are required.", presenter.failure);
        interactor.execute(new JoinOrganizationInputData("", "Research"));
        assertEquals("Organization and department are required.", presenter.failure);
        interactor.execute(new JoinOrganizationInputData("Acme", null));
        assertEquals("Organization and department are required.", presenter.failure);
        interactor.execute(new JoinOrganizationInputData("Acme", ""));
        assertEquals("Organization and department are required.", presenter.failure);

        manager.setCurrentUser(userWithProfile("alice"));
        interactor.execute(new JoinOrganizationInputData("Missing", "Research"));
        assertEquals("Organization does not exist.", presenter.failure);
        assertEquals(0, presenter.successes);
    }

    @Test
    public void joiningDifferentOrganizationIsRejected() {
        User user = userWithProfile("alice");
        user.setOrganization(Organization.OrganizationFactory("Other", null));
        manager.setCurrentUser(user);
        Organization selectedOrganization = Organization.OrganizationFactory("Acme", null);
        JoinOrganizationPresenter presenter = new JoinOrganizationPresenter();

        new JoinOrganizationInteractor(
                new InMemoryJoinUserDataAccess(),
                new InMemoryOrganizationDataAccess(selectedOrganization),
                new InMemoryDepartmentDataAccess(new Department("Research", selectedOrganization)),
                presenter)
                .execute(new JoinOrganizationInputData("Acme", "Research"));

        assertEquals("User already belongs to another organization.", presenter.failure);
        assertEquals(0, presenter.successes);
    }

    @Test
    public void organizationLookupFailureIsSurfaced() {
        manager.setCurrentUser(userWithProfile("alice"));
        Organization organization = Organization.OrganizationFactory("Acme", null);
        InMemoryOrganizationDataAccess organizationAccess =
                new InMemoryOrganizationDataAccess(organization);
        organizationAccess.failLookup = true;

        try {
            new JoinOrganizationInteractor(
                    new InMemoryJoinUserDataAccess(),
                    organizationAccess,
                    new InMemoryDepartmentDataAccess(),
                    new JoinOrganizationPresenter())
                    .execute(new JoinOrganizationInputData("Acme", "Research"));
        } catch (RuntimeException expected) {
            assertEquals("Could not join the organization and department.", expected.getMessage());
            assertEquals("database unavailable", expected.getCause().getMessage());
            return;
        }
        throw new AssertionError("Expected organization lookup errors to be surfaced.");
    }

    @Test
    public void joiningExistingOrganizationDoesNotRewriteMembership() {
        User user = userWithProfile("alice");
        Organization organization = Organization.OrganizationFactory("Acme", null);
        Department department = new Department("Research", organization);
        organization.addMember(user);
        user.setOrganization(organization);
        manager.setCurrentUser(user);
        InMemoryJoinUserDataAccess userAccess = new InMemoryJoinUserDataAccess();
        JoinOrganizationPresenter presenter = new JoinOrganizationPresenter();

        new JoinOrganizationInteractor(
                userAccess,
                new InMemoryOrganizationDataAccess(organization),
                new InMemoryDepartmentDataAccess(department),
                presenter)
                .execute(new JoinOrganizationInputData("Acme", "Research"));

        assertEquals(1, presenter.successes);
        assertEquals(0, userAccess.updateCount);
    }

    @Test
    public void failedDepartmentAssignmentDoesNotReportJoinSuccess() {
        User user = userWithProfile("alice");
        manager.setCurrentUser(user);
        Organization organization = Organization.OrganizationFactory("Acme", null);
        Department department = new Department("Research", organization);
        InMemoryDepartmentDataAccess departmentAccess = new InMemoryDepartmentDataAccess(department);
        departmentAccess.assignmentSucceeds = false;
        JoinOrganizationPresenter presenter = new JoinOrganizationPresenter();

        new JoinOrganizationInteractor(
                new InMemoryJoinUserDataAccess(),
                new InMemoryOrganizationDataAccess(organization),
                departmentAccess,
                presenter)
                .execute(new JoinOrganizationInputData("Acme", "Research"));

        assertEquals("Could not assign the user to the selected department.", presenter.failure);
        assertEquals(0, presenter.successes);
        assertEquals(1, departmentAccess.assignmentCount);
    }

    private static User userWithProfile(String username) {
        UserProfile profile = UserProfile.UserProfileFactory(
                username, "Alice", "Smith", 30, "Other", "Engineer",
                "Bio", "", "", null);
        return User.UserFactory(username, "password", profile);
    }

    private static InitializeDomainInteractor createDomainInitializer(
            InMemoryUserInfoDataAccess questionnaireAccess,
            InMemoryMatchingDataAccess matchingAccess) {
        return new InitializeDomainInteractor(
                new InMemoryJoinUserDataAccess(),
                new InMemoryUserProfileDataAccess(),
                questionnaireAccess,
                matchingAccess,
                new InMemoryDepartmentDataAccess(),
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

    private static FillQuestionnaireInputData validQuestionnaire() {
        return new FillQuestionnaireInputData(
                "Balanced", "Coffee", "Stay in", "Travel", "Beach", "Early bird", "Cereal");
    }

    private static FillQuestionnaireInputData questionnaireWithMissingAnswer(int missingAnswer) {
        String[] answers = {
            "Balanced", "Coffee", "Stay in", "Travel", "Beach", "Early bird", "Cereal"
        };
        answers[missingAnswer] = null;
        return new FillQuestionnaireInputData(
                answers[0], answers[1], answers[2], answers[3], answers[4], answers[5], answers[6]);
    }

    private static final class QuestionnairePresenter implements FillQuestionnaireOutputBoundary {
        private int successes;
        private String failure;

        @Override
        public void prepareSuccessView() {
            successes++;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failure = errorMessage;
        }
    }

    private static final class InMemoryUserInfoDataAccess implements UserInfoDataAccessInterface {
        private final HashMap<String, UserQuestionnaireData> data = new HashMap<>();
        private boolean failCreate;

        @Override
        public void create(UserQuestionnaireData questionnaireData) throws SQLException {
            if (failCreate) {
                throw new SQLException("database unavailable");
            }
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

    private static final class InMemoryMatchingDataAccess implements UserMatchingDataAccessInterface {
        private final HashMap<String, UserMatchingData> data = new HashMap<>();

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

    private static final class InMemoryUserProfileDataAccess implements UserProfileDataAccessInterface {
        private int updateCount;
        private boolean failUpdate;

        @Override
        public void create(String username, UserProfile profile) {
        }

        @Override
        public void update(String username, UserProfile profile) throws SQLException {
            updateCount++;
            if (failUpdate) {
                throw new SQLException("database unavailable");
            }
        }

        @Override
        public Optional<UserProfile> findByUsername(String username) {
            return Optional.empty();
        }

        @Override
        public boolean deleteByUsername(String username) {
            return false;
        }
    }

    private static final class EditProfilePresenter implements EditUserProfileOutputBoundary {
        private int successes;
        private String failure;

        @Override
        public void prepareSuccessView(EditUserProfileOutputData outputData) {
            successes++;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failure = errorMessage;
        }

        @Override
        public void switchToProfileView() {
        }
    }

    private static final class InMemoryJoinUserDataAccess implements
            UseCases.JoinOrganization.JoinOrganizationUserDataAccessInterface, LoginUserDataAccessInterface {
        private int updateCount;

        @Override
        public void create(User user) {
        }

        @Override
        public void update(String username, User user) {
            updateCount++;
        }

        @Override
        public Optional<User> findByUsername(String username) {
            return Optional.empty();
        }

        @Override
        public boolean doesUserExist(String username) {
            return false;
        }

        @Override
        public List<User> findByOrganization(String organizationName) {
            return List.of();
        }

        @Override
        public void setCurrentUsername(String username) {
        }
    }

    private static final class InMemoryOrganizationDataAccess implements OrganizationDataAccessInterface {
        private final Organization organization;
        private boolean failLookup;

        private InMemoryOrganizationDataAccess(Organization organization) {
            this.organization = organization;
        }

        @Override
        public void create(Organization organization) {
        }

        @Override
        public void update(String existingName, Organization organization) {
        }

        @Override
        public Optional<Organization> findByName(String name) throws SQLException {
            if (failLookup) {
                throw new SQLException("database unavailable");
            }
            return organization.getName().equals(name) ? Optional.of(organization) : Optional.empty();
        }

        @Override
        public List<Organization> findAll() {
            return List.of(organization);
        }
    }

    private static final class InMemoryDepartmentDataAccess implements DepartmentDataAccessInterface {
        private final List<Department> departments;
        private int assignmentCount;
        private boolean assignmentSucceeds = true;

        private InMemoryDepartmentDataAccess(Department... departments) {
            this.departments = List.of(departments);
        }

        @Override
        public void create(Department department) {
        }

        @Override
        public List<Department> findByOrganization(Organization organization) {
            return departments;
        }

        @Override
        public List<Department> findByUser(String username) {
            return List.of();
        }

        @Override
        public boolean assignToUser(String username, Department department) {
            assignmentCount++;
            return assignmentSucceeds;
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

    private static final class JoinOrganizationPresenter implements JoinOrganizationOutputBoundary {
        private int successes;
        private String failure;

        @Override
        public void prepareSuccessView() {
            successes++;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failure = errorMessage;
        }

        @Override
        public void prepareOrganizationOptions(List<String> organizationNames) {
        }

        @Override
        public void prepareDepartmentOptions(List<String> departmentNames) {
        }
    }
}
