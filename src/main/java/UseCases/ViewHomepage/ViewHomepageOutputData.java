package UseCases.ViewHomepage;

import BoundaryData.OutputData;

import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ViewHomepageOutputData extends OutputData {
    private final String username;
    private final String profilePictureUrl;
    private final Set<String> matches;
    private final Map<String, String> matchProfilePictureUrls;
    private final Map<String, String> matchSpotifyTopSongs;
    private final Set<String> suggestedMatches;
    private final Map<String, String> suggestedMatchProfilePictureUrls;
    private final Map<String, String> suggestedMatchSpotifyTopSongs;

    public ViewHomepageOutputData(
            String username,
            String profilePictureUrl,
            Set<String> matches,
            Map<String, String> matchProfilePictureUrls,
            Map<String, String> matchSpotifyTopSongs,
            Set<String> suggestedMatches,
            Map<String, String> suggestedMatchProfilePictureUrls,
            Map<String, String> suggestedMatchSpotifyTopSongs) {
        this.username = username;
        this.profilePictureUrl = profilePictureUrl;
        this.matches = new HashSet<>(matches);
        this.matchProfilePictureUrls = new HashMap<>(matchProfilePictureUrls);
        this.matchSpotifyTopSongs = new HashMap<>(matchSpotifyTopSongs);
        this.suggestedMatches = new HashSet<>(suggestedMatches);
        this.suggestedMatchProfilePictureUrls = new HashMap<>(suggestedMatchProfilePictureUrls);
        this.suggestedMatchSpotifyTopSongs = new HashMap<>(suggestedMatchSpotifyTopSongs);
    }

    public String getUsername() {
        return username;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public Set<String> getMatches() {
        return new HashSet<>(matches);
    }

    public Map<String, String> getMatchProfilePictureUrls() {
        return new HashMap<>(matchProfilePictureUrls);
    }

    public Map<String, String> getMatchSpotifyTopSongs() {
        return new HashMap<>(matchSpotifyTopSongs);
    }

    public Set<String> getSuggestedMatches() {
        return new HashSet<>(suggestedMatches);
    }

    public Map<String, String> getSuggestedMatchProfilePictureUrls() {
        return new HashMap<>(suggestedMatchProfilePictureUrls);
    }

    public Map<String, String> getSuggestedMatchSpotifyTopSongs() {
        return new HashMap<>(suggestedMatchSpotifyTopSongs);
    }
}
