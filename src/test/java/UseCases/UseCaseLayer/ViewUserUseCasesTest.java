package UseCases.UseCaseLayer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import DataAccess.DepartmentDataAccessInterface;
import DataAccess.SpotifyMusicProfileDataAccessInterface;
import DataAccess.UserDataAccessInterface;
import DataAccess.UserInfoDataAccessInterface;
import DataAccess.UserProfileDataAccessInterface;
import Entities.Department;
import Entities.Organization;
import Entities.User;
import Entities.UserProfile;
import java.sql.SQLException;
import java.time.Instant;
import UseCases.Core.MatchedCandidate;
import UseCases.Core.MatchingManager;
import UseCases.Core.UseCaseManager;
import UseCases.Core.CachedMusicProfile;
import UseCases.Core.MusicProfile;
import UseCases.Core.UserContainer;
import UseCases.Core.UserMatchingData;
import UseCases.Core.UserQuestionnaireData;
import UseCases.ViewHomepage.ViewHomepageInteractor;
import UseCases.ViewHomepage.ViewHomepageOutputBoundary;
import UseCases.ViewHomepage.ViewHomepageOutputData;
import UseCases.ViewUserData.ViewUserDataInputData;
import UseCases.ViewUserData.ViewUserDataInteractor;
import UseCases.ViewUserData.ViewUserDataOutputBoundary;
import UseCases.ViewUserData.ViewUserDataOutputData;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class ViewUserUseCasesTest {
    private final UseCaseManager useCaseManager = UseCaseManager.getInstance();
    private final MatchingManager matchingManager = MatchingManager.getInstance();

    @Before
    public void resetSession() {
        useCaseManager.setCurrentUser(null);
        useCaseManager.setCurrentOrg(null);
        useCaseManager.setUserContainers(new HashMap<>());
        matchingManager.clearCandidates();
        matchingManager.setMatchingSystemObject(null);
    }

    @After
    public void clearSession() {
        useCaseManager.setCurrentUser(null);
        useCaseManager.setCurrentOrg(null);
        useCaseManager.setUserContainers(null);
        matchingManager.clearCandidates();
        matchingManager.setMatchingSystemObject(null);
    }

    @Test
    public void homepageIncludesMutualMatchesAndQueuedSuggestions() {
        User alice = user("alice", profile("alice", "https://img.test/alice.png"));
        User bob = user("bob", profile("bob", "https://img.test/bob.png"));
        User carol = user("carol", profile("carol", "https://img.test/carol.png"));
        UserMatchingData matchingData = new UserMatchingData("alice");
        matchingData.addCollision("bob");
        UserContainer aliceContainer = container(alice, matchingData);
        UserContainer carolContainer = container(carol, new UserMatchingData("carol"));
        useCaseManager.setCurrentUser(alice);
        useCaseManager.setUserContainers(new HashMap<>(Map.of(
                "alice", aliceContainer,
                "bob", container(bob, new UserMatchingData("bob")),
                "carol", carolContainer)));
        matchingManager.setMatchingSystemObject((source, config) ->
                new MatchedCandidate[] {new MatchedCandidate(carolContainer, 4)});
        InMemoryUserProfiles profiles = new InMemoryUserProfiles();
        profiles.profiles.put("bob", bob.getUserProfile());
        profiles.profiles.put("carol", carol.getUserProfile());
        InMemorySpotifyMusicProfiles spotifyProfiles = new InMemorySpotifyMusicProfiles();
        spotifyProfiles.profiles.put("bob", new CachedMusicProfile(
                new MusicProfile("spotify-bob", "Song", "Top Artist", "Artist", "Indie"),
                Instant.EPOCH));
        HomepagePresenter presenter = new HomepagePresenter();

        new ViewHomepageInteractor(presenter, profiles, spotifyProfiles).execute();

        assertEquals("alice", presenter.output.getUsername());
        assertEquals("https://img.test/alice.png", presenter.output.getProfilePictureUrl());
        assertEquals(java.util.Set.of("bob"), presenter.output.getMatches());
        assertEquals("https://img.test/bob.png", presenter.output.getMatchProfilePictureUrls().get("bob"));
        assertEquals(java.util.Set.of("carol"), presenter.output.getSuggestedMatches());
        assertEquals("https://img.test/carol.png",
                presenter.output.getSuggestedMatchProfilePictureUrls().get("carol"));
        assertEquals("Song — Artist", presenter.output.getMatchSpotifyTopSongs().get("bob"));
        assertEquals("", presenter.output.getSuggestedMatchSpotifyTopSongs().get("carol"));
    }

    @Test
    public void viewingOwnUserDataIncludesQuestionnaireAndEditableFlag() {
        User alice = user("alice", profile("alice", "https://img.test/alice.png"));
        Organization organization = Organization.OrganizationFactory("Acme", null);
        Department department = new Department("Research", organization);
        organization.addDepartment(department);
        organization.addMember(alice);
        alice.setOrganization(organization);
        alice.addDepartment(department);
        useCaseManager.setCurrentUser(alice);
        UserQuestionnaireData questionnaire = questionnaire("alice");

        InMemoryUserData users = new InMemoryUserData(alice);
        InMemoryUserProfiles profiles = new InMemoryUserProfiles();
        profiles.profiles.put("alice", alice.getUserProfile());
        InMemoryUserInfo questionnaires = new InMemoryUserInfo(questionnaire);
        ViewUserDataPresenter presenter = new ViewUserDataPresenter();

        new ViewUserDataInteractor(
                users, profiles, new InMemoryDepartments(department), questionnaires, presenter)
                .execute(new ViewUserDataInputData("alice"));

        assertNull(presenter.failure);
        assertTrue(presenter.output.getEditable());
        assertEquals("Acme", presenter.output.getOrganizationName());
        assertEquals(java.util.Set.of("Research"), presenter.output.getDepartmentNames());
        assertEquals("Coffee", presenter.output.getFavDrink());
        assertEquals("Alice", presenter.output.getFirstName());
    }

    @Test
    public void viewingMissingUserReportsFailure() {
        ViewUserDataPresenter presenter = new ViewUserDataPresenter();
        new ViewUserDataInteractor(
                new InMemoryUserData(null),
                new InMemoryUserProfiles(),
                new InMemoryDepartments(),
                new InMemoryUserInfo(null),
                presenter)
                .execute(new ViewUserDataInputData("missing"));

        assertEquals("missing: Account does not exist.", presenter.failure);
        assertNull(presenter.output);
    }

    @Test
    public void viewingAnotherUserWithoutOrganizationIsNotEditable() {
        User bob = user("bob", profile("bob", "https://img.test/bob.png"));
        useCaseManager.setCurrentUser(user("alice", profile("alice", "")));
        InMemoryUserProfiles profiles = new InMemoryUserProfiles();
        profiles.profiles.put("bob", bob.getUserProfile());
        ViewUserDataPresenter presenter = new ViewUserDataPresenter();

        new ViewUserDataInteractor(
                new InMemoryUserData(bob),
                profiles,
                new InMemoryDepartments(),
                new InMemoryUserInfo(questionnaire("bob")),
                presenter)
                .execute(new ViewUserDataInputData("bob"));

        assertNull(presenter.failure);
        assertFalse(presenter.output.getEditable());
        assertNull(presenter.output.getOrganizationName());
        assertTrue(presenter.output.getDepartmentNames().isEmpty());
    }

    @Test
    public void viewingUserReportsMissingProfileAndQuestionnaireData() {
        User bob = user("bob", profile("bob", "https://img.test/bob.png"));
        ViewUserDataPresenter missingProfilePresenter = new ViewUserDataPresenter();
        new ViewUserDataInteractor(
                new InMemoryUserData(bob),
                new InMemoryUserProfiles(),
                new InMemoryDepartments(),
                new InMemoryUserInfo(questionnaire("bob")),
                missingProfilePresenter)
                .execute(new ViewUserDataInputData("bob"));
        assertEquals("bob: Profile data is unavailable.", missingProfilePresenter.failure);

        InMemoryUserProfiles profiles = new InMemoryUserProfiles();
        profiles.profiles.put("bob", bob.getUserProfile());
        ViewUserDataPresenter missingQuestionnairePresenter = new ViewUserDataPresenter();
        new ViewUserDataInteractor(
                new InMemoryUserData(bob),
                profiles,
                new InMemoryDepartments(),
                new InMemoryUserInfo(null),
                missingQuestionnairePresenter)
                .execute(new ViewUserDataInputData("bob"));
        assertEquals("bob: Questionnaire data is unavailable.", missingQuestionnairePresenter.failure);
    }

    @Test
    public void homepageFailsClearlyWhenAStoredMatchHasNoProfile() {
        User alice = user("alice", profile("alice", "https://img.test/alice.png"));
        UserMatchingData matchingData = new UserMatchingData("alice");
        matchingData.addCollision("bob");
        useCaseManager.setCurrentUser(alice);
        useCaseManager.setUserContainers(new HashMap<>(Map.of(
                "alice", container(alice, matchingData))));
        matchingManager.setMatchingSystemObject((source, config) -> new MatchedCandidate[0]);
        ViewHomepageInteractor interactor =
                new ViewHomepageInteractor(
                        new HomepagePresenter(), new InMemoryUserProfiles(), new InMemorySpotifyMusicProfiles());

        try {
            interactor.execute();
        } catch (IllegalStateException expected) {
            assertEquals("No profile data found for match: bob", expected.getMessage());
            return;
        }
        throw new AssertionError("Expected missing match profile data to fail.");
    }

    @Test
    public void homepageRequiresUserContainerMatchingDataAndProfile() {
        ViewHomepageInteractor interactor =
                new ViewHomepageInteractor(
                        new HomepagePresenter(), new InMemoryUserProfiles(), new InMemorySpotifyMusicProfiles());

        useCaseManager.setCurrentUser(user("alice", profile("alice", "")));
        useCaseManager.setUserContainers(new HashMap<>());
        assertHomepageFailure(interactor, "The current user's homepage data is unavailable.");

        User aliceWithoutMatchingData = user("alice", profile("alice", ""));
        useCaseManager.setUserContainers(new HashMap<>(Map.of(
                "alice", new UserContainer(aliceWithoutMatchingData, questionnaire("alice"), null, null))));
        assertHomepageFailure(interactor, "The current user's homepage data is unavailable.");

        User aliceWithoutProfile = user("alice", null);
        useCaseManager.setUserContainers(new HashMap<>(Map.of(
                "alice", container(aliceWithoutProfile, new UserMatchingData("alice")))));
        assertHomepageFailure(interactor, "The current user's profile data is unavailable.");
    }

    @Test
    public void homepageSurfacesProfileLookupFailures() {
        User alice = user("alice", profile("alice", ""));
        UserMatchingData matchingData = new UserMatchingData("alice");
        matchingData.addCollision("bob");
        useCaseManager.setCurrentUser(alice);
        useCaseManager.setUserContainers(new HashMap<>(Map.of(
                "alice", container(alice, matchingData))));
        matchingManager.setMatchingSystemObject((source, config) -> new MatchedCandidate[0]);
        UserProfileDataAccessInterface profiles = new InMemoryUserProfiles() {
            @Override
            public Optional<UserProfile> findByUsername(String username) throws SQLException {
                throw new SQLException("database unavailable");
            }
        };

        try {
            new ViewHomepageInteractor(
                    new HomepagePresenter(), profiles, new InMemorySpotifyMusicProfiles()).execute();
        } catch (RuntimeException expected) {
            assertEquals("Could not load homepage match data.", expected.getMessage());
            assertEquals("database unavailable", expected.getCause().getMessage());
            return;
        }
        throw new AssertionError("Expected failed profile lookups to be surfaced.");
    }

    @Test
    public void viewUserDataConvertsPersistenceErrorsToFailureView() {
        ViewUserDataPresenter presenter = new ViewUserDataPresenter();
        UserInfoDataAccessInterface questionnaires = new InMemoryUserInfo(null) {
            @Override
            public Optional<UserQuestionnaireData> findByUsername(String username) throws SQLException {
                throw new SQLException("database unavailable");
            }
        };

        new ViewUserDataInteractor(
                new InMemoryUserData(user("bob", profile("bob", ""))),
                new InMemoryUserProfiles(),
                new InMemoryDepartments(),
                questionnaires,
                presenter)
                .execute(new ViewUserDataInputData("bob"));

        assertEquals("Unable to load user data.", presenter.failure);
    }

    private static User user(String username, UserProfile profile) {
        return User.UserFactory(username, "password", profile);
    }

    private static UserProfile profile(String username, String imageUrl) {
        return UserProfile.UserProfileFactory(
                username, "Alice", "Smith", 30, "Other", "Engineer", "Bio", "", imageUrl, null);
    }

    private static UserContainer container(User user, UserMatchingData matchingData) {
        return new UserContainer(user, questionnaire(user.getUsername()), matchingData, null);
    }

    private static UserQuestionnaireData questionnaire(String username) {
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

    private static void assertHomepageFailure(ViewHomepageInteractor interactor, String expectedMessage) {
        try {
            interactor.execute();
        } catch (IllegalStateException expected) {
            assertEquals(expectedMessage, expected.getMessage());
            return;
        }
        throw new AssertionError("Expected homepage to reject incomplete current-user data.");
    }

    private static final class HomepagePresenter implements ViewHomepageOutputBoundary {
        private ViewHomepageOutputData output;

        @Override
        public void prepareSuccessView(ViewHomepageOutputData outputData) {
            output = outputData;
        }
    }

    private static final class ViewUserDataPresenter implements ViewUserDataOutputBoundary {
        private ViewUserDataOutputData output;
        private String failure;

        @Override
        public void prepareSuccessView(ViewUserDataOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failure = errorMessage;
        }
    }

    private static class InMemoryUserProfiles implements UserProfileDataAccessInterface {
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
        public Optional<UserProfile> findByUsername(String username) throws SQLException {
            return Optional.ofNullable(profiles.get(username));
        }

        @Override
        public boolean deleteByUsername(String username) {
            return profiles.remove(username) != null;
        }
    }

    private static final class InMemorySpotifyMusicProfiles implements SpotifyMusicProfileDataAccessInterface {
        private final Map<String, CachedMusicProfile> profiles = new HashMap<>();

        @Override
        public Optional<CachedMusicProfile> findByUsername(String username) {
            return Optional.ofNullable(profiles.get(username));
        }

        @Override
        public void save(String username, MusicProfile profile, Instant fetchedAt) {
            profiles.put(username, new CachedMusicProfile(profile, fetchedAt));
        }
    }

    private static class InMemoryUserData implements UserDataAccessInterface {
        private final User user;

        private InMemoryUserData(User user) {
            this.user = user;
        }

        @Override
        public void create(User user) {
        }

        @Override
        public void update(String username, User user) {
        }

        @Override
        public Optional<User> findByUsername(String username) throws SQLException {
            return user != null && user.getUsername().equals(username) ? Optional.of(user) : Optional.empty();
        }

        @Override
        public boolean doesUserExist(String username) {
            return user != null && user.getUsername().equals(username);
        }
    }

    private static class InMemoryUserInfo implements UserInfoDataAccessInterface {
        private final UserQuestionnaireData questionnaire;

        private InMemoryUserInfo(UserQuestionnaireData questionnaire) {
            this.questionnaire = questionnaire;
        }

        @Override
        public void create(UserQuestionnaireData questionnaireData) {
        }

        @Override
        public void update(UserQuestionnaireData questionnaireData) {
        }

        @Override
        public Optional<UserQuestionnaireData> findByUsername(String username) throws SQLException {
            return questionnaire != null && questionnaire.getUsername().equals(username)
                    ? Optional.of(questionnaire)
                    : Optional.empty();
        }
    }

    private static final class InMemoryDepartments implements DepartmentDataAccessInterface {
        private final List<Department> departments;

        private InMemoryDepartments(Department... departments) {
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
            return departments;
        }

        @Override
        public boolean assignToUser(String username, Department department) {
            return true;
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
}
