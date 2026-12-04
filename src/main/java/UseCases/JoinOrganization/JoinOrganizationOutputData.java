package UseCases.JoinOrganization;

import BoundaryData.OutputData;

public class JoinOrganizationOutputData extends OutputData {
    private final String username;
    private final String organizationName;
    private final String departmentName;

    public JoinOrganizationOutputData(String username, String organizationName, String departmentName) {
        this.username = username;
        this.organizationName = organizationName;
        this.departmentName = departmentName;
    }

    public String getUsername() {
        return username;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getDepartmentName() {
        return departmentName;
    }
}
