package InterfaceAdapter.JoinOrganization;

import UseCases.JoinOrganization.JoinOrganizationInputBoundary;
import UseCases.JoinOrganization.JoinOrganizationInputData;

public class JoinOrganizationController {
    private final JoinOrganizationInputBoundary joinOrganizationInteractor;

    public JoinOrganizationController(JoinOrganizationInputBoundary joinOrganizationInteractor){
        this.joinOrganizationInteractor = joinOrganizationInteractor;
    }

    /**
     * Executes the join organization use case.
     */
    public void execute(String organizationName, String departmentName) {
        final JoinOrganizationInputData inputData = new JoinOrganizationInputData(organizationName, departmentName);
        joinOrganizationInteractor.execute(inputData);
    }

    public void loadOrganizations() {
        joinOrganizationInteractor.loadOrganizations();
    }

    public void loadDepartments(String organizationName) {
        joinOrganizationInteractor.loadDepartments(organizationName);
    }
}
