package UseCases.JoinOrganization;

import Boundary.InputBoundary;

public interface JoinOrganizationInputBoundary extends InputBoundary {
    void execute(JoinOrganizationInputData inputData);

    void loadOrganizations();

    void loadDepartments(String organizationName);
}
