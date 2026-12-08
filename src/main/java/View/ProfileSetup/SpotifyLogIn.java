package View.ProfileSetup;

import InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthController;
import InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthState;
import InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthViewModel;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.util.function.Supplier;

public class SpotifyLogIn extends JPanel {
    private final Supplier<String> userIdSupplier;
    private final InitiateSpotifyAuthController controller;
    private final InitiateSpotifyAuthViewModel viewModel;
    private final JLabel statusLabel = new JLabel("Connect your Spotify account to continue.");
    private String openedAuthorizationUrl;

    public SpotifyLogIn(Supplier<String> userIdSupplier,
                        InitiateSpotifyAuthController controller,
                        InitiateSpotifyAuthViewModel viewModel) {
        this.userIdSupplier = userIdSupplier;
        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Connect to Spotify", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JButton spotifyLogIn = new JButton("Log In with Spotify");
        spotifyLogIn.addActionListener(event -> startSpotifyLogin(spotifyLogIn));

        JPanel center = new JPanel(new GridLayout(0, 1, 8, 8));
        center.add(title);
        center.add(statusLabel);
        center.add(spotifyLogIn);

        add(center, BorderLayout.CENTER);

        viewModel.addListener(() -> SwingUtilities.invokeLater(this::handleStateChanged));
    }

    private void startSpotifyLogin(JButton button) {
        String userId = userIdSupplier.get();
        if (userId == null || userId.trim().isEmpty()) {
            statusLabel.setText("Unable to start Spotify login: user is not identified.");
            return;
        }
        button.setEnabled(false);
        statusLabel.setText("Preparing Spotify login...");
        openedAuthorizationUrl = null;
        try {
            controller.execute(userId);
        } catch (RuntimeException exception) {
            button.setEnabled(true);
            statusLabel.setText("Could not start Spotify login: " + exception.getMessage());
        }
    }

    private void handleStateChanged() {
        InitiateSpotifyAuthState state = viewModel.getState();
        String authorizationUrl = state.getAuthorizationUrl();
        if (authorizationUrl == null || authorizationUrl.equals(openedAuthorizationUrl)) {
            return;
        }

        try {
            URI uri = URI.create(authorizationUrl);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
                throw new IllegalArgumentException("Invalid Spotify authorization URL.");
            }
            if (!Desktop.isDesktopSupported()
                    || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                throw new IllegalStateException("Opening a browser is not supported on this device.");
            }

            Desktop.getDesktop().browse(uri);
            openedAuthorizationUrl = authorizationUrl;
            statusLabel.setText("Spotify login opened in your browser.");
        } catch (Exception exception) {
            statusLabel.setText("Could not open Spotify login: " + exception.getMessage());
        } finally {
            setLoginButtonEnabled(true);
        }
    }

    private void setLoginButtonEnabled(boolean enabled) {
        for (Component component : getComponents()) {
            setLoginButtonEnabled(component, enabled);
        }
    }

    private void setLoginButtonEnabled(Component component, boolean enabled) {
        if (component instanceof JButton) {
            component.setEnabled(enabled);
        } else if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                setLoginButtonEnabled(child, enabled);
            }
        }
    }

    public void showInFrame() {
        JFrame frame = new JFrame("Spotify Login");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(this);
        frame.setSize(420, 220);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

}
