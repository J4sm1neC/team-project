package Development.Generators;

import UseCases.Core.MusicProfile;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class MusicProfileGeneratorTest {
    @Test
    public void generatedMusicFieldsComeFromResourcesAndTrackArtistStaysPaired() throws IOException {
        List<String> genres = readResource("music-genres.txt");
        List<String> artists = readResource("music-artists.txt");
        Map<String, String> trackArtists = new HashMap<>();
        for (String line : readResource("music-track-artists.txt")) {
            String[] parts = line.split("\\|", 2);
            trackArtists.put(parts[0], parts[1]);
        }

        MusicProfile profile = MusicProfileGenerator.generate("demo-test");

        assertEquals("demo-test", profile.getUserId());
        assertTrue(genres.contains(profile.getTopGenre()));
        assertTrue(artists.contains(profile.getTopArtist()));
        assertTrue(trackArtists.containsKey(profile.getTopTrack()));
        assertEquals(trackArtists.get(profile.getTopTrack()), profile.getTopTrackArtist());
    }

    private static List<String> readResource(String resourceName) throws IOException {
        InputStream resource = MusicProfileGeneratorTest.class.getResourceAsStream("/" + resourceName);
        if (resource == null) {
            throw new IllegalStateException("Missing test resource: " + resourceName);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            return Arrays.asList(reader.lines().toArray(String[]::new));
        }
    }
}
