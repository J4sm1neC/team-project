package UseCases.Core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import Entities.User;
import UseCases.MatchingSystem.MatchingSystemInterface;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class MatchingManagerTest {
    private final MatchingManager manager = new MatchingManager();
    private final UseCaseManager useCaseManager = UseCaseManager.getInstance();
    private UserContainer current;

    @Before
    public void setUp() {
        manager.clearCandidates();
        User user = User.UserFactory("alice", "password", null);
        current = new UserContainer(user, new UserQuestionnaireData("alice"), new UserMatchingData("alice"), null);
        HashMap<String, UserContainer> containers = new HashMap<>();
        containers.put("alice", current);
        useCaseManager.setCurrentUser(user);
        useCaseManager.setUserContainers(containers);
    }

    @After
    public void tearDown() {
        manager.clearCandidates();
        manager.setMatchingSystemObject(null);
        useCaseManager.setCurrentUser(null);
        useCaseManager.setCurrentOrg(null);
        useCaseManager.setUserContainers(null);
    }

    @Test
    public void singletonAndMatchingSystemAccessorWork() {
        assertSame(MatchingManager.getInstance(), MatchingManager.getInstance());
        MatchingSystemInterface system = (source, config) -> new MatchedCandidate[0];
        manager.setMatchingSystemObject(system);
        assertSame(system, manager.getMatchingSystemObject());
    }

    @Test
    public void peekingAndPollingRefillAndConsumeCandidatesInOrder() {
        UserContainer bob = container("bob");
        UserContainer carol = container("carol");
        MatchedCandidate first = new MatchedCandidate(bob, 90);
        MatchedCandidate second = new MatchedCandidate(carol, 80);
        AtomicInteger suggestions = new AtomicInteger();
        manager.setMatchingSystemObject((source, config) -> {
            assertSame(current, source);
            suggestions.incrementAndGet();
            return new MatchedCandidate[] {first, second};
        });

        assertSame(first, manager.peekCandidate());
        assertSame(first, manager.peekCandidate());
        assertSame(first, manager.pollCandidate());
        assertSame(second, manager.pollCandidate());
        assertEquals(1, suggestions.get());
    }

    @Test
    public void emptySuggestionsKeepSeenStateAndReturnNull() {
        current.getUserMatchingData().addSeenOthers("bob");
        AtomicInteger suggestions = new AtomicInteger();
        manager.setMatchingSystemObject((source, config) -> {
            suggestions.incrementAndGet();
            return new MatchedCandidate[0];
        });

        assertNull(manager.peekCandidate());
        assertTrue(current.getUserMatchingData().getSeenOthers().contains("bob"));
        assertEquals(1, suggestions.get());
        assertNull(manager.pollCandidate());
        assertEquals(2, suggestions.get());
    }

    @Test
    public void seenCandidatesCanBeRecordedAndSeenStateCanResetWithoutRefilling() {
        MatchedCandidate seen = new MatchedCandidate(container("bob"), 50);
        current.getUserMatchingData().addSeenOthers("previous");
        manager.addSeen(seen);
        assertTrue(current.getUserMatchingData().getSeenOthers().contains("bob"));

        AtomicInteger suggestions = new AtomicInteger();
        manager.setMatchingSystemObject((source, config) -> {
            suggestions.incrementAndGet();
            return new MatchedCandidate[0];
        });
        manager.resetSeen(false);

        assertTrue(current.getUserMatchingData().getSeenOthers().isEmpty());
        assertEquals(0, suggestions.get());
    }

    @Test
    public void resetCanRefillAndClearForcesTheNextReadToRefill() {
        MatchedCandidate candidate = new MatchedCandidate(container("bob"), 50);
        AtomicInteger suggestions = new AtomicInteger();
        manager.setMatchingSystemObject((source, config) -> {
            suggestions.incrementAndGet();
            return new MatchedCandidate[] {candidate};
        });

        manager.resetSeen(true);
        assertEquals(1, suggestions.get());
        assertSame(candidate, manager.peekCandidate());
        manager.clearCandidates();
        assertSame(candidate, manager.pollCandidate());
        assertEquals(2, suggestions.get());
    }

    private static UserContainer container(String username) {
        return new UserContainer(
                User.UserFactory(username, "password", null),
                new UserQuestionnaireData(username),
                new UserMatchingData(username),
                null);
    }
}
