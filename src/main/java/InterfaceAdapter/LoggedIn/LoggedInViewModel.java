package InterfaceAdapter.LoggedIn;

import InterfaceAdapter.State;
import InterfaceAdapter.ViewModel;
import InterfaceAdapter.ViewModelListener;

import java.util.ArrayList;
import java.util.List;

public class LoggedInViewModel implements ViewModel {
    public static final String VIEW_NAME = "logged in";

    private final List<ViewModelListener> listeners = new ArrayList<>();
    private LoggedInState state = new LoggedInState();

    public LoggedInState getState() {
        return state;
    }

    @Override
    public void setState(State state) {
        if (!(state instanceof LoggedInState)) {
            throw new IllegalArgumentException("LoggedInViewModel requires LoggedInState.");
        }
        this.state = (LoggedInState) state;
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
