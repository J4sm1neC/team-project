package UseCases.ViewUserData;

import DataAccess.UserDataAccessInterface;
import DataAccess.DepartmentDataAccessInterface;
import DataAccess.UserInfoDataAccessInterface;
import DataAccess.UserProfileDataAccessInterface;
import Entities.Department;
import Entities.User;
import Entities.UserProfile;
import UseCases.Core.UserQuestionnaireData;
import UseCases.Core.UseCaseManager;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class ViewUserDataInteractor implements ViewUserDataInputBoundary {
    private final UserDataAccessInterface userDataAccessObject;
    private final UserProfileDataAccessInterface userProfileDataAccessObject;
    private final DepartmentDataAccessInterface departmentDataAccessObject;
    private final UserInfoDataAccessInterface userInfoDataAccessObject;
    private final ViewUserDataOutputBoundary presenter;

    public ViewUserDataInteractor(
            UserDataAccessInterface userDataAccessObject,
            UserProfileDataAccessInterface userProfileDataAccessObject,
            DepartmentDataAccessInterface departmentDataAccessObject,
            UserInfoDataAccessInterface userInfoDataAccessObject,
            ViewUserDataOutputBoundary presenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.userProfileDataAccessObject = userProfileDataAccessObject;
        this.departmentDataAccessObject = departmentDataAccessObject;
        this.userInfoDataAccessObject = userInfoDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewUserDataInputData inputData) {
        final String username = inputData.getUsername();
        try {
            Optional<User> optUser = userDataAccessObject.findByUsername(username);
            if (optUser.isEmpty()) {
                presenter.prepareFailView(username + ": Account does not exist.");
            } else {
                prepareUserData(username, optUser.get());
            }
        } catch (SQLException e) {
            presenter.prepareFailView("Unable to load user data.");
        }
    }

    private void prepareUserData(String username, User user) throws SQLException {
        Optional<UserProfile> profile = userProfileDataAccessObject.findByUsername(username);
        Optional<UserQuestionnaireData> questionnaire =
                userInfoDataAccessObject.findByUsername(username);
        if (profile.isEmpty()) {
            presenter.prepareFailView(username + ": Profile data is unavailable.");
        } else if (questionnaire.isEmpty()) {
            presenter.prepareFailView(username + ": Questionnaire data is unavailable.");
        } else {
            String organizationName = user.getOrganization() == null
                    ? null
                    : user.getOrganization().getName();
            Set<String> departmentNames = new HashSet<>();
            if (organizationName != null) {
                for (Department department : departmentDataAccessObject.findByUser(username)) {
                    departmentNames.add(department.getName());
                }
            }

            Map<String, Object> questionnaireDataMap = questionnaire.get().getData();
            User currentUser = UseCaseManager.getInstance().getCurrentUser();
            boolean editable = currentUser != null
                    && Objects.equals(username, currentUser.getUsername());
            UserProfile loadedProfile = profile.get();

            ViewUserDataOutputData outputData = new ViewUserDataOutputData(
                    loadedProfile.getFirstName(),
                    loadedProfile.getLastName(),
                    loadedProfile.getAge(),
                    loadedProfile.getGender(),
                    loadedProfile.getOccupation(),
                    loadedProfile.getBiography(),
                    loadedProfile.getContactUrl(),
                    loadedProfile.getProfilePictureUrl(),
                    editable,
                    organizationName,
                    departmentNames,
                    questionnaireDataMap.get("workHabit"),
                    questionnaireDataMap.get("favDrink"),
                    questionnaireDataMap.get("eveningHabit"),
                    questionnaireDataMap.get("favConvo"),
                    questionnaireDataMap.get("favDestination"),
                    questionnaireDataMap.get("sleepHabit"),
                    questionnaireDataMap.get("milkCereal"));
            presenter.prepareSuccessView(outputData);
        }
    }
}