package InterfaceAdapter.LoggedIn;

import InterfaceAdapter.State;

public class LoggedInState implements State {
    private String username = "";

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
