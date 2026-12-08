package UseCases.Logout;

import UseCases.Core.UseCaseManager;
import UseCases.Core.MatchingManager;
import Entities.User;

import java.util.HashMap;

public class LogoutInteractor implements LogoutInputBoundary {
    private LogoutUserDataAccessInterface userDataAccessObject;
    private LogoutOutputBoundary logoutPresenter;

    public LogoutInteractor(LogoutUserDataAccessInterface userDataAccessInterface,
                            LogoutOutputBoundary logoutOutputBoundary) {
        this.userDataAccessObject = userDataAccessInterface;
        this.logoutPresenter = logoutOutputBoundary;
    }

    @Override
    public void execute() {
        final User currentUser = UseCaseManager.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("There is no signed-in user to log out.");
        }
        final String username = currentUser.getUsername();

        userDataAccessObject.setCurrentUsername(null);
        UseCaseManager useCaseManager = UseCaseManager.getInstance();
        useCaseManager.setCurrentUser(null);
        useCaseManager.setCurrentOrg(null);
        useCaseManager.setUserContainers(new HashMap<>());
        MatchingManager.getInstance().clearCandidates();

        final LogoutOutputData logoutOutputData = new LogoutOutputData(username);
        logoutPresenter.prepareSuccessView(logoutOutputData);
    }
}
