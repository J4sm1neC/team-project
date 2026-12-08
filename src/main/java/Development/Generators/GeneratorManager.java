package Development.Generators;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public class GeneratorManager {
    private static GeneratorManager instance;
    private String[] nounsBank;
    private String[] adjectivesBank;
    private String[] musicGenresBank;
    private String[] musicArtistsBank;
    private String[] musicTrackArtistsBank;

    private GeneratorManager() {
        populateNounsBank();
        populateAdjectivesBank();
        musicGenresBank = readBank("music-genres.txt");
        musicArtistsBank = readBank("music-artists.txt");
        musicTrackArtistsBank = readBank("music-track-artists.txt");
    }

    private void populateNounsBank() {
        nounsBank = readBank("english-nouns-capitalized.txt");
    }

    private void populateAdjectivesBank() {
        adjectivesBank = readBank("english-adjectives-capitalized.txt");
    }

    private String[] readBank(String resourceName) {
        InputStream resource = GeneratorManager.class.getResourceAsStream("/" + resourceName);
        if (resource == null) {
            throw new IllegalStateException("Missing resource: " + resourceName);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            return reader.lines()
                    .filter(value -> !value.isEmpty())
                    .toArray(String[]::new);
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to read " + resourceName, exception);
        }
    }

    public static GeneratorManager getInstance() {
        if (instance == null) {
            instance = new GeneratorManager();
        }
        return instance;
    }

    public String[] getNounsBank() {
        return nounsBank;
    }

    public String generateRandomNoun() {
        if (nounsBank.length == 0) {
            return ""; // Return empty string if the nouns bank is empty
        }
        int randomIndex = (int) (Math.random() * nounsBank.length);
        return nounsBank[randomIndex];
    }

    public String generateRandomNoun(int count, String delimiter) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < count; i++) {
            result.append(generateRandomNoun()).append(delimiter);
        }
        return result.toString().trim();
    }

    public String generateRandomNoun(int count) {
        return generateRandomNoun(count, "");
    }

    public String generateRandomAdjective() {
        if (adjectivesBank.length == 0) {
            return ""; // Return empty string if the nouns bank is empty
        }
        int randomIndex = (int) (Math.random() * adjectivesBank.length);
        return adjectivesBank[randomIndex];
    }

    public String generateRandomAdjective(int count, String delimiter) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < count; i++) {
            result.append(generateRandomAdjective()).append(delimiter);
        }
        return result.toString().trim();
    }

    public String generateRandomAdjective(int count) {
        return generateRandomAdjective(count, "");
    }

    public String generateRandomName() {
        return generateRandomAdjective() + generateRandomNoun();
    }

    public String generateRandomMusicGenre() {
        return randomMusicValue(musicGenresBank, "music-genres.txt");
    }

    public String generateRandomMusicArtist() {
        return randomMusicValue(musicArtistsBank, "music-artists.txt");
    }

    public String[] generateRandomMusicTrackAndArtist() {
        String[] trackAndArtist = randomMusicValue(musicTrackArtistsBank, "music-track-artists.txt")
                .split("\\|", 2);
        if (trackAndArtist.length != 2 || trackAndArtist[0].isEmpty() || trackAndArtist[1].isEmpty()) {
            throw new IllegalStateException("Music track entries must use the format track|artist.");
        }
        return trackAndArtist;
    }

    private static String randomMusicValue(String[] bank, String resourceName) {
        if (bank.length == 0) {
            throw new IllegalStateException("Resource is empty: " + resourceName);
        }
        return bank[(int) (Math.random() * bank.length)];
    }
}
