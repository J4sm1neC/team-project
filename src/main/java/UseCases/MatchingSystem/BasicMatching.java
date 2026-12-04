package UseCases.MatchingSystem;

import Entities.User;
import UseCases.Core.MatchedCandidate;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserContainer;
import java.util.*;

//client id: b35d82ba6c844a83b07b3cb18628601e
//client secret: c522446f32a64152bc0a053a034a2e65

//client id: b35d82ba6c844a83b07b3cb18628601e
//client secret: c522446f32a64152bc0a053a034a2e65

public class BasicMatching implements MatchingSystemInterface {
    @Override
    public MatchedCandidate[] suggest(UserContainer source, MatchingSystemConfig config) {
        HashSet<String> seen = source.getUserMatchingData().getSeenOthers();
        UserContainer[] result = new UserContainer[0];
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

    private Integer calcScore(UserContainer source, UserContainer other) {
        int matches = 0;
        HashMap<String, Object> sourceData = source.getUserQuestionnaireData().getData();
        HashMap<String, Object> otherData = other.getUserQuestionnaireData().getData();
        for (String key : sourceData.keySet()) {
            if (sourceData.get(key).equals(otherData.get(key))) {
                matches += 1;
            }
        }
        return matches;
    }

    private MatchedCandidate[] transformWinners(PriorityQueue<MatchedCandidate> winners) {
        MatchedCandidate[] winnersArray = winners.toArray(new MatchedCandidate[0]);
        Arrays.sort(winnersArray,
                Comparator.comparingInt(MatchedCandidate::getScore).reversed()
        );
        return winnersArray;
    }
}
