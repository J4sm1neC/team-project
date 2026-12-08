package InterfaceAdapter.Homepage;

import UseCases.UpdateMatchData.MatchDataInputBoundary;
import UseCases.UpdateMatchData.MatchDataInputData;
import UseCases.ViewHomepage.ViewHomepageInputBoundary;
import UseCases.ViewUserData.ViewUserDataInputBoundary;
import UseCases.ViewUserData.ViewUserDataInputData;

public class HomepageController {
    private final ViewHomepageInputBoundary viewHomepageInteractor;
    private final MatchDataInputBoundary matchDataInteractor;
    private final ViewUserDataInputBoundary viewUserDataInteractor;

    public HomepageController(
            ViewHomepageInputBoundary viewHomepageInteractor,
            MatchDataInputBoundary matchDataInteractor,
            ViewUserDataInputBoundary viewUserDataInteractor) {
        this.viewHomepageInteractor = viewHomepageInteractor;
        this.matchDataInteractor = matchDataInteractor;
        this.viewUserDataInteractor = viewUserDataInteractor;
    }

    public void execute() {
        viewHomepageInteractor.execute();
    }

    public void yes(String matchCandidateUsername) {
        updateMatchData(matchCandidateUsername, true);
    }

    public void no(String matchCandidateUsername) {
        updateMatchData(matchCandidateUsername, false);
    }

    public void viewUserData(String username) {
        viewUserDataInteractor.execute(new ViewUserDataInputData(username));
    }

    private void updateMatchData(String matchCandidateUsername, boolean swipe) {
        matchDataInteractor.execute(new MatchDataInputData(matchCandidateUsername, swipe));
        viewHomepageInteractor.execute();
    }
}
