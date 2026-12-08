package View.ProfileSetup;

import InterfaceAdapter.JoinOrganization.JoinOrganizationController;
import InterfaceAdapter.JoinOrganization.JoinOrganizationState;
import InterfaceAdapter.JoinOrganization.JoinOrganizationViewModel;
import InterfaceAdapter.ViewModelListener;

import javax.swing.*;
import java.awt.*;

public class JoinOrg extends JPanel implements ViewModelListener {
    private final JoinOrganizationViewModel viewModel;
    private final JLabel errorLabel = new JLabel(" ");
    private final JComboBox<String> organizationChoice = new JComboBox<>();
    private final JComboBox<String> departmentChoice = new JComboBox<>();
    private boolean updatingChoices;

    public JoinOrg(JoinOrganizationController controller, JoinOrganizationViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addListener(this);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Organization:"));
        form.add(organizationChoice);
        form.add(new JLabel("Department:"));
        form.add(departmentChoice);

        organizationChoice.addActionListener(event -> {
            if (updatingChoices) {
                return;
            }
            String selectedOrganization = selectedValue(organizationChoice);
            replaceOptions(departmentChoice, "Select department", java.util.Collections.emptyList(), null);
            if (selectedOrganization != null) {
                controller.loadDepartments(selectedOrganization);
            }
        });

        JButton next = new JButton("Continue");
        next.addActionListener(event -> {
            String organizationName = selectedValue(organizationChoice);
            String departmentName = selectedValue(departmentChoice);
            if (organizationName == null || departmentName == null) {
                errorLabel.setText("Select an organization and department.");
                return;
            }
            controller.execute(organizationName, departmentName);
        });

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        content.add(new JLabel("Join your organization", SwingConstants.CENTER), BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(errorLabel, BorderLayout.SOUTH);

        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(content, BorderLayout.CENTER);
        add(next, BorderLayout.SOUTH);
        replaceOptions(organizationChoice, "Select organization", java.util.Collections.emptyList(), null);
        replaceOptions(departmentChoice, "Select department", java.util.Collections.emptyList(), null);
        controller.loadOrganizations();
    }

    @Override
    public void stateChanged() {
        SwingUtilities.invokeLater(() -> {
            JoinOrganizationState state = (JoinOrganizationState) viewModel.getState();
            errorLabel.setText(state.getJoinOrganizationError() == null
                    ? " "
                    : state.getJoinOrganizationError());
            String selectedOrganization = selectedValue(organizationChoice);
            String selectedDepartment = selectedValue(departmentChoice);
            updatingChoices = true;
            replaceOptions(
                    organizationChoice,
                    "Select organization",
                    state.getOrganizationNames(),
                    selectedOrganization);
            replaceOptions(
                    departmentChoice,
                    "Select department",
                    state.getDepartmentNames(),
                    selectedDepartment);
            updatingChoices = false;
        });
    }

    private static String selectedValue(JComboBox<String> choice) {
        Object selected = choice.getSelectedItem();
        if (!(selected instanceof String) || ((String) selected).startsWith("Select ")) {
            return null;
        }
        return (String) selected;
    }

    private void replaceOptions(
            JComboBox<String> choice,
            String placeholder,
            java.util.List<String> values,
            String selectedValue) {
        boolean previousUpdatingState = updatingChoices;
        updatingChoices = true;
        choice.removeAllItems();
        choice.addItem(placeholder);
        for (String value : values) {
            choice.addItem(value);
        }
        if (selectedValue != null && values.contains(selectedValue)) {
            choice.setSelectedItem(selectedValue);
        } else {
            choice.setSelectedIndex(0);
        }
        updatingChoices = previousUpdatingState;
    }
}
