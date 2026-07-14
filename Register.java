import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.security.MessageDigest;

public class Register extends JFrame implements ActionListener {
    JTextField usernameField;
    JPasswordField passwordField;
    JButton registerBtn, backBtn;
    static HashMap<String, String> userData = new HashMap<>();

    public Register() {
        setTitle("User Registration");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10,10,10,10);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Register New Account", SwingConstants.CENTER);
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

        registerBtn = new JButton("Register");
        backBtn = new JButton("Back");
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(registerBtn);
        btnPanel.add(backBtn);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        panel.add(btnPanel, c);

        add(panel);
        registerBtn.addActionListener(this);
        backBtn.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == registerBtn) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!");
                return;
            }

            if (userData.containsKey(username)) {
                JOptionPane.showMessageDialog(this, "User already exists!");
            } else {
                userData.put(username, hashPassword(password));
                JOptionPane.showMessageDialog(this, "Registration successful!");
                dispose();
                new Login().setVisible(true);
            }
        } else if (e.getSource() == backBtn) {
            dispose();
            new Main().setVisible(true);
        }
    }

    // Simple SHA-256 hashing so plaintext passwords are never stored.
    static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Hashing failed", e);
        }
    }
}
