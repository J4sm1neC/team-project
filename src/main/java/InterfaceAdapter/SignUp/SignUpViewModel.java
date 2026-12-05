package InterfaceAdapter.SignUp;

import InterfaceAdapter.State;
import InterfaceAdapter.ViewModel;
import InterfaceAdapter.ViewModelListener;

import java.util.ArrayList;
import java.util.List;

public class SignUpViewModel implements ViewModel {
    public static final String VIEW_NAME = "sign up";
    public static final String JOIN_ORGANIZATION_VIEW_NAME = "join organization";

    private final List<ViewModelListener> listeners = new ArrayList<>();
    private SignUpState state = new SignUpState();

    public SignUpState getState() {
        return state;
    }

    @Override
    public void setState(State state) {
        if (!(state instanceof SignUpState)) {
            throw new IllegalArgumentException("SignUpViewModel requires SignUpState.");
        }
        this.state = (SignUpState) state;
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
