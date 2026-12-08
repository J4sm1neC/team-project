package View.MainPage;

import InterfaceAdapter.Homepage.HomepageController;
import InterfaceAdapter.Homepage.HomepageState;
import InterfaceAdapter.Homepage.HomepageViewModel;
import InterfaceAdapter.Logout.LogoutController;
import InterfaceAdapter.UserData.UserDataController;
import InterfaceAdapter.UserData.UserDataState;
import InterfaceAdapter.UserData.UserDataViewModel;
import InterfaceAdapter.ViewManagerModel;
import InterfaceAdapter.ViewManagerModelListener;
import InterfaceAdapter.ViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class MainPage extends JPanel implements ViewModelListener, ViewManagerModelListener {
    private static final String HOME_PAGE = "home";
    private static final String USER_DATA_PAGE = "user_data";

    private final HomepageController homepageController;
    private final HomepageViewModel homepageViewModel;
    private final UserDataController userDataController;
    private final UserDataViewModel userDataViewModel;
    private final LogoutController logoutController;
    private final ViewManagerModel viewManagerModel;
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final JPanel homePage = new JPanel(new BorderLayout());
    private final JPanel userDataContent = new JPanel(new GridBagLayout());

    public MainPage(
            HomepageController homepageController,
            HomepageViewModel homepageViewModel,
            UserDataController userDataController,
            UserDataViewModel userDataViewModel,
            LogoutController logoutController,
            ViewManagerModel viewManagerModel) {
        this.homepageController = homepageController;
        this.homepageViewModel = homepageViewModel;
        this.userDataController = userDataController;
        this.userDataViewModel = userDataViewModel;
        this.logoutController = logoutController;
        this.viewManagerModel = viewManagerModel;

        pages.add(homePage, HOME_PAGE);
        pages.add(createUserDataPage(), USER_DATA_PAGE);
        setLayout(new BorderLayout());
        add(pages, BorderLayout.CENTER);

        homepageViewModel.addListener(this);
        userDataViewModel.addListener(this);
        viewManagerModel.addListener(this);
        refreshHomepage();
        refreshUserData();
    }

    @Override
    public void stateChanged() {
        SwingUtilities.invokeLater(() -> {
            refreshHomepage();
            refreshUserData();
        });
    }

    @Override
    public void viewChanged() {
        SwingUtilities.invokeLater(() -> {
            String viewName = viewManagerModel.getCurrentViewName();
            if (HomepageViewModel.VIEW_NAME.equals(viewName)) {
                pageLayout.show(pages, HOME_PAGE);
                homepageController.execute();
            } else if (UserDataViewModel.VIEW_NAME.equals(viewName)) {
                pageLayout.show(pages, USER_DATA_PAGE);
            }
        });
    }

    private void refreshHomepage() {
        HomepageState state = homepageViewModel.getState();
        homePage.removeAll();
        homePage.add(createHeader(state), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Suggested Matches", createMatchList(state.getSuggestedMatches(), true));
        tabs.addTab("Matches", createMatchList(state.getMatches(), false));
        homePage.add(tabs, BorderLayout.CENTER);
        homePage.revalidate();
        homePage.repaint();
    }

    private JPanel createHeader(HomepageState state) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        JButton profilePicture = createAvatarButton(
                state.getProfilePictureUrl(),
                state.getUsername(),
                56,
                () -> homepageController.viewUserData(state.getUsername()));
        profilePicture.setToolTipText("View your profile");
        header.add(profilePicture);

        JButton username = new JButton(state.getUsername());
        username.setBorderPainted(false);
        username.setContentAreaFilled(false);
        username.setFont(username.getFont().deriveFont(Font.BOLD, 16f));
        username.addActionListener(event -> homepageController.viewUserData(state.getUsername()));
        header.add(username);

        JButton logout = new JButton("Log Out");
        logout.addActionListener(event -> logoutController.execute());
        header.add(logout);
        return header;
    }

    private JScrollPane createMatchList(Set<HomepageState.MatchCard> users, boolean suggested) {
        JPanel cards = new JPanel();
        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));
        if (users.isEmpty()) {
            cards.add(new JLabel(suggested ? "No suggested matches yet." : "No matches yet."));
        } else {
            List<HomepageState.MatchCard> orderedUsers = new ArrayList<>(users);
            orderedUsers.sort(Comparator.comparing(HomepageState.MatchCard::getUsername));
            for (HomepageState.MatchCard user : orderedUsers) {
                cards.add(createUserCard(user, suggested));
                cards.add(Box.createVerticalStrut(8));
            }
        }

        cards.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return new JScrollPane(cards);
    }

    private JPanel createUserCard(HomepageState.MatchCard user, boolean suggested) {
        JPanel card = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                homepageController.viewUserData(user.getUsername());
            }
        });

        JButton avatar = createAvatarButton(
                user.getProfilePictureUrl(),
                user.getUsername(),
                52,
                () -> homepageController.viewUserData(user.getUsername()));
        card.add(avatar);

        JButton username = new JButton(user.getUsername());
        username.setBorderPainted(false);
        username.setContentAreaFilled(false);
        username.addActionListener(event -> homepageController.viewUserData(user.getUsername()));
        card.add(username);

        String topSong = user.getSpotifyTopSong();
        if (topSong != null && !topSong.trim().isEmpty()) {
            card.add(new JLabel("Top song: " + topSong));
        }

        if (suggested) {
            JButton yes = new JButton("Yes");
            yes.addActionListener(event -> homepageController.yes(user.getUsername()));
            JButton no = new JButton("No");
            no.addActionListener(event -> homepageController.no(user.getUsername()));
            card.add(yes);
            card.add(no);
        }
        return card;
    }

    private JButton createAvatarButton(String imageLocation, String label, int size, Runnable onClick) {
        ImageIcon icon = loadAvatar(imageLocation, size);
        JButton button = icon == null
                ? new JButton(label == null || label.isEmpty() ? "Profile" : label.substring(0, 1).toUpperCase())
                : new JButton(icon);
        button.setPreferredSize(new Dimension(size, size));
        button.setToolTipText(label);
        button.addActionListener(event -> onClick.run());
        return button;
    }

    private ImageIcon loadAvatar(String imageLocation, int size) {
        URL imageUrl = resolveImageUrl(imageLocation);
        if (imageUrl == null) {
            return null;
        }
        ImageIcon icon = new ImageIcon(imageUrl);
        if (icon.getIconWidth() <= 0 || icon.getIconHeight() <= 0) {
            return null;
        }
        Image scaledImage = icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }

    static URL resolveImageUrl(String imageLocation) {
        if (imageLocation == null || imageLocation.trim().isEmpty()) {
            return null;
        }

        String location = imageLocation.trim();
        try {
            return new URL(location);
        } catch (MalformedURLException ignored) {
            location = location.replace('\\', '/');
        }

        while (location.startsWith("./")) {
            location = location.substring(2);
        }
        while (location.startsWith("/")) {
            location = location.substring(1);
        }
        location = stripPrefix(location, "src/main/resources/");
        location = stripPrefix(location, "resources/");

        URL resource = MainPage.class.getClassLoader().getResource(location);
        if (resource == null && !location.contains("/")) {
            resource = MainPage.class.getClassLoader().getResource("pfp/" + location);
        }
        if (resource != null) {
            return resource;
        }

        File file = new File(imageLocation);
        if (file.isFile()) {
            try {
                return file.toURI().toURL();
            } catch (MalformedURLException ignored) {
                return null;
            }
        }
        return null;
    }

    private static String stripPrefix(String path, String prefix) {
        return path.regionMatches(true, 0, prefix, 0, prefix.length())
                ? path.substring(prefix.length())
                : path;
    }

    private JPanel createUserDataPage() {
        JPanel page = new JPanel(new BorderLayout(8, 8));
        JButton back = new JButton("Back to homepage");
        back.addActionListener(event -> {
            viewManagerModel.setState(HomepageViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });
        page.add(back, BorderLayout.NORTH);
        userDataContent.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        page.add(new JScrollPane(userDataContent), BorderLayout.CENTER);
        return page;
    }

    private void refreshUserData() {
        UserDataState state = userDataViewModel.getState();
        userDataContent.removeAll();
        int row = 0;

        if (state.getProfilePictureUrl() != null) {
            addFullRow(new JLabel(loadAvatar(state.getProfilePictureUrl(), 96)), row++);
        }
        if (state.getErrorMessage() != null) {
            JLabel error = new JLabel(state.getErrorMessage());
            error.setForeground(Color.RED);
            addFullRow(error, row++);
        } else if (state.isSaveSuccessful()) {
            addFullRow(new JLabel("Profile saved."), row++);
        }

        JTextField firstName = addProfileField("First name", state.getFirstName(), state.isEditable(), row++);
        JTextField lastName = addProfileField("Last name", state.getLastName(), state.isEditable(), row++);
        JTextField age = addProfileField(
                "Age",
                state.getAge() == null ? "" : state.getAge().toString(),
                state.isEditable(),
                row++);
        JTextField gender = addProfileField("Gender", state.getGender(), state.isEditable(), row++);
        JTextField occupation = addProfileField("Occupation", state.getOccupation(), state.isEditable(), row++);
        JTextField biography = addProfileField("Biography", state.getBiography(), state.isEditable(), row++);
        JTextField contact = addProfileField("Contact", state.getContactUrl(), state.isEditable(), row++);
        JTextField profilePictureUrl = addProfileField(
                "Profile picture URL", state.getProfilePictureUrl(), state.isEditable(), row++);
        addDisplayField("Organization", state.getOrganizationName(), row++);
        addDisplayField("Departments", String.join(", ", state.getDepartmentNames()), row++);
        addDisplayField("Work habits", state.getWorkHabit(), row++);
        addDisplayField("Favourite beverage", state.getFavDrink(), row++);
        addDisplayField("Evening habits", state.getEveningHabit(), row++);
        addDisplayField("Conversation topic", state.getFavConvo(), row++);
        addDisplayField("Travel destination", state.getFavDestination(), row++);
        addDisplayField("Sleep habits", state.getSleepHabit(), row++);
        addDisplayField("Milk or cereal first", state.getMilkCereal(), row++);

        if (state.isEditable()) {
            JButton save = new JButton("Save");
            save.addActionListener(event -> saveProfile(
                    firstName, lastName, age, gender, occupation, biography, contact, profilePictureUrl));
            addFullRow(save, row);
        }

        userDataContent.revalidate();
        userDataContent.repaint();
    }

    private JTextField addProfileField(String label, String value, boolean editable, int row) {
        GridBagConstraints constraints = createFieldConstraints(0, row);
        userDataContent.add(new JLabel(label + ":"), constraints);
        constraints = createFieldConstraints(1, row);
        if (editable) {
            JTextField field = new JTextField(displayValue(value), 24);
            userDataContent.add(field, constraints);
            return field;
        }
        userDataContent.add(new JLabel(displayValue(value)), constraints);
        return null;
    }

    private void addDisplayField(String label, Object value, int row) {
        userDataContent.add(new JLabel(label + ":"), createFieldConstraints(0, row));
        userDataContent.add(new JLabel(displayValue(value)), createFieldConstraints(1, row));
    }

    private void addFullRow(Component component, int row) {
        GridBagConstraints constraints = createFieldConstraints(0, row);
        constraints.gridwidth = 2;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        userDataContent.add(component, constraints);
    }

    private GridBagConstraints createFieldConstraints(int column, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(4, 4, 4, 8);
        if (column == 1) {
            constraints.weightx = 1;
            constraints.fill = GridBagConstraints.HORIZONTAL;
        }
        return constraints;
    }

    private void saveProfile(
            JTextField firstName,
            JTextField lastName,
            JTextField age,
            JTextField gender,
            JTextField occupation,
            JTextField biography,
            JTextField contact,
            JTextField profilePictureUrl) {
        Integer parsedAge;
        try {
            parsedAge = age.getText().trim().isEmpty() ? null : Integer.valueOf(age.getText().trim());
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Enter a valid age.", "Invalid age", JOptionPane.ERROR_MESSAGE);
            return;
        }
        userDataController.saveProfile(
                firstName.getText(),
                lastName.getText(),
                parsedAge,
                gender.getText(),
                occupation.getText(),
                biography.getText(),
                contact.getText(),
                profilePictureUrl.getText());
    }

    private static String displayValue(Object value) {
        return value == null ? "" : value.toString();
    }
}
