import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    // 🎨 Your colors
    public static final Color BG = new Color(223, 197, 254);
    public static final Color CARD = new Color(255,191,211);
    public static final Color TEXT = new Color(30, 30, 60);

    public LoginFrame() {

        setTitle("Login");
        setSize(420, 500);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(BG);
        panel.setBounds(0, 0, 420, 500);
        add(panel);

        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(CARD);
        card.setBounds(40, 50, 320, 350);
        panel.add(card);

        // Title
        JLabel title = new JLabel("Rhythmo");
        title.setFont(new Font("Georgia", Font.BOLD, 24));
        title.setForeground(TEXT);
        title.setBounds(95, 20, 200, 30);
        card.add(title);

        // Subtitle
        JLabel subtitle = new JLabel("Login");
        subtitle.setFont(new Font("Georgia", Font.BOLD, 18));
        subtitle.setForeground(TEXT);
        subtitle.setBounds(125, 50, 100, 25);
        card.add(subtitle);

        // Email Label
        JLabel emailLabel = new JLabel("Username:");
        emailLabel.setFont(new Font("Georgia", Font.PLAIN, 14));
        emailLabel.setForeground(TEXT);
        emailLabel.setBounds(30, 90, 100, 20);
        card.add(emailLabel);

        JTextField emailField = new JTextField();
        emailField.setFont(new Font("Georgia", Font.PLAIN, 14));
        emailField.setBounds(30, 110, 250, 30);
        card.add(emailField);

        // Password Label
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Georgia", Font.PLAIN, 14));
        passLabel.setForeground(TEXT);
        passLabel.setBounds(30, 150, 100, 20);
        card.add(passLabel);

        JPasswordField passField = new JPasswordField();
        passField.setFont(new Font("Georgia", Font.PLAIN, 14));
        passField.setBounds(30, 170, 250, 30);
        card.add(passField);

        // Error label
        JLabel error = new JLabel("");
        error.setFont(new Font("Georgia", Font.PLAIN, 12));
        error.setForeground(Color.RED);
        error.setBounds(30, 210, 250, 20);
        card.add(error);

        // Button
        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Georgia", Font.BOLD, 14));
        loginBtn.setBounds(30, 240, 250, 35);
        loginBtn.setBackground(TEXT);
        loginBtn.setForeground(Color.black);
        card.add(loginBtn);

        // Event handling
        loginBtn.addActionListener(e -> {
            String user = emailField.getText();
            String pass = new String(passField.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                error.setText("Fill all fields");
            } else {
                dispose();
                new MainFrame(user).setVisible(true);
            }
        });

        setVisible(true);
    }
}