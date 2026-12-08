package Development.Populators;

import Development.Generators.DomainGenerator;
import Entities.Department;
import Entities.Organization;
import UseCases.Core.UserContainer;

import java.sql.SQLException;
import java.time.Instant;
import java.util.HashMap;

public class DomainPopulator {
    public static void main(String[] args) {
        System.out.println("STARTING DomainPopulator");
        HashMap<String, UserContainer> userContainers
                = DomainGenerator.generate(20, 5, 0.25);
        Organization organization = userContainers.values().iterator().next().getUser().getOrganization();
        System.out.println("DomainPopulator: domain generated");
        try {
            PopulatorManager.getInstance().getOrganizationDAO().create(organization);
            for (Department department : organization.getDepartments().values()) {
                PopulatorManager.getInstance().getDepartmentDAO().create(department);
            }
            for (UserContainer userContainer : userContainers.values()) {
                PopulatorManager.getInstance().getUserDAO().create(userContainer.getUser());
                for (Department department : userContainer.getUser().getDepartments().values()) {
                    if (!PopulatorManager.getInstance().getDepartmentDAO().assignToUser(
                            userContainer.getUsername(), department)) {
                        throw new SQLException("Could not assign user "
                                + userContainer.getUsername() + " to department " + department.getName());
                    }
                }
                PopulatorManager.getInstance().getUserProfileDAO().create(
                        userContainer.getUsername(), userContainer.getUser().getUserProfile());
                PopulatorManager.getInstance().getUserInfoDAO().create(
                        userContainer.getUserQuestionnaireData());
                PopulatorManager.getInstance().getUserMatchingDAO().create(
                        userContainer.getUserMatchingData());
                PopulatorManager.getInstance().getSpotifyMusicProfileDAO().save(
                        userContainer.getUsername(), userContainer.getMusicProfile(), Instant.now());
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        System.out.println("FINISHING DomainPopulator");
    }
}
