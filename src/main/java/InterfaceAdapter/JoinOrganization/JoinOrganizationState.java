package InterfaceAdapter.JoinOrganization;

import InterfaceAdapter.State;
import java.util.ArrayList;
import java.util.List;

public class JoinOrganizationState implements State{
    private String organizationName = "";
    private String departmentName = "";
    private String joinOrganizationError;
    private List<String> organizationNames = new ArrayList<>();
    private List<String> departmentNames = new ArrayList<>();

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getJoinOrganizationError() {
        return joinOrganizationError;
    }

    public void setJoinOrganizationError(String joinOrganizationError) {
        this.joinOrganizationError = joinOrganizationError;
    }

    public List<String> getOrganizationNames() {
        return new ArrayList<>(organizationNames);
    }

    public void setOrganizationNames(List<String> organizationNames) {
        this.organizationNames = new ArrayList<>(organizationNames);
    }

    public List<String> getDepartmentNames() {
        return new ArrayList<>(departmentNames);
    }

    public void setDepartmentNames(List<String> departmentNames) {
        this.departmentNames = new ArrayList<>(departmentNames);
    }
}
