package questionaire;
import View.ProfileSetup.Preference;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class QuestionnaireView {
    public QuestionnaireView() {
        SwingUtilities.invokeLater(() -> {
            List<QuestionInterface<?>> questions = List.of(
                    new ChooseOneQuestion("q1", "What are your work habits?",
                            List.of("Workaholic", "Slacker", "Good work-life balance"), true),
                    new ChooseOneQuestion("q2", "Favourite beverage?",
                            List.of("Coffee", "Tea", "Soda", "Water"), true),
                    new ChooseOneQuestion("q3", "How do you like to spend your evenings?",
                            List.of("Go out", "Stay in"), true),
                    new ChooseOneQuestion("q4", "Favourite convo topic?",
                            List.of("Office gossip", "Networking & promotions", "Lives outside work"), true),
                    new ChooseOneQuestion("q5","Dream travel destination?",
                            List.of("Beach", "Mountains", "Stay at home"), true),
                    new ChooseOneQuestion("q6", "Are you an early bird or a night owl?",
                            List.of("Early bird", "Night owl"), true),
                    new ChooseOneQuestion("q7", "Milk or cereal first?",
                            List.of("Milk", "Cereal"), true)
            );
            JFrame frame = new JFrame("Questionnaire");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(450, 350);

            JPanel container = new JPanel();
            container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));


            for (QuestionInterface<?> q : questions) {
                container.add(q.renderComponent());
            }

            JButton submitButton = new JButton("Submit");
            submitButton.addActionListener(e -> {
                for (QuestionInterface<?> q : questions) {
                    if (!q.isValid()) {
                        JOptionPane.showMessageDialog(frame, q.getValidationErrorMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                Preference add_preferences = new Preference();
                frame.dispose();
            });

            frame.add(new JScrollPane(container), BorderLayout.CENTER);
            frame.add(submitButton, BorderLayout.SOUTH);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
        }
}
