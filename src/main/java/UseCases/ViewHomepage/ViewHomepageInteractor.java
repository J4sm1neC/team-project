package UseCases.ViewHomepage;

import DataAccess.UserProfileDataAccessInterface;
import Entities.UserProfile;
import UseCases.Core.MatchingManager;
import UseCases.Core.MatchedCandidate;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserContainer;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ViewHomepageInteractor implements ViewHomepageInputBoundary {
    private final ViewHomepageOutputBoundary presenter;
    private final UserProfileDataAccessInterface userProfileDataAccessObject;

    public ViewHomepageInteractor(
            ViewHomepageOutputBoundary presenter,
            UserProfileDataAccessInterface userProfileDataAccessObject) {
        this.presenter = presenter;
        this.userProfileDataAccessObject = userProfileDataAccessObject;
    }

    @Override
    public void execute() {
        UseCaseManager useCaseManager = UseCaseManager.getInstance();
        UserContainer userContainer = useCaseManager.getUserContainer();
        if (userContainer == null || userContainer.getUserMatchingData() == null) {
            throw new IllegalStateException("The current user's homepage data is unavailable.");
        }
        if (userContainer.getUser().getUserProfile() == null) {
            throw new IllegalStateException("The current user's profile data is unavailable.");
        }

        Set<String> suggestedMatches = new HashSet<>();
        for (MatchedCandidate candidate : MatchingManager.getInstance().getCandidates()) {
            suggestedMatches.add(candidate.getCandidate().getUsername());
        }
        Set<String> matches = userContainer.getUserMatchingData().getCollisions();

        try {
            ViewHomepageOutputData outputData = new ViewHomepageOutputData(
                    userContainer.getUsername(),
                    userContainer.getUser().getUserProfile().getProfilePictureUrl(),
                    matches,
                    getProfilePictureUrls(matches),
                    suggestedMatches,
                    getProfilePictureUrls(suggestedMatches));
            presenter.prepareSuccessView(outputData);
        } catch (SQLException e) {
            throw new RuntimeException("Could not load homepage profile pictures.", e);
        }
    }

    private Map<String, String> getProfilePictureUrls(Set<String> usernames) throws SQLException {
        Map<String, String> profilePictureUrls = new HashMap<>();
        for (String username : usernames) {
            Optional<UserProfile> profile = userProfileDataAccessObject.findByUsername(username);
            UserProfile loadedProfile = profile.orElseThrow(
                    () -> new IllegalStateException("No profile data found for match: " + username));
            profilePictureUrls.put(username, loadedProfile.getProfilePictureUrl());
        }
        return profilePictureUrls;
    }
}
