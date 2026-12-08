package UseCases.MatchingSystem;

import Entities.User;
import UseCases.Core.MatchedCandidate;
import UseCases.Core.MusicProfile;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserContainer;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.PriorityQueue;

public class BasicMatching implements MatchingSystemInterface {
    @Override
    public MatchedCandidate[] suggest(UserContainer source, MatchingSystemConfig config) {
        if (source.getUser().getOrganization() == null) {
            return new MatchedCandidate[0];
        }
        HashSet<String> seen = source.getUserMatchingData().getSeenOthers();
        PriorityQueue<MatchedCandidate> winners = new PriorityQueue<>(
                Comparator.comparingInt(MatchedCandidate::getScore)
        );
        HashMap<String, User> coworkers = source.getUser()
                .getCoworkers(config.isEnforceSameDepartment());

        int limit = config.getLimit();
        for (User coworker : coworkers.values()) {
            String coworkerUsername = coworker.getUsername();
            if (seen.contains(coworkerUsername)) {
                continue;
            }
            UserContainer coworkerContainer = UseCaseManager.getInstance().getUserContainer(coworkerUsername);
            int score = calcScore(source, coworkerContainer);
            if (winners.size() < limit) {
                winners.add(new MatchedCandidate(coworkerContainer, score));
                continue;
            }
            if (winners.peek().getScore() < score) {
                winners.poll();
                winners.add(new MatchedCandidate(coworkerContainer, score));
            }
        }
        return transformWinners(winners);
    }

    private int calcScore(UserContainer source, UserContainer other) {
        int matches = 0;
        HashMap<String, Object> sourceData = source.getUserQuestionnaireData().getData();
        HashMap<String, Object> otherData = other.getUserQuestionnaireData().getData();
        for (String key : sourceData.keySet()) {
            Object sourceAnswer = sourceData.get(key);
            if (sourceAnswer != null && Objects.equals(sourceAnswer, otherData.get(key))) {
                matches += 1;
            }
        }

        MusicProfile sourceMusic = source.getMusicProfile();
        MusicProfile otherMusic = other.getMusicProfile();
        if (sourceMusic != null && otherMusic != null) {
            matches += matchingValue(sourceMusic.getTopTrack(), otherMusic.getTopTrack());
            matches += matchingValue(sourceMusic.getTopArtist(), otherMusic.getTopArtist());
            matches += matchingValue(sourceMusic.getTopTrackArtist(), otherMusic.getTopTrackArtist());
            matches += matchingValue(sourceMusic.getTopGenre(), otherMusic.getTopGenre());
        }
        return matches;
    }

    private static int matchingValue(String sourceValue, String otherValue) {
        if (sourceValue == null || otherValue == null
                || sourceValue.trim().isEmpty() || otherValue.trim().isEmpty()) {
            return 0;
        }
        return sourceValue.trim().equalsIgnoreCase(otherValue.trim()) ? 1 : 0;
    }

    private MatchedCandidate[] transformWinners(PriorityQueue<MatchedCandidate> winners) {
        MatchedCandidate[] winnersArray = winners.toArray(new MatchedCandidate[0]);
        Arrays.sort(winnersArray,
                Comparator.comparingInt(MatchedCandidate::getScore).reversed()
        );
        return winnersArray;
    }
}
