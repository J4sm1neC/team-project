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

    public JoinOrg(JoinOrganizationController controller, JoinOrganizationViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addListener(this);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        JTextField organizationName = new JTextField(22);
        JTextField departmentName = new JTextField(22);
        form.add(new JLabel("Organization:"));
        form.add(organizationName);
        form.add(new JLabel("Department:"));
        form.add(departmentName);

        JButton next = new JButton("Continue");
        next.addActionListener(event ->
                controller.execute(organizationName.getText().trim(), departmentName.getText().trim()));

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        content.add(new JLabel("Join your organization", SwingConstants.CENTER), BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(errorLabel, BorderLayout.SOUTH);

        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(content, BorderLayout.CENTER);
        add(next, BorderLayout.SOUTH);
    }

    @Override
    public void stateChanged() {
        SwingUtilities.invokeLater(() -> {
            JoinOrganizationState state = (JoinOrganizationState) viewModel.getState();
            errorLabel.setText(state.getJoinOrganizationError() == null
                    ? " "
                    : state.getJoinOrganizationError());
        });
    }
}
