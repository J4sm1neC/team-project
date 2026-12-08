package InterfaceAdapter.Homepage;

import InterfaceAdapter.State;

import java.util.HashSet;
import java.util.Set;

public class HomepageState implements State {
    private String username = "";
    private String profilePictureUrl;
    private Set<MatchCard> suggestedMatches = new HashSet<>();
    private Set<MatchCard> matches = new HashSet<>();

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public Set<MatchCard> getSuggestedMatches() {
        return suggestedMatches;
    }

    public void setSuggestedMatches(Set<MatchCard> suggestedMatches) {
        this.suggestedMatches = new HashSet<>(suggestedMatches);
    }

    public Set<MatchCard> getMatches() {
        return matches;
    }

    public void setMatches(Set<MatchCard> matches) {
        this.matches = new HashSet<>(matches);
    }

    public static final class MatchCard {
        private final String username;
        private final String profilePictureUrl;
        private final String spotifyTopSong;

        public MatchCard(String username, String profilePictureUrl) {
            this(username, profilePictureUrl, "");
        }

        public MatchCard(String username, String profilePictureUrl, String spotifyTopSong) {
            this.username = username;
            this.profilePictureUrl = profilePictureUrl;
            this.spotifyTopSong = spotifyTopSong;
        }

        public String getUsername() {
            return username;
        }

        public String getProfilePictureUrl() {
            return profilePictureUrl;
        }

        public String getSpotifyTopSong() {
            return spotifyTopSong;
        }
    }
}
