package UseCases.InitializeDomain;

import DataAccess.DepartmentDataAccessInterface;
import DataAccess.SpotifyMusicProfileDataAccessInterface;
import DataAccess.UserInfoDataAccessInterface;
import DataAccess.UserMatchingDataAccessInterface;
import DataAccess.UserProfileDataAccessInterface;
import Entities.Department;
import Entities.Organization;
import Entities.User;
import Entities.UserProfile;
import UseCases.Core.CachedMusicProfile;
import UseCases.Core.UserContainer;
import UseCases.Core.UserQuestionnaireData;
import UseCases.Login.LoginUserDataAccessInterface;
import UseCases.Core.UserMatchingData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InitializeDomainInteractor {
    private final LoginUserDataAccessInterface userDataAccess;
    private final UserProfileDataAccessInterface userProfileDataAccess;
    private final UserInfoDataAccessInterface userInfoDataAccess;
    private final UserMatchingDataAccessInterface userMatchingDataAccess;
    private final DepartmentDataAccessInterface departmentDataAccess;
    private final SpotifyMusicProfileDataAccessInterface musicProfileDataAccess;

    public InitializeDomainInteractor(
            LoginUserDataAccessInterface userDataAccess,
            UserProfileDataAccessInterface userProfileDataAccess,
            UserInfoDataAccessInterface userInfoDataAccess,
            UserMatchingDataAccessInterface userMatchingDataAccess,
            DepartmentDataAccessInterface departmentDataAccess,
            SpotifyMusicProfileDataAccessInterface musicProfileDataAccess) {
        this.userDataAccess = userDataAccess;
        this.userProfileDataAccess = userProfileDataAccess;
        this.userInfoDataAccess = userInfoDataAccess;
        this.userMatchingDataAccess = userMatchingDataAccess;
        this.departmentDataAccess = departmentDataAccess;
        this.musicProfileDataAccess = musicProfileDataAccess;
    }

    public HashMap<String, UserContainer> execute(User currentUser, UserContainer currentUserContainer)
            throws SQLException {
        HashMap<String, UserContainer> userContainers = new HashMap<>();
        Optional<CachedMusicProfile> currentMusicProfile =
                musicProfileDataAccess.findByUsername(currentUser.getUsername());
        UserContainer populatedCurrentUserContainer = new UserContainer(
                currentUser,
                currentUserContainer.getUserQuestionnaireData(),
                currentUserContainer.getUserMatchingData(),
                currentMusicProfile.map(CachedMusicProfile::getMusicProfile).orElse(null));
        userContainers.put(currentUser.getUsername(), populatedCurrentUserContainer);

        Organization organization = currentUser.getOrganization();
        if (organization == null) {
            return userContainers;
        }

        Map<String, Department> departments = new HashMap<>();
        for (Department department : departmentDataAccess.findByOrganization(organization)) {
            Department existingDepartment = organization.getDepartments().get(department.getName());
            if (existingDepartment == null) {
                organization.addDepartment(department);
                existingDepartment = department;
            }
            departments.put(existingDepartment.getName(), existingDepartment);
        }

        addOrganizationMember(currentUser, organization);
        assignDepartments(currentUser, departments);

        List<User> organizationUsers = userDataAccess.findByOrganization(organization.getName());
        for (User user : organizationUsers) {
            if (currentUser.getUsername().equals(user.getUsername())) {
                continue;
            }

            user.setOrganization(organization);
            Optional<UserContainer> userContainer = loadUserContainer(user);
            if (userContainer.isEmpty()) {
                continue;
            }

            addOrganizationMember(user, organization);
            assignDepartments(user, departments);
            userContainers.put(user.getUsername(), userContainer.get());
        }
        return userContainers;
    }

    private Optional<UserContainer> loadUserContainer(User user) throws SQLException {
        Optional<UserProfile> profile = userProfileDataAccess.findByUsername(user.getUsername());
        Optional<UserQuestionnaireData> questionnaire =
                userInfoDataAccess.findByUsername(user.getUsername());
        Optional<UserMatchingData> matching = userMatchingDataAccess.findByUsername(user.getUsername());
        if (profile.isEmpty() || questionnaire.isEmpty() || matching.isEmpty()) {
            return Optional.empty();
        }

        user.setUserProfile(profile.get());
        Optional<CachedMusicProfile> musicProfile =
                musicProfileDataAccess.findByUsername(user.getUsername());
        return Optional.of(new UserContainer(
                user,
                questionnaire.get(),
                matching.get(),
                musicProfile.map(CachedMusicProfile::getMusicProfile).orElse(null)));
    }

    private void addOrganizationMember(User user, Organization organization) throws SQLException {
        if (!organization.getMembers().containsKey(user.getUsername())
                && !organization.addMember(user)) {
            throw new SQLException("Could not add user to the in-memory organization: " + user.getUsername());
        }
    }

    private void assignDepartments(User user, Map<String, Department> departments) throws SQLException {
        for (Department membership : departmentDataAccess.findByUser(user.getUsername())) {
            Department department = departments.get(membership.getName());
            if (department != null && !user.addDepartment(department)) {
                throw new SQLException("Could not assign user to the in-memory department: "
                        + user.getUsername() + " -> " + department.getName());
            }
        }
    }
}
