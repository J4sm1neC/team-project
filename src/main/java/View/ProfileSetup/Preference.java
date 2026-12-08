package View.ProfileSetup;

import javax.swing.*;

public class Preference {
    public Preference() {
        JFrame frame = new JFrame();
        frame.setSize(350,200);
        JPanel general = new JPanel();
        general.setLayout(new BoxLayout(general, BoxLayout.Y_AXIS));

        JPanel description = new JPanel();
        general.add(description.add(new JLabel("Match Preference")));

        JPanel preferred_age = new JPanel();
        JLabel age = new JLabel("Age:");
        String[] age_range = {"No preference", "18-24", "25-32", "33-40", "41-50", "51+"};
        JComboBox<String> ages = new JComboBox<>(age_range);
        preferred_age.add(age);
        preferred_age.add(ages);
        general.add(preferred_age);
        JPanel preferred_department = new JPanel();
        String[] departments = {"No preference", "HR", "Admin", "Tech Support", "Consulting", "Legal"};
        JComboBox<String> dpmt_types = new JComboBox<>(departments);
        JLabel department = new JLabel("Department:");
        preferred_department.add(department);
        preferred_department.add(dpmt_types);
        general.add(preferred_department);
        JPanel preferred_gender = new JPanel();
        String[] genders = {"No preference", "Male", "Female", "Nonbinary", "Other"};
        JComboBox<String> gender_types = new JComboBox<>(genders);
        JLabel gender = new JLabel("Gender:");
        preferred_gender.add(gender);
        preferred_gender.add(gender_types);
        general.add(preferred_gender);

        //default no preference

        JPanel button = new JPanel();
        JButton next = new JButton("Next");
        button.add(next);
        general.add(button);
        next.addActionListener(e -> frame.dispose());
        frame.add(general);
        frame.setVisible(true);
    }
}
