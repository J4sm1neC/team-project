package UseCases.UpdateMatchData;

import BoundaryData.InputData;

public class MatchDataInputData extends InputData{
    private final String matchCandidateUsername;
    private final boolean swipe;

    public MatchDataInputData(String matchCandidateUsername, boolean swipe) {
        this.matchCandidateUsername = matchCandidateUsername;
        this.swipe = swipe;
    }

    public String getMatchCandidateUsername() {
        return matchCandidateUsername;
    }

    public boolean getSwipe() {
        return swipe;
    }
}
