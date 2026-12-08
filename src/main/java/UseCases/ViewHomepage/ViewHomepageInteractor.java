package UseCases.ViewHomepage;

import DataAccess.UserProfileDataAccessInterface;
import DataAccess.SpotifyMusicProfileDataAccessInterface;
import Entities.UserProfile;
import UseCases.Core.CachedMusicProfile;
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
    private final SpotifyMusicProfileDataAccessInterface spotifyMusicProfileDataAccessObject;

    public ViewHomepageInteractor(
            ViewHomepageOutputBoundary presenter,
            UserProfileDataAccessInterface userProfileDataAccessObject,
            SpotifyMusicProfileDataAccessInterface spotifyMusicProfileDataAccessObject) {
        this.presenter = presenter;
        this.userProfileDataAccessObject = userProfileDataAccessObject;
        this.spotifyMusicProfileDataAccessObject = spotifyMusicProfileDataAccessObject;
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
                    getSpotifyTopSongs(matches),
                    suggestedMatches,
                    getProfilePictureUrls(suggestedMatches),
                    getSpotifyTopSongs(suggestedMatches));
            presenter.prepareSuccessView(outputData);
        } catch (SQLException e) {
            throw new RuntimeException("Could not load homepage match data.", e);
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

    private Map<String, String> getSpotifyTopSongs(Set<String> usernames) throws SQLException {
        Map<String, String> topSongs = new HashMap<>();
        for (String username : usernames) {
            Optional<CachedMusicProfile> cachedProfile =
                    spotifyMusicProfileDataAccessObject.findByUsername(username);
            if (cachedProfile.isEmpty()) {
                topSongs.put(username, "");
                continue;
            }

            String track = cachedProfile.get().getMusicProfile().getTopTrack();
            String artist = cachedProfile.get().getMusicProfile().getTopTrackArtist();
            if (track == null || track.trim().isEmpty()) {
                topSongs.put(username, "");
            } else if (artist == null || artist.trim().isEmpty()) {
                topSongs.put(username, track);
            } else {
                topSongs.put(username, track + " — " + artist);
            }
        }
        return topSongs;
    }
}
