import Database.DepartmentDataAccessObject;
import Database.OrganizationDataAccessObject;
import Database.UserDataAccessObject;
import Database.UserInfoDataAccessObject;
import Database.UserMatchingDataAccessObject;
import Database.UserProfileDataAccessObject;
import Database.SpotifyMusicProfileDataAccessObject;
import Database.SpotifyAuthTokenDataAccessObject;
import InterfaceAdapter.FillQuestionnaire.FillQuestionnaireController;
import InterfaceAdapter.FillQuestionnaire.FillQuestionnairePresenter;
import InterfaceAdapter.FillQuestionnaire.FillQuestionnaireViewModel;
import InterfaceAdapter.Homepage.HomepageController;
import InterfaceAdapter.Homepage.HomepagePresenter;
import InterfaceAdapter.Homepage.HomepageViewModel;
import InterfaceAdapter.JoinOrganization.JoinOrganizationController;
import InterfaceAdapter.JoinOrganization.JoinOrganizationPresenter;
import InterfaceAdapter.JoinOrganization.JoinOrganizationViewModel;
import InterfaceAdapter.LoggedIn.LoggedInViewModel;
import InterfaceAdapter.Login.LoginController;
import InterfaceAdapter.Login.LoginPresenter;
import InterfaceAdapter.Login.LoginState;
import InterfaceAdapter.Login.LoginViewModel;
import InterfaceAdapter.Logout.LogoutController;
import InterfaceAdapter.Logout.LogoutPresenter;
import InterfaceAdapter.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthController;
import InterfaceAdapter.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthPresenter;
import InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthController;
import InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthPresenter;
import InterfaceAdapter.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthViewModel;
import InterfaceAdapter.SignUp.SignUpController;
import InterfaceAdapter.SignUp.SignUpPresenter;
import InterfaceAdapter.SignUp.SignUpViewModel;
import InterfaceAdapter.UserData.UserDataController;
import InterfaceAdapter.UserData.UserDataPresenter;
import InterfaceAdapter.UserData.UserDataViewModel;
import InterfaceAdapter.ViewManagerModel;
import InterfaceAdapter.ViewManagerModelListener;
import InterfaceAdapter.ViewModelListener;
import UseCases.Core.MatchingManager;
import UseCases.InitializeDomain.InitializeDomainInteractor;
import UseCases.EditUserProfile.EditUserProfileInputBoundary;
import UseCases.EditUserProfile.EditUserProfileInteractor;
import UseCases.FillQuestionnaire.FillQuestionnaireInputBoundary;
import UseCases.FillQuestionnaire.FillQuestionnaireInteractor;
import UseCases.JoinOrganization.JoinOrganizationInputBoundary;
import UseCases.JoinOrganization.JoinOrganizationInteractor;
import UseCases.Login.LoginInputBoundary;
import UseCases.Login.LoginInteractor;
import UseCases.Logout.LogoutInputBoundary;
import UseCases.Logout.LogoutInteractor;
import UseCases.MatchingSystem.BasicMatching;
import UseCases.SignUp.SignUpInputBoundary;
import UseCases.SignUp.SignUpInteractor;
import UseCases.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthInputBoundary;
import UseCases.SpotifyAuthorization.CompleteSpotifyAuth.CompleteSpotifyAuthInteractor;
import UseCases.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthInputBoundary;
import UseCases.SpotifyAuthorization.InitiateSpotifyAuth.InitiateSpotifyAuthInteractor;
import UseCases.UpdateMatchData.MatchDataInputBoundary;
import UseCases.UpdateMatchData.MatchDataInteractor;
import UseCases.ViewHomepage.ViewHomepageInputBoundary;
import UseCases.ViewHomepage.ViewHomepageInteractor;
import UseCases.ViewUserData.ViewUserDataInputBoundary;
import UseCases.ViewUserData.ViewUserDataInteractor;
import UseCases.Core.UseCaseManager;
import DataAccess.SpotifyDataAccessInterface;
import SpotifyApi.SpotifyAuthorizationCallbackServer;
import SpotifyApi.SpotifyConfig;
import SpotifyApi.SpotifyDataAccessObject;
import View.MainPage.MainPage;
import View.ProfileSetup.JoinOrg;
import View.ProfileSetup.SpotifyLogIn;
import View.Questionaire.QuestionnaireView;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class Landingpage {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Landingpage::start);
    }

    private static void start() {
        ViewManagerModel viewManagerModel = new ViewManagerModel();
        LoginViewModel loginViewModel = new LoginViewModel();
        LoggedInViewModel loggedInViewModel = new LoggedInViewModel();
        SignUpViewModel signUpViewModel = new SignUpViewModel();
        JoinOrganizationViewModel joinOrganizationViewModel = new JoinOrganizationViewModel();
        FillQuestionnaireViewModel fillQuestionnaireViewModel = new FillQuestionnaireViewModel();
        HomepageViewModel homepageViewModel = new HomepageViewModel();
        UserDataViewModel userDataViewModel = new UserDataViewModel();
        InitiateSpotifyAuthViewModel initiateSpotifyAuthViewModel = new InitiateSpotifyAuthViewModel();

        UserDataAccessObject userDataAccessObject = new UserDataAccessObject();
        UserProfileDataAccessObject userProfileDataAccessObject = new UserProfileDataAccessObject();
        UserInfoDataAccessObject userInfoDataAccessObject = new UserInfoDataAccessObject();
        UserMatchingDataAccessObject userMatchingDataAccessObject = new UserMatchingDataAccessObject();
        SpotifyMusicProfileDataAccessObject spotifyMusicProfileDataAccessObject =
                new SpotifyMusicProfileDataAccessObject();
        SpotifyAuthTokenDataAccessObject spotifyAuthTokenDataAccessObject =
                new SpotifyAuthTokenDataAccessObject();
        OrganizationDataAccessObject organizationDataAccessObject = new OrganizationDataAccessObject();
        DepartmentDataAccessObject departmentDataAccessObject = new DepartmentDataAccessObject();

        MatchingManager.getInstance().setMatchingSystemObject(new BasicMatching());
        InitializeDomainInteractor initializeDomainInteractor = new InitializeDomainInteractor(
                userDataAccessObject,
                userProfileDataAccessObject,
                userInfoDataAccessObject,
                userMatchingDataAccessObject,
                departmentDataAccessObject,
                spotifyMusicProfileDataAccessObject);

        SignUpPresenter signUpPresenter = new SignUpPresenter(signUpViewModel, viewManagerModel);
        SignUpInputBoundary signUpInteractor = new SignUpInteractor(
                userDataAccessObject, userProfileDataAccessObject, signUpPresenter);
        SignUpController signUpController = new SignUpController(signUpInteractor);

        JoinOrganizationPresenter joinOrganizationPresenter = new JoinOrganizationPresenter(
                joinOrganizationViewModel, fillQuestionnaireViewModel, viewManagerModel);
        JoinOrganizationInputBoundary joinOrganizationInteractor = new JoinOrganizationInteractor(
                userDataAccessObject,
                organizationDataAccessObject,
                departmentDataAccessObject,
                joinOrganizationPresenter);
        JoinOrganizationController joinOrganizationController =
                new JoinOrganizationController(joinOrganizationInteractor);

        FillQuestionnairePresenter fillQuestionnairePresenter = new FillQuestionnairePresenter(
                viewManagerModel, fillQuestionnaireViewModel, homepageViewModel);
        FillQuestionnaireInputBoundary fillQuestionnaireInteractor = new FillQuestionnaireInteractor(
                userInfoDataAccessObject,
                userMatchingDataAccessObject,
                initializeDomainInteractor,
                fillQuestionnairePresenter);
        FillQuestionnaireController fillQuestionnaireController =
                new FillQuestionnaireController(fillQuestionnaireInteractor);

        LoginPresenter loginPresenter = new LoginPresenter(
                loginViewModel, loggedInViewModel, viewManagerModel);
        LoginInputBoundary loginInteractor = new LoginInteractor(
                userDataAccessObject,
                userProfileDataAccessObject,
                userInfoDataAccessObject,
                userMatchingDataAccessObject,
                initializeDomainInteractor,
                loginPresenter);
        LoginController loginController = new LoginController(loginInteractor);

        LogoutPresenter logoutPresenter = new LogoutPresenter(
                loginViewModel, loggedInViewModel, viewManagerModel);
        LogoutInputBoundary logoutInteractor = new LogoutInteractor(userDataAccessObject, logoutPresenter);
        LogoutController logoutController = new LogoutController(logoutInteractor);

        UserDataPresenter userDataPresenter = new UserDataPresenter(userDataViewModel, viewManagerModel);
        ViewUserDataInputBoundary viewUserDataInteractor = new ViewUserDataInteractor(
                userDataAccessObject,
                userProfileDataAccessObject,
                departmentDataAccessObject,
                userInfoDataAccessObject,
                userDataPresenter);
        EditUserProfileInputBoundary editUserProfileInteractor =
                new EditUserProfileInteractor(userProfileDataAccessObject, userDataPresenter);
        UserDataController userDataController =
                new UserDataController(viewUserDataInteractor, editUserProfileInteractor);

        HomepagePresenter homepagePresenter = new HomepagePresenter(homepageViewModel);
        ViewHomepageInputBoundary viewHomepageInteractor =
                new ViewHomepageInteractor(
                        homepagePresenter,
                        userProfileDataAccessObject,
                        spotifyMusicProfileDataAccessObject);
        MatchDataInputBoundary matchDataInteractor =
                new MatchDataInteractor(userMatchingDataAccessObject);
        HomepageController homepageController = new HomepageController(
                viewHomepageInteractor, matchDataInteractor, viewUserDataInteractor);

        SpotifyDataAccessInterface spotifyDataAccessObject =
                new SpotifyDataAccessObject(new SpotifyConfig());
        InitiateSpotifyAuthPresenter initiateSpotifyAuthPresenter =
                new InitiateSpotifyAuthPresenter(initiateSpotifyAuthViewModel);
        InitiateSpotifyAuthInputBoundary initiateSpotifyAuthInteractor =
                new InitiateSpotifyAuthInteractor(spotifyDataAccessObject, initiateSpotifyAuthPresenter);
        InitiateSpotifyAuthController initiateSpotifyAuthController =
                new InitiateSpotifyAuthController(initiateSpotifyAuthInteractor);

        CompleteSpotifyAuthPresenter completeSpotifyAuthPresenter =
                new CompleteSpotifyAuthPresenter(homepageViewModel, viewManagerModel);
        CompleteSpotifyAuthInputBoundary completeSpotifyAuthInteractor = new CompleteSpotifyAuthInteractor(
                spotifyDataAccessObject,
                spotifyAuthTokenDataAccessObject,
                spotifyMusicProfileDataAccessObject,
                userProfileDataAccessObject,
                completeSpotifyAuthPresenter);
        CompleteSpotifyAuthController completeSpotifyAuthController =
                new CompleteSpotifyAuthController(completeSpotifyAuthInteractor);
        try {
            new SpotifyAuthorizationCallbackServer(
                    completeSpotifyAuthController,
                    initiateSpotifyAuthViewModel).start();
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not start the Spotify authorization callback server.", exception);
        }

        JPanel root = new JPanel(new CardLayout());
        Map<String, JComponent> views = new LinkedHashMap<>();
        views.put(LoginViewModel.VIEW_NAME, new LoginPanel(
                loginController, loginViewModel, () -> navigate(viewManagerModel, SignUpViewModel.VIEW_NAME)));
        views.put(SignUpViewModel.VIEW_NAME, new Signup(
                signUpController,
                signUpViewModel,
                () -> navigate(viewManagerModel, LoginViewModel.VIEW_NAME)));
        views.put(JoinOrganizationViewModel.VIEW_NAME,
                new JoinOrg(joinOrganizationController, joinOrganizationViewModel));
        views.put(FillQuestionnaireViewModel.VIEW_NAME,
                new QuestionnaireView(fillQuestionnaireController, fillQuestionnaireViewModel));
        views.put(InitiateSpotifyAuthViewModel.VIEW_NAME, new SpotifyLogIn(
                () -> {
                    if (UseCaseManager.getInstance().getCurrentUser() == null) {
                        return null;
                    }
                    return UseCaseManager.getInstance().getCurrentUser().getUsername();
                },
                initiateSpotifyAuthController,
                initiateSpotifyAuthViewModel));
        views.put(HomepageViewModel.VIEW_NAME, new MainPage(
                homepageController,
                homepageViewModel,
                userDataController,
                userDataViewModel,
                logoutController,
                viewManagerModel));
        root.add(views.get(LoginViewModel.VIEW_NAME), LoginViewModel.VIEW_NAME);
        root.add(views.get(SignUpViewModel.VIEW_NAME), SignUpViewModel.VIEW_NAME);
        root.add(views.get(JoinOrganizationViewModel.VIEW_NAME), JoinOrganizationViewModel.VIEW_NAME);
        root.add(views.get(FillQuestionnaireViewModel.VIEW_NAME), FillQuestionnaireViewModel.VIEW_NAME);
        root.add(views.get(InitiateSpotifyAuthViewModel.VIEW_NAME), InitiateSpotifyAuthViewModel.VIEW_NAME);
        root.add(views.get(HomepageViewModel.VIEW_NAME), HomepageViewModel.VIEW_NAME);

        JFrame frame = new JFrame("Team Project");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(700, 600));
        frame.setContentPane(root);

        ApplicationRouter router = new ApplicationRouter(viewManagerModel, (CardLayout) root.getLayout(), root);
        viewManagerModel.addListener(router);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        navigate(viewManagerModel, LoginViewModel.VIEW_NAME);
    }

    private static void navigate(ViewManagerModel viewManagerModel, String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }

    private static final class ApplicationRouter implements ViewManagerModelListener {
        private final ViewManagerModel viewManagerModel;
        private final CardLayout layout;
        private final JPanel root;

        private ApplicationRouter(ViewManagerModel viewManagerModel, CardLayout layout, JPanel root) {
            this.viewManagerModel = viewManagerModel;
            this.layout = layout;
            this.root = root;
        }

        @Override
        public void viewChanged() {
            SwingUtilities.invokeLater(() -> {
                String viewName = viewManagerModel.getCurrentViewName();
                if (UserDataViewModel.VIEW_NAME.equals(viewName)) {
                    layout.show(root, HomepageViewModel.VIEW_NAME);
                } else {
                    layout.show(root, viewName);
                }
            });
        }
    }

    private static final class LoginPanel extends JPanel implements ViewModelListener {
        private final LoginViewModel viewModel;
        private final JLabel errorLabel = new JLabel(" ");

        private LoginPanel(LoginController controller, LoginViewModel viewModel, Runnable onSignUp) {
            this.viewModel = viewModel;
            viewModel.addListener(this);
            setLayout(new GridBagLayout());

            JPanel content = new JPanel(new GridBagLayout());
            content.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.insets = new Insets(7, 6, 7, 6);
            constraints.anchor = GridBagConstraints.WEST;

            JTextField username = new JTextField(22);
            JPasswordField password = new JPasswordField(22);
            addRow(content, constraints, 0, "Username", username);
            addRow(content, constraints, 1, "Password", password);

            errorLabel.setForeground(Color.RED);
            constraints.gridx = 0;
            constraints.gridy = 2;
            constraints.gridwidth = 2;
            content.add(errorLabel, constraints);

            JButton login = new JButton("Log In");
            login.addActionListener(event -> {
                LoginState state = viewModel.getState();
                state.setUsername(username.getText().trim());
                state.setPassword(new String(password.getPassword()));
                state.setErrorMessage(null);
                controller.execute(state.getUsername(), state.getPassword());
            });
            JButton signUp = new JButton("Sign Up");
            signUp.addActionListener(event -> onSignUp.run());

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
            actions.add(login);
            actions.add(signUp);
            constraints.gridy = 3;
            content.add(actions, constraints);

            JPanel page = new JPanel(new BorderLayout(8, 8));
            page.add(new JLabel("Welcome", SwingConstants.CENTER), BorderLayout.NORTH);
            page.add(content, BorderLayout.CENTER);
            add(page);
        }

        @Override
        public void stateChanged() {
            SwingUtilities.invokeLater(() -> {
                LoginState state = viewModel.getState();
                errorLabel.setText(state.getErrorMessage() == null ? " " : state.getErrorMessage());
            });
        }

        private static void addRow(
                JPanel panel,
                GridBagConstraints constraints,
                int row,
                String label,
                JComponent input) {
            constraints.gridx = 0;
            constraints.gridy = row;
            constraints.gridwidth = 1;
            panel.add(new JLabel(label + ":"), constraints);
            constraints.gridx = 1;
            panel.add(input, constraints);
        }
    }
}
