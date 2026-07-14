import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Login extends JFrame implements ActionListener {
    JTextField usernameField;
    JPasswordField passwordField;
    JButton loginBtn, backBtn;

    public Login() {
        setTitle("User Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10,10,10,10);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Login to Continue", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        panel.add(title, c);

        c.gridwidth = 1;
        JLabel userLabel = new JLabel("Username:");
        c.gridx = 0; c.gridy = 1;
        panel.add(userLabel, c);

        usernameField = new JTextField();
        c.gridx = 1; c.gridy = 1;
        panel.add(usernameField, c);

        JLabel passLabel = new JLabel("Password:");
        c.gridx = 0; c.gridy = 2;
        panel.add(passLabel, c);

        passwordField = new JPasswordField();
        c.gridx = 1; c.gridy = 2;
        panel.add(passwordField, c);

        loginBtn = new JButton("Login");
        backBtn = new JButton("Back");
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(loginBtn);
        btnPanel.add(backBtn);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        panel.add(btnPanel, c);

        add(panel);
        loginBtn.addActionListener(this);
        backBtn.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginBtn) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!");
                return;
            }

            // Check if user exists
            if (Register.userData.containsKey(username) && Register.userData.get(username).equals(Register.hashPassword(password))) {
                JOptionPane.showMessageDialog(this, "Login successful!");
                dispose();
                new UserHome(username).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!");
            }
        } else if (e.getSource() == backBtn) {
            dispose();
            new Main().setVisible(true);
        }
    }
}
