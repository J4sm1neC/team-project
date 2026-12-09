package UseCases.JoinOrganization;

import Boundary.OutputBoundary;
import java.util.List;

public interface JoinOrganizationOutputBoundary extends OutputBoundary {
    void prepareSuccessView();

    void prepareFailView(String errorMessage);

    void prepareOrganizationOptions(List<String> organizationNames);

    void prepareDepartmentOptions(List<String> departmentNames);
}
