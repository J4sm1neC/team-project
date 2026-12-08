package UseCases.JoinOrganization;

import DataAccess.DepartmentDataAccessInterface;
import DataAccess.OrganizationDataAccessInterface;
import Entities.Department;
import Entities.Organization;
import Entities.User;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Collections;
import java.util.stream.Collectors;
import UseCases.Core.UseCaseManager;

public class JoinOrganizationInteractor implements JoinOrganizationInputBoundary {
    private final JoinOrganizationUserDataAccessInterface userDataAccess;
    private final OrganizationDataAccessInterface organizationDataAccess;
    private final DepartmentDataAccessInterface departmentDataAccess;
    private final JoinOrganizationOutputBoundary presenter;

    public JoinOrganizationInteractor(
            JoinOrganizationUserDataAccessInterface userDataAccess,
            OrganizationDataAccessInterface organizationDataAccess,
            DepartmentDataAccessInterface departmentDataAccess,
            JoinOrganizationOutputBoundary presenter) {
        this.userDataAccess = userDataAccess;
        this.organizationDataAccess = organizationDataAccess;
        this.departmentDataAccess = departmentDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void loadOrganizations() {
        try {
            List<String> organizationNames = organizationDataAccess.findAll().stream()
                    .map(Organization::getName)
                    .collect(Collectors.toList());
            presenter.prepareOrganizationOptions(organizationNames);
        } catch (SQLException e) {
            throw new RuntimeException("Could not load organizations.", e);
        }
    }

    @Override
    public void loadDepartments(String organizationName) {
        if (organizationName == null || organizationName.trim().isEmpty()) {
            presenter.prepareDepartmentOptions(Collections.emptyList());
            return;
        }
        try {
            Optional<Organization> organization = organizationDataAccess.findByName(organizationName);
            if (organization.isEmpty()) {
                presenter.prepareFailView("Organization does not exist.");
                return;
            }
            List<String> departmentNames = departmentDataAccess.findByOrganization(organization.get()).stream()
                    .map(Department::getName)
                    .collect(Collectors.toList());
            presenter.prepareDepartmentOptions(departmentNames);
        } catch (SQLException e) {
            throw new RuntimeException("Could not load departments for " + organizationName + ".", e);
        }
    }

    @Override
    public void execute(JoinOrganizationInputData inputData) {
        String failure = null;
        if (inputData == null
                || inputData.getOrganizationName() == null
                || inputData.getOrganizationName().isEmpty()
                || inputData.getDepartmentName() == null
                || inputData.getDepartmentName().isEmpty()) {
            failure = "Organization and department are required.";
        } else {
            try {
                User user = UseCaseManager.getInstance().getCurrentUser();
                if (user == null) {
                    failure = "A user must be signed up before joining an organization.";
                } else {
                    Optional<Organization> foundOrganization =
                            organizationDataAccess.findByName(inputData.getOrganizationName());
                    if (foundOrganization.isEmpty()) {
                        failure = "Organization does not exist.";
                    } else {
                        Organization organization = foundOrganization.get();
                        if (user.getOrganization() != null
                                && !user.getOrganization().getName().equals(organization.getName())) {
                            failure = "User already belongs to another organization.";
                        } else {
                            List<Department> departments =
                                    departmentDataAccess.findByOrganization(organization);
                            for (Department department : departments) {
                                organization.addDepartment(department);
                            }
                            Optional<Department> foundDepartment =
                                    departments.stream()
                                            .filter(department ->
                                                    department.getName().equals(inputData.getDepartmentName()))
                                            .findFirst();
                            if (foundDepartment.isEmpty()) {
                                failure = "Department does not belong to the selected organization.";
                            } else {
                                boolean joiningOrganization = user.getOrganization() == null;
                                user.setOrganization(organization);
                                if (!organization.getMembers().containsKey(user.getUsername())) {
                                    organization.addMember(user);
                                }
                                if (joiningOrganization) {
                                    userDataAccess.update(user.getUsername(), user);
                                }

                                Department department = foundDepartment.get();
                                if (!departmentDataAccess.assignToUser(user.getUsername(), department)) {
                                    failure = "Could not assign the user to the selected department.";
                                } else {
                                    user.addDepartment(department);
                                    UseCaseManager.getInstance().setCurrentOrg(organization);
                                    presenter.prepareSuccessView();
                                }
                            }
                        }
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Could not join the organization and department.", e);
            }
        }
        if (failure != null) {
            presenter.prepareFailView(failure);
        }
    }
}
