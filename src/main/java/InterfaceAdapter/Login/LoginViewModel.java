package InterfaceAdapter.Login;

import InterfaceAdapter.State;
import InterfaceAdapter.ViewModel;
import InterfaceAdapter.ViewModelListener;

import java.util.ArrayList;
import java.util.List;

public class LoginViewModel implements ViewModel {
    public static final String VIEW_NAME = "log in";

    private final List<ViewModelListener> listeners = new ArrayList<>();
    private LoginState state = new LoginState();

    public LoginState getState() {
        return state;
    }

    @Override
    public void setState(State state) {
        if (!(state instanceof LoginState)) {
            throw new IllegalArgumentException("LoginViewModel requires LoginState.");
        }
        this.state = (LoginState) state;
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
