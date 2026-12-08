package UseCases.UseCaseLayer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import DataAccess.UserMatchingDataAccessInterface;
import Entities.Organization;
import Entities.User;
import UseCases.Core.MatchedCandidate;
import UseCases.Core.MatchingManager;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserContainer;
import UseCases.Core.UserMatchingData;
import UseCases.Core.UserQuestionnaireData;
import UseCases.MatchingSystem.BasicMatching;
import UseCases.MatchingSystem.MatchingSystemConfig;
import UseCases.Suggest.SuggestInteractor;
import UseCases.Suggest.SuggestOutputData;
import UseCases.UpdateMatchData.MatchDataInputData;
import UseCases.UpdateMatchData.MatchDataInteractor;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class MatchingUseCasesIntegrationTest {
    private final UseCaseManager useCaseManager = UseCaseManager.getInstance();
    private final MatchingManager matchingManager = MatchingManager.getInstance();

    @Before
    public void resetMatchingState() {
        matchingManager.clearCandidates();
        matchingManager.setMatchingSystemObject(null);
        useCaseManager.setCurrentUser(null);
        useCaseManager.setCurrentOrg(null);
        useCaseManager.setUserContainers(new HashMap<>());
    }

    @After
    public void clearMatchingState() {
        matchingManager.clearCandidates();
        matchingManager.setMatchingSystemObject(null);
        useCaseManager.setCurrentUser(null);
        useCaseManager.setCurrentOrg(null);
        useCaseManager.setUserContainers(null);
    }

    @Test
    public void suggestionReturnsBestUnseenCoworkerAndRecordsThemAsSeen() {
        User alice = user("alice");
        User bob = user("bob");
        User carol = user("carol");
        User dave = user("dave");
        Organization organization = Organization.OrganizationFactory("Acme", null);
        organization.addMember(alice);
        organization.addMember(bob);
        organization.addMember(carol);
        organization.addMember(dave);
        alice.setOrganization(organization);

        UserMatchingData aliceMatchingData = new UserMatchingData("alice");
        aliceMatchingData.addSeenOthers("dave");
        UserContainer aliceContainer = container(alice, answers("coffee", "hiking"), aliceMatchingData);
        UserContainer bobContainer =
                container(bob, answers("tea", "hiking"), new UserMatchingData("bob"));
        UserContainer carolContainer =
                container(carol, answers("coffee", "hiking"), new UserMatchingData("carol"));
        UserContainer daveContainer =
                container(dave, answers("coffee", "hiking"), new UserMatchingData("dave"));
        useCaseManager.setCurrentUser(alice);
        useCaseManager.setUserContainers(new HashMap<>(Map.of(
                "alice", aliceContainer,
                "bob", bobContainer,
                "carol", carolContainer,
                "dave", daveContainer)));
        matchingManager.setMatchingSystemObject(new BasicMatching());

        AtomicReference<SuggestOutputData> output = new AtomicReference<>();
        new SuggestInteractor(output::set).execute();

        assertNotNull(output.get());
        assertEquals("carol", output.get().getSuggestion().getCandidate().getUsername());
        assertEquals(Integer.valueOf(2), output.get().getSuggestion().getScore());
        assertTrue(aliceMatchingData.getSeenOthers().contains("carol"));
        assertTrue(aliceMatchingData.getSeenOthers().contains("dave"));
        assertFalse(aliceMatchingData.getSeenOthers().contains("bob"));
    }

    @Test
    public void basicMatchingKeepsTheHighestScoringCandidateWithinTheConfiguredLimit() {
        User alice = user("alice");
        User bob = user("bob");
        User carol = user("carol");
        User dave = user("dave");
        Organization organization = Organization.OrganizationFactory("Acme", null);
        for (User coworker : new User[] {alice, bob, carol, dave}) {
            organization.addMember(coworker);
        }
        alice.setOrganization(organization);
        UserContainer source = container(alice, answers("match"), new UserMatchingData("alice"));

        HashMap<String, UserContainer> containers = new HashMap<>();
        containers.put("alice", source);
        for (User coworker : organization.getMembers().values()) {
            if (!coworker.getUsername().equals("alice")) {
                UserContainer coworkerContainer = container(
                        coworker, new HashMap<>(), new UserMatchingData(coworker.getUsername()));
                containers.put(coworker.getUsername(), coworkerContainer);
            }
        }
        useCaseManager.setUserContainers(containers);

        int candidateIndex = 0;
        for (User coworker : alice.getCoworkers(false).values()) {
            UserQuestionnaireData data =
                    containers.get(coworker.getUsername()).getUserQuestionnaireData();
            data.updateData("answer0", candidateIndex++ == 0 ? "miss" : "match");
        }

        MatchedCandidate[] suggestions =
                new BasicMatching().suggest(source, new MatchingSystemConfig(1, false));

        assertEquals(1, suggestions.length);
        assertTrue(suggestions[0].getScore() == 1);
    }

    @Test
    public void basicMatchingReturnsNoCandidatesWhenSourceHasNoOrganization() {
        MatchedCandidate[] suggestions = new BasicMatching().suggest(
                container(user("alice"), answers("match"), new UserMatchingData("alice")),
                new MatchingSystemConfig(1, false));

        assertEquals(0, suggestions.length);
    }

    @Test
    public void positiveSwipeRecordsMutualInterestAndPersistsBothUsers() {
        User alice = user("alice");
        User bob = user("bob");
        UserMatchingData aliceData = new UserMatchingData("alice");
        UserMatchingData bobData = new UserMatchingData("bob");
        aliceData.addIncoming("bob");
        HashMap<String, UserContainer> containers = new HashMap<>();
        containers.put("alice", container(alice, answers("coffee"), aliceData));
        containers.put("bob", container(bob, answers("tea"), bobData));
        useCaseManager.setCurrentUser(alice);
        useCaseManager.setUserContainers(containers);

        InMemoryMatchingDataAccess matchingDataAccess = new InMemoryMatchingDataAccess();
        new MatchDataInteractor(matchingDataAccess).execute(new MatchDataInputData("bob", true));

        assertTrue(aliceData.getSeenOthers().contains("bob"));
        assertTrue(aliceData.getOutgoings().contains("bob"));
        assertTrue(bobData.getIncomings().contains("alice"));
        assertTrue(aliceData.getCollisions().contains("bob"));
        assertTrue(bobData.getCollisions().contains("alice"));
        assertEquals(2, matchingDataAccess.updated.size());
        assertTrue(matchingDataAccess.updated.contains(aliceData));
        assertTrue(matchingDataAccess.updated.contains(bobData));
    }

    @Test
    public void negativeSwipeMarksCandidateSeenWithoutCreatingInterest() {
        User alice = user("alice");
        User bob = user("bob");
        UserMatchingData aliceData = new UserMatchingData("alice");
        UserMatchingData bobData = new UserMatchingData("bob");
        HashMap<String, UserContainer> containers = new HashMap<>();
        containers.put("alice", container(alice, answers("coffee"), aliceData));
        containers.put("bob", container(bob, answers("tea"), bobData));
        useCaseManager.setCurrentUser(alice);
        useCaseManager.setUserContainers(containers);

        InMemoryMatchingDataAccess matchingDataAccess = new InMemoryMatchingDataAccess();
        new MatchDataInteractor(matchingDataAccess).execute(new MatchDataInputData("bob", false));

        assertTrue(aliceData.getSeenOthers().contains("bob"));
        assertTrue(aliceData.getOutgoings().isEmpty());
        assertTrue(bobData.getIncomings().isEmpty());
        assertEquals(1, matchingDataAccess.updated.size());
        assertEquals(aliceData, matchingDataAccess.updated.get(0));
    }

    @Test
    public void positiveSwipeWithoutPriorInterestDoesNotCreateAMutualMatch() {
        User alice = user("alice");
        User bob = user("bob");
        UserMatchingData aliceData = new UserMatchingData("alice");
        UserMatchingData bobData = new UserMatchingData("bob");
        useCaseManager.setCurrentUser(alice);
        useCaseManager.setUserContainers(new HashMap<>(Map.of(
                "alice", container(alice, answers("coffee"), aliceData),
                "bob", container(bob, answers("tea"), bobData))));

        InMemoryMatchingDataAccess matchingDataAccess = new InMemoryMatchingDataAccess();
        new MatchDataInteractor(matchingDataAccess).execute(new MatchDataInputData("bob", true));

        assertTrue(aliceData.getOutgoings().contains("bob"));
        assertTrue(bobData.getIncomings().contains("alice"));
        assertFalse(aliceData.getCollisions().contains("bob"));
        assertFalse(bobData.getCollisions().contains("alice"));
        assertEquals(2, matchingDataAccess.updated.size());
    }

    @Test
    public void swipePersistenceFailureIsSurfaced() {
        User alice = user("alice");
        UserMatchingData aliceData = new UserMatchingData("alice");
        useCaseManager.setCurrentUser(alice);
        useCaseManager.setUserContainers(new HashMap<>(Map.of(
                "alice", container(alice, answers("coffee"), aliceData))));
        UserMatchingDataAccessInterface failingAccess = new InMemoryMatchingDataAccess() {
            @Override
            public void update(UserMatchingData matchingData) throws SQLException {
                throw new SQLException("database unavailable");
            }
        };

        try {
            new MatchDataInteractor(failingAccess).execute(new MatchDataInputData("bob", false));
        } catch (RuntimeException expected) {
            assertEquals("Could not save user matching data.", expected.getMessage());
            assertEquals("database unavailable", expected.getCause().getMessage());
            return;
        }
        throw new AssertionError("Expected failed persistence to be reported.");
    }

    private static User user(String username) {
        return User.UserFactory(username, "password", null);
    }

    private static UserContainer container(
            User user, HashMap<String, Object> answers, UserMatchingData matchingData) {
        return new UserContainer(user, new UserQuestionnaireData(user.getUsername(), answers), matchingData, null);
    }

    private static HashMap<String, Object> answers(String... values) {
        HashMap<String, Object> result = new HashMap<>();
        for (int i = 0; i < values.length; i++) {
            result.put("answer" + i, values[i]);
        }
        return result;
    }

    private static class InMemoryMatchingDataAccess implements UserMatchingDataAccessInterface {
        private final java.util.List<UserMatchingData> updated = new java.util.ArrayList<>();

        @Override
        public void create(UserMatchingData matchingData) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void update(UserMatchingData matchingData) throws SQLException {
            updated.add(matchingData);
        }

        @Override
        public void updatePreferences(UserMatchingData matchingData) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<UserMatchingData> findByUsername(String username) {
            throw new UnsupportedOperationException();
        }
    }
}
