package View.MainPage;

public class UserCardData {
    private final String username;
    private final String displayName;
    private final String spotifyTopSong;

    public UserCardData(String username, String displayName) {
        this(username, displayName, "");
    }

    public UserCardData(String username, String displayName, String spotifyTopSong) {
        this.username = username;
        this.displayName = displayName;
        this.spotifyTopSong = spotifyTopSong;
    }

    public String getUsername() {return username;}
    public String getDisplayName() {return displayName;}
    public String getSpotifyTopSong() {return spotifyTopSong;}
}
