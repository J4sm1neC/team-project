import InterfaceAdapter.SignUp.SignUpController;
import InterfaceAdapter.SignUp.SignUpState;
import InterfaceAdapter.SignUp.SignUpViewModel;
import InterfaceAdapter.ViewModelListener;

import javax.swing.*;
import java.awt.*;

public class Signup extends JPanel implements ViewModelListener {
    private final SignUpViewModel viewModel;
    private final JLabel errorLabel = new JLabel(" ");

    public Signup(SignUpController controller, SignUpViewModel viewModel, Runnable onBack) {
        this.viewModel = viewModel;
        viewModel.addListener(this);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 6, 5, 6);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;

        JTextField username = addTextField(form, constraints, 0, "Username");
        JPasswordField password = addPasswordField(form, constraints, 1, "Password");
        JPasswordField confirmPassword = addPasswordField(form, constraints, 2, "Confirm password");
        JTextField firstName = addTextField(form, constraints, 3, "First name");
        JTextField lastName = addTextField(form, constraints, 4, "Last name");
        JTextField age = addTextField(form, constraints, 5, "Age");
        JComboBox<String> gender = addComboBox(
                form,
                constraints,
                6,
                "Gender",
                "Select gender",
                "Woman",
                "Man",
                "Nonbinary",
                "Another identity",
                "Prefer not to say");
        JTextField occupation = addTextField(form, constraints, 7, "Occupation");
        JTextField biography = addTextField(form, constraints, 8, "Biography");
        JTextField contact = addTextField(form, constraints, 9, "Contact URL");
        JTextField profilePictureUrl = addTextField(form, constraints, 10, "Profile picture URL");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton back = new JButton("Back");
        back.addActionListener(event -> onBack.run());
        JButton signUp = new JButton("Create account");
        signUp.addActionListener(event -> {
            Integer parsedAge;
            try {
                parsedAge = age.getText().trim().isEmpty()
                        ? null
                        : Integer.valueOf(age.getText().trim());
            } catch (NumberFormatException exception) {
                errorLabel.setText("Enter a valid age.");
                return;
            }
            controller.execute(
                    username.getText().trim(),
                    new String(password.getPassword()),
                    new String(confirmPassword.getPassword()),
                    firstName.getText().trim(),
                    lastName.getText().trim(),
                    parsedAge,
                    selectedGender(gender),
                    occupation.getText().trim(),
                    biography.getText().trim(),
                    contact.getText().trim(),
                    profilePictureUrl.getText().trim());
        });
        actions.add(back);
        actions.add(signUp);

        JPanel content = new JPanel(new BorderLayout());
        content.add(form, BorderLayout.CENTER);
        content.add(errorLabel, BorderLayout.SOUTH);
        add(new JLabel("Create your account", SwingConstants.CENTER), BorderLayout.NORTH);
        add(new JScrollPane(content), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    @Override
    public void stateChanged() {
        SwingUtilities.invokeLater(() -> {
            SignUpState state = viewModel.getState();
            errorLabel.setText(state.getErrorMessage() == null ? " " : state.getErrorMessage());
        });
    }

    private static JTextField addTextField(
            JPanel form,
            GridBagConstraints constraints,
            int row,
            String label) {
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 0;
        form.add(new JLabel(label + ":"), constraints);
        JTextField field = new JTextField(22);
        constraints.gridx = 1;
        constraints.weightx = 1;
        form.add(field, constraints);
        return field;
    }

    private static JPasswordField addPasswordField(
            JPanel form,
            GridBagConstraints constraints,
            int row,
            String label) {
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 0;
        form.add(new JLabel(label + ":"), constraints);
        JPasswordField field = new JPasswordField(22);
        constraints.gridx = 1;
        constraints.weightx = 1;
        form.add(field, constraints);
        return field;
    }

    private static JComboBox<String> addComboBox(
            JPanel form,
            GridBagConstraints constraints,
            int row,
            String label,
            String... options) {
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 0;
        form.add(new JLabel(label + ":"), constraints);
        JComboBox<String> comboBox = new JComboBox<>(options);
        constraints.gridx = 1;
        constraints.weightx = 1;
        form.add(comboBox, constraints);
        return comboBox;
    }

    private static String selectedGender(JComboBox<String> gender) {
        int selectedIndex = gender.getSelectedIndex();
        if (selectedIndex <= 0) {
            return "";
        }
        return gender.getItemAt(selectedIndex);
    }
}
