import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;

// am currently creating visual background + logo!!!
public class Landingpage {

    public static void main(String[] args) {
        //giant frame
        JFrame page = new JFrame();
        page.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 1. Load your image into a JLabel
        URL imageUrl = Landingpage.class.getResource("/coffee with coworkers.png");
        JLabel backgroundLabel = new JLabel(new ImageIcon(imageUrl));

        // frame
        JFrame frame = new JFrame();
        frame.setSize(350,200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // login
        JPanel login = new JPanel();
        login.setBackground(Color.LIGHT_GRAY);
        login.setLayout(new BoxLayout(login, BoxLayout.Y_AXIS));
        login.setSize(15, 20);

        //username input
        JPanel username = new JPanel();
        username.add(new JLabel("Username:"));
        username.add(new JTextField(10));
        login.add(username);

        //password input
        JPanel password = new JPanel();
        password.add(new JLabel("Password:"));
        password.add(new JPasswordField(10));
        login.add(password);

        //login or signup button
        JPanel buttons = new JPanel();
        JButton signup = new JButton("Sign Up");
        buttons.add(signup);
        buttons.add(new JButton("Log In"));
        login.add(buttons);
        frame.add(login);
        signup.addActionListener(e ->{
                Signup signupPage= new Signup();
                frame.dispose();
            });



        frame.setVisible(true);
    }

}


