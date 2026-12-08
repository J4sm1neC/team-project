package InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth;

import InterfaceAdapter.State;
import InterfaceAdapter.ViewModel;
import InterfaceAdapter.ViewModelListener;

import java.util.ArrayList;
import java.util.List;

public class InitiateSpotifyAuthViewModel implements ViewModel {
    public static final String VIEW_NAME = "spotify login";

    private final List<ViewModelListener> listeners = new ArrayList<>();
    private InitiateSpotifyAuthState state = new InitiateSpotifyAuthState();

    public InitiateSpotifyAuthState getState() {
        return state;
    }

    @Override
    public void setState(State state) {
        if (!(state instanceof InitiateSpotifyAuthState)) {
            throw new IllegalArgumentException(
                    "InitiateSpotifyAuthViewModel requires InitiateSpotifyAuthState.");
        }
        this.state = (InitiateSpotifyAuthState) state;
    }

    @Override
    public void addListener(ViewModelListener listener) {
        listeners.add(listener);
    }

    @Override
    public void notifyStateChanged() {
        for (ViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
