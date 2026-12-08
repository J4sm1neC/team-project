package UseCases.UpdateMatchData;

import DataAccess.UserMatchingDataAccessInterface;
import Entities.User;
import UseCases.Core.UseCaseManager;
import UseCases.Core.MatchingManager;
import UseCases.Core.UserContainer;
import UseCases.Core.UserMatchingData;

import java.sql.SQLException;

public class MatchDataInteractor implements MatchDataInputBoundary {
    private final UserMatchingDataAccessInterface userMatchingDataAccessObject;

    public MatchDataInteractor(UserMatchingDataAccessInterface userMatchingDataAccessObject) {
        this.userMatchingDataAccessObject = userMatchingDataAccessObject;
    }

    @Override
    public void execute(MatchDataInputData inputData) {
        final UseCaseManager useCaseManager = UseCaseManager.getInstance();
        final User user = useCaseManager.getCurrentUser();
        final String matchCandidateUsername = inputData.getMatchCandidateUsername();
        final UserContainer userContainer = useCaseManager.getUserContainer();
        final UserMatchingData userMatchData = userContainer.getUserMatchingData();

        MatchingManager.getInstance().markCandidateSeen(matchCandidateUsername);
        if (!inputData.getSwipe()) {
            save(userMatchData);
            return;
        }

        final UserContainer matchCandidateUserContainer = useCaseManager.getUserContainer(matchCandidateUsername);
        final UserMatchingData matchCandidateMatchData = matchCandidateUserContainer.getUserMatchingData();
        userMatchData.addOutgoing(matchCandidateUsername);
        matchCandidateMatchData.addIncoming(user.getUsername());

        if (userMatchData.getIncomings().contains(matchCandidateUsername)
            && matchCandidateMatchData.getIncomings().contains(user.getUsername())) {
        userMatchData.addCollision(matchCandidateUsername);
        matchCandidateMatchData.addCollision(user.getUsername());
        }

        save(userMatchData);
        save(matchCandidateMatchData);
    }

    private void save(UserMatchingData matchingData) {
        try {
        userMatchingDataAccessObject.update(matchingData);
        } catch (SQLException e) {
        throw new RuntimeException("Could not save user matching data.", e);
        }
    }
}
