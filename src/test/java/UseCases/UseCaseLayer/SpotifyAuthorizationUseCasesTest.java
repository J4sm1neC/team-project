package UseCases.UseCaseLayer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import DataAccess.SpotifyAuthTokenDataAccessInterface;
import DataAccess.SpotifyDataAccessInterface;
import DataAccess.SpotifyMusicProfileDataAccessInterface;
import DataAccess.UserProfileDataAccessInterface;
import Entities.UserProfile;
import UseCases.Core.CachedMusicProfile;
import UseCases.Core.MusicProfile;
import UseCases.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthInputData;
import UseCases.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthInteractor;
import UseCases.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthOutputBoundary;
import UseCases.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthOutputData;
import UseCases.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthInputData;
import UseCases.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthInteractor;
import UseCases.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthOutputBoundary;
import UseCases.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthOutputData;
import UseCases.SpotifyAuthorization.SpotifyAuthTokens;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.Test;

public class SpotifyAuthorizationUseCasesTest {
    @Test
    public void initiatingAuthorizationBuildsAndPresentsUrlWithState() {
        FakeSpotifyGateway gateway = new FakeSpotifyGateway();
        InitiatePresenter presenter = new InitiatePresenter();

        new InitiateSpotifyAuthInteractor(gateway, presenter)
                .execute(new InitiateSpotifyAuthInputData("alice"));

        assertEquals("alice", gateway.authorizationUsername);
        assertNotNull(gateway.authorizationState);
        assertEquals("https://spotify.test/authorize?state=" + gateway.authorizationState,
                presenter.output.getAuthorizationUrl());
        assertEquals(gateway.authorizationState, presenter.output.getState());
    }

    @Test
    public void completingAuthorizationPersistsTokensAndMusicProfile() {
        FakeSpotifyGateway gateway = new FakeSpotifyGateway();
        FakeTokenDataAccess tokens = new FakeTokenDataAccess();
        FakeMusicProfileDataAccess musicProfiles = new FakeMusicProfileDataAccess();
        FakeUserProfileDataAccess userProfiles = new FakeUserProfileDataAccess();
        UserProfile profile = UserProfile.UserProfileFactory(
                "alice", "Alice", "Smith", 30, "Other", "Engineer", "", "", "", null);
        userProfiles.profiles.put("alice", profile);
        CompletePresenter presenter = new CompletePresenter();
        CompleteSpotifyAuthInteractor interactor =
                new CompleteSpotifyAuthInteractor(gateway, tokens, musicProfiles, userProfiles, presenter);

        interactor.execute(new CompleteSpotifyAuthInputData("authorization-code", "state-1", "state-1"));

        assertEquals("authorization-code", gateway.exchangedCode);
        assertEquals("state-1", gateway.exchangedState);
        assertEquals("access-token", gateway.fetchedAccessToken);
        assertEquals(1, tokens.saveCount);
        assertEquals("alice", tokens.savedTokens.getUsername());
        assertEquals(1, musicProfiles.saveCount);
        assertEquals("Track", musicProfiles.savedProfile.getTopTrack());
        assertNotNull(musicProfiles.fetchedAt);
        assertEquals("spotify-user-id", profile.getSpotifyUserId());
        assertEquals(1, userProfiles.updateCount);
        assertEquals("Track", presenter.output.getTopSongName());
        assertEquals("Artist", presenter.output.getTopArtistName());
        assertEquals("Genre", presenter.output.getTopArtistGenre());
    }

    @Test
    public void mismatchedAuthorizationStateIsRejectedBeforeTokenExchange() {
        FakeSpotifyGateway gateway = new FakeSpotifyGateway();
        CompleteSpotifyAuthInteractor interactor = new CompleteSpotifyAuthInteractor(
                gateway,
                new FakeTokenDataAccess(),
                new FakeMusicProfileDataAccess(),
                new FakeUserProfileDataAccess(),
                new CompletePresenter());

        try {
            interactor.execute(new CompleteSpotifyAuthInputData("code", "returned", "expected"));
            fail("Expected the mismatched state to be rejected.");
        } catch (IllegalArgumentException expected) {
            assertEquals("Spotify authorization state did not match.", expected.getMessage());
        }

        assertNull(gateway.exchangedCode);
    }

    @Test
    public void missingOrEmptyReturnedStateIsRejectedBeforeTokenExchange() {
        for (String returnedState : new String[] {null, ""}) {
            FakeSpotifyGateway gateway = new FakeSpotifyGateway();
            CompleteSpotifyAuthInteractor interactor = new CompleteSpotifyAuthInteractor(
                    gateway,
                    new FakeTokenDataAccess(),
                    new FakeMusicProfileDataAccess(),
                    new FakeUserProfileDataAccess(),
                    new CompletePresenter());

            try {
                interactor.execute(new CompleteSpotifyAuthInputData("code", returnedState, "expected"));
                fail("Expected a missing returned state to be rejected.");
            } catch (IllegalArgumentException expected) {
                assertEquals("Spotify authorization state did not match.", expected.getMessage());
            }

            assertNull(gateway.exchangedCode);
        }
    }

    @Test
    public void completingAuthorizationFailsWhenUserProfileIsMissing() {
        FakeTokenDataAccess tokens = new FakeTokenDataAccess();
        FakeMusicProfileDataAccess musicProfiles = new FakeMusicProfileDataAccess();
        CompleteSpotifyAuthInteractor interactor = new CompleteSpotifyAuthInteractor(
                new FakeSpotifyGateway(),
                tokens,
                musicProfiles,
                new FakeUserProfileDataAccess(),
                new CompletePresenter());

        try {
            interactor.execute(new CompleteSpotifyAuthInputData("code", "state", "state"));
            fail("Expected missing user profile to prevent Spotify data persistence.");
        } catch (RuntimeException expected) {
            assertEquals("Could not save Spotify authorization data.", expected.getMessage());
            assertEquals("No profile exists for the Spotify authorization user.",
                    expected.getCause().getMessage());
        }

        assertEquals(0, tokens.saveCount);
        assertEquals(0, musicProfiles.saveCount);
    }

    private static final class FakeSpotifyGateway implements SpotifyDataAccessInterface {
        private String authorizationUsername;
        private String authorizationState;
        private String exchangedCode;
        private String exchangedState;
        private String fetchedAccessToken;
        private final SpotifyAuthTokens tokens = new SpotifyAuthTokens(
                "alice", "access-token", "refresh-token", "user-top-read", Instant.EPOCH, 3600L);
        private final MusicProfile profile =
                new MusicProfile("spotify-user-id", "Track", "Artist", "Track Artist", "Genre");

        @Override
        public String buildAuthorizationUrl(String username, String state) {
            authorizationUsername = username;
            authorizationState = state;
            return "https://spotify.test/authorize?state=" + state;
        }

        @Override
        public SpotifyAuthTokens exchangeCodeForAccessTokens(String code, String state) {
            exchangedCode = code;
            exchangedState = state;
            return tokens;
        }

        @Override
        public SpotifyAuthTokens refreshAccessToken(SpotifyAuthTokens storedTokens) {
            return storedTokens;
        }

        @Override
        public MusicProfile fetchUserMusicProfile(String accessToken) {
            fetchedAccessToken = accessToken;
            return profile;
        }
    }

    private static final class FakeTokenDataAccess implements SpotifyAuthTokenDataAccessInterface {
        private SpotifyAuthTokens savedTokens;
        private int saveCount;

        @Override
        public Optional<SpotifyAuthTokens> findByUsername(String username) {
            return Optional.empty();
        }

        @Override
        public void save(SpotifyAuthTokens tokens) {
            savedTokens = tokens;
            saveCount++;
        }

        @Override
        public void deleteByUsername(String username) {
        }
    }

    private static final class FakeMusicProfileDataAccess implements SpotifyMusicProfileDataAccessInterface {
        private MusicProfile savedProfile;
        private Instant fetchedAt;
        private int saveCount;

        @Override
        public Optional<CachedMusicProfile> findByUsername(String username) {
            return Optional.empty();
        }

        @Override
        public void save(String username, MusicProfile profile, Instant fetchedAt) {
            this.savedProfile = profile;
            this.fetchedAt = fetchedAt;
            saveCount++;
        }
    }

    private static final class FakeUserProfileDataAccess implements UserProfileDataAccessInterface {
        private final Map<String, UserProfile> profiles = new HashMap<>();
        private int updateCount;

        @Override
        public void create(String username, UserProfile profile) {
            profiles.put(username, profile);
        }

        @Override
        public void update(String username, UserProfile profile) {
            profiles.put(username, profile);
            updateCount++;
        }

        @Override
        public Optional<UserProfile> findByUsername(String username) {
            return Optional.ofNullable(profiles.get(username));
        }

        @Override
        public boolean deleteByUsername(String username) {
            return profiles.remove(username) != null;
        }
    }

    private static final class InitiatePresenter implements InitiateSpotifyAuthOutputBoundary {
        private InitiateSpotifyAuthOutputData output;

        @Override
        public void prepareSuccessView(InitiateSpotifyAuthOutputData outputData) {
            output = outputData;
        }
    }

    private static final class CompletePresenter implements CompleteSpotifyAuthOutputBoundary {
        private CompleteSpotifyAuthOutputData output;

        @Override
        public void prepareSuccessView(CompleteSpotifyAuthOutputData outputData) {
            output = outputData;
        }
    }
}
