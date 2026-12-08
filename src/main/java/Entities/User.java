package Entities;

import java.util.HashMap;

public class User {
    private final String username;
    private final String password;
    private UserProfile profile;
    private Organization organization;

    private User(String username, String password, UserProfile profile) {
        this.username = username;
        this.password = password;
        this.profile = profile;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public UserProfile getUserProfile() {
        return profile;
    }

    public void setUserProfile(UserProfile profile) {
        if (profile != null && !username.equals(profile.getUsername())) {
            throw new IllegalArgumentException("Profile username must match the user.");
        }
        this.profile = profile;
    }

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public HashMap<String, Department> getDepartments() {
        return organization.getDepartments(this);
    }

    public boolean addDepartment(Department department) {
        return organization.assignDepartment(this, department);
    }

    public boolean removeDepartment(Department department) {
        return organization.unassignDepartment(this, department);
    }

    /**
     * @param sameDepartment whether to consider only departments the user is in
     * @return mapping from username to user of the coworkers
     */
    public HashMap<String, User> getCoworkers(boolean sameDepartment) {
        HashMap<String, User> result = new HashMap<>();
        if (sameDepartment) {
            HashMap<String, Department> departments = organization.getDepartments(this);
            for (Department department : departments.values()) {
                result.putAll(organization.getMembers(department));
            }
        } else {
            result.putAll(organization.getMembers());
        }
        result.remove(username);
        return result;
    }

    public HashMap<String, User> getCoworkers() {
        return getCoworkers(false);
    }

    public static User UserFactory(String username, String password, UserProfile profile) throws IllegalArgumentException {
        if (username == null) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (password == null) {
            throw new IllegalArgumentException("Password is required.");
        }

        return new User(username, password, profile);
    }

}