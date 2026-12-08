package Development.Generators;

import UseCases.Core.MusicProfile;
import java.util.UUID;

public class MusicProfileGenerator {
    public static MusicProfile generate() {
        return generate(generateDemoSpotifyUserId());
    }

    public static MusicProfile generate(String spotifyUserId) {
        if (spotifyUserId == null || spotifyUserId.isEmpty()) {
            throw new IllegalArgumentException("A demo Spotify user ID is required.");
        }
        GeneratorManager generator = GeneratorManager.getInstance();
        String[] trackAndArtist = generator.generateRandomMusicTrackAndArtist();
        return new MusicProfile(
                spotifyUserId,
                trackAndArtist[0],
                generator.generateRandomMusicArtist(),
                trackAndArtist[1],
                generator.generateRandomMusicGenre()
        );
    }

    static String generateDemoSpotifyUserId() {
        return "demo-" + UUID.randomUUID();
    }
}
