package UseCases.JoinOrganization;

import BoundaryData.InputData;

public class JoinOrganizationInputData extends InputData {
    private final String username;
    private final String organizationName;
    private final String departmentName;

    public JoinOrganizationInputData(String username, String organizationName, String departmentName) {
        this.username = username;
        this.organizationName = organizationName;
        this.departmentName = departmentName;
    }

    String getUsername() {
        return username;
    }

    String getOrganizationName() {
        return organizationName;
    }

    String getDepartmentName() {
        return departmentName;
    }
}
