package UseCases.MatchingSystem;

import Entities.Organization;
import Entities.User;
import UseCases.Core.MatchedCandidate;
import UseCases.Core.MusicProfile;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserContainer;
import UseCases.Core.UserMatchingData;
import UseCases.Core.UserQuestionnaireData;
import java.util.HashMap;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class BasicMatchingTest {
    private final UseCaseManager manager = UseCaseManager.getInstance();

    @After
    public void clearManager() {
        manager.setUserContainers(null);
    }

    @Test
    public void matchingSpotifyTasteAddsPointsAndRanksAboveQuestionnaireOnlyMatch() {
        UserContainer source = container(
                "source",
                answers("drink", "tea", "habit", "early"),
                new MusicProfile("source-spotify-id", "Song", "Artist", "Track Artist", "Indie"));
        UserContainer spotifyMatch = container(
                "spotify-match",
                answers("drink", "water"),
                new MusicProfile("different-spotify-id", " song ", "artist", "TRACK ARTIST", "indie"));
        UserContainer questionnaireMatch = container(
                "questionnaire-match",
                answers("drink", "tea", "habit", "early"),
                null);
        prepareCoworkers(source, spotifyMatch, questionnaireMatch);

        MatchedCandidate[] candidates = new BasicMatching().suggest(source, new MatchingSystemConfig(10, false));

        assertEquals(2, candidates.length);
        assertSame(spotifyMatch, candidates[0].getCandidate());
        assertEquals(Integer.valueOf(4), candidates[0].getScore());
        assertSame(questionnaireMatch, candidates[1].getCandidate());
        assertEquals(Integer.valueOf(2), candidates[1].getScore());
    }

    @Test
    public void spotifyScoresIgnoreUserIdsAndEmptyValuesButNormalizeText() {
        UserContainer source = container(
                "source",
                answers(),
                new MusicProfile("same-id", "  Song  ", " ", null, null));
        UserContainer trackMatch = container(
                "track-match",
                answers(),
                new MusicProfile("other-id", "song", null, "", null));
        UserContainer idOnlyMatch = container(
                "id-only-match",
                answers(),
                new MusicProfile("same-id", null, null, null, null));
        prepareCoworkers(source, trackMatch, idOnlyMatch);

        MatchedCandidate[] candidates = new BasicMatching().suggest(source, new MatchingSystemConfig(10, false));

        assertEquals(2, candidates.length);
        assertSame(trackMatch, candidates[0].getCandidate());
        assertEquals(Integer.valueOf(1), candidates[0].getScore());
        assertEquals(Integer.valueOf(0), candidates[1].getScore());
    }

    private static void prepareCoworkers(UserContainer source, UserContainer... coworkers) {
        Organization organization = Organization.OrganizationFactory("Test organization", null);
        HashMap<String, UserContainer> containers = new HashMap<>();
        organization.addMember(source.getUser());
        source.getUser().setOrganization(organization);
        containers.put(source.getUsername(), source);
        for (UserContainer coworker : coworkers) {
            organization.addMember(coworker.getUser());
            coworker.getUser().setOrganization(organization);
            containers.put(coworker.getUsername(), coworker);
        }
        UseCaseManager.getInstance().setUserContainers(containers);
    }

    private static UserContainer container(
            String username, HashMap<String, Object> answers, MusicProfile musicProfile) {
        User user = User.UserFactory(username, "password", null);
        return new UserContainer(user, new UserQuestionnaireData(username, answers),
                new UserMatchingData(username), musicProfile);
    }

    private static HashMap<String, Object> answers(String... keyValues) {
        HashMap<String, Object> data = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            data.put(keyValues[i], keyValues[i + 1]);
        }
        return data;
    }
}
