package UseCases.Core;


import UseCases.MatchingSystem.MatchingSystemInterface;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public class MatchingManager {
    private static MatchingManager instance;
    private final ArrayDeque<MatchedCandidate> candidates;
    private MatchingSystemInterface matchingSystemObject;

    public MatchingManager() {
        this.candidates = new ArrayDeque<>();
    }

    public static MatchingManager getInstance() {
        if (instance == null) {
            instance = new MatchingManager();
        }
        return instance;
    }

    private boolean refillCandidates() {
        UserContainer currentUserContainer = UseCaseManager.getInstance().getUserContainer();
        MatchedCandidate[] suggestions = matchingSystemObject.suggest(currentUserContainer);
        if (suggestions.length == 0) {
            return false;
        }
        candidates.addAll(Arrays.asList(suggestions));
        return true;
    }

    private void ensureCandidates() {
        if (candidates.isEmpty()) {
            refillCandidates();
        }
    }

    public List<MatchedCandidate> getCandidates() {
        ensureCandidates();
        return new ArrayList<>(candidates);
    }

    public MatchedCandidate peekCandidate() {
        ensureCandidates();
        return candidates.peekFirst();
    }

    public MatchedCandidate pollCandidate() {
        ensureCandidates();
        return candidates.pollFirst();
    }

    public void addSeen(MatchedCandidate seen) {
        String seenUsername = seen.getCandidate().getUsername();
        UseCaseManager.getInstance().getUserContainer()
                .getUserMatchingData().addSeenOthers(seenUsername);
    }

    public void markCandidateSeen(String username) {
        UseCaseManager.getInstance().getUserContainer()
                .getUserMatchingData().addSeenOthers(username);
        candidates.removeIf(candidate -> username.equals(candidate.getCandidate().getUsername()));
    }

    public void resetSeen(boolean refill) {
        UseCaseManager.getInstance().getUserContainer()
                .getUserMatchingData().setSeenOthers(new HashSet<>());
        if (refill) {
            refillCandidates();
        }
    }

    public void clearCandidates() {
        candidates.clear();
    }

    public MatchingSystemInterface getMatchingSystemObject() {
        return matchingSystemObject;
    }

    public void setMatchingSystemObject(MatchingSystemInterface matchingSystemObject) {
        this.matchingSystemObject = matchingSystemObject;
    }
}
