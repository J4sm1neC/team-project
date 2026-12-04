package View.ProfileSetup;
import questionaire.QuestionnaireView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.*;

public class JoinOrg {
    public JoinOrg() {
        JFrame joinorg = new JFrame();
        joinorg.setSize(350,200);
        JPanel page = new JPanel();
        JLabel org = new JLabel("Join Organization: ");
        JTextField orgname = new JTextField(20);
        page.add(org);
        page.add(orgname);
        joinorg.add(page);

        JPanel button = new JPanel();
        JButton next = new JButton("Next");
        button.add(next);
        page.add(button);

        next.addActionListener(e ->{
            QuestionnaireView questionnaire = new QuestionnaireView();
            joinorg.dispose();
        });
        joinorg.add(page);
        joinorg.setVisible(true);


    }
}
