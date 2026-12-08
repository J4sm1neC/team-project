package View.Questionaire;

import InterfaceAdapter.FillQuestionnaire.FillQuestionnaireController;
import InterfaceAdapter.FillQuestionnaire.FillQuestionnaireState;
import InterfaceAdapter.FillQuestionnaire.FillQuestionnaireViewModel;
import InterfaceAdapter.ViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class QuestionnaireView extends JPanel implements ViewModelListener {
    private final FillQuestionnaireController controller;
    private final FillQuestionnaireViewModel viewModel;
    private final JLabel errorLabel = new JLabel(" ");
    private final List<QuestionInterface<String>> questions = List.of(
            new ChooseOneQuestion("workHabit", "What are your work habits?",
                    List.of("Workaholic", "Slacker", "Good work-life balance"), true),
            new ChooseOneQuestion("favDrink", "Favourite beverage?",
                    List.of("Coffee", "Tea", "Soda", "Water"), true),
            new ChooseOneQuestion("eveningHabit", "How do you like to spend your evenings?",
                    List.of("Go out", "Stay in"), true),
            new ChooseOneQuestion("favConvo", "Favourite conversation topic?",
                    List.of("Office gossip", "Networking & promotions", "Lives outside work"), true),
            new ChooseOneQuestion("favDestination", "Dream travel destination?",
                    List.of("Beach", "Mountains", "Stay at home"), true),
            new ChooseOneQuestion("sleepHabit", "Are you an early bird or a night owl?",
                    List.of("Early bird", "Night owl"), true),
            new ChooseOneQuestion("milkCereal", "Milk or cereal first?",
                    List.of("Milk", "Cereal"), true));

    public QuestionnaireView(
            FillQuestionnaireController controller,
            FillQuestionnaireViewModel viewModel) {
        this.controller = controller;
        this.viewModel = viewModel;
        viewModel.addListener(this);
        setLayout(new BorderLayout(8, 8));

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        for (QuestionInterface<String> question : questions) {
            container.add(question.renderComponent());
        }

        JButton submit = new JButton("Submit questionnaire");
        submit.addActionListener(event -> submitAnswers());
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(errorLabel, BorderLayout.CENTER);
        footer.add(submit, BorderLayout.EAST);

        add(new JLabel("Your questionnaire", SwingConstants.CENTER), BorderLayout.NORTH);
        add(new JScrollPane(container), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    @Override
    public void stateChanged() {
        SwingUtilities.invokeLater(() -> {
            FillQuestionnaireState state = (FillQuestionnaireState) viewModel.getState();
            errorLabel.setText(state.getFillQuestionnaireError() == null
                    ? " "
                    : state.getFillQuestionnaireError());
        });
    }

    private void submitAnswers() {
        for (QuestionInterface<String> question : questions) {
            if (!question.isValid()) {
                errorLabel.setText(question.getValidationErrorMessage());
                return;
            }
        }

        controller.execute(
                answer("workHabit"),
                answer("favDrink"),
                answer("eveningHabit"),
                answer("favConvo"),
                answer("favDestination"),
                answer("sleepHabit"),
                answer("milkCereal"));
    }

    private String answer(String id) {
        for (QuestionInterface<String> question : questions) {
            if (id.equals(question.getId())) {
                return question.getAnswer();
            }
        }
        throw new IllegalStateException("Question not found: " + id);
    }
}
