import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main extends JFrame implements ActionListener {
    JButton loginBtn, registerBtn;

    public Main() {
        setTitle("File Encryption & Decryption Tool");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Welcome to File Security Tool", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(20,0,10,0));
        panel.add(title, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.setBackground(Color.WHITE);

        loginBtn = new JButton("Login");
        registerBtn = new JButton("Register");

        buttons.add(loginBtn);
        buttons.add(registerBtn);
        panel.add(buttons, BorderLayout.CENTER);

        add(panel);

        loginBtn.addActionListener(this);
        registerBtn.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginBtn) {
            dispose();
            new Login().setVisible(true);
        } else if (e.getSource() == registerBtn) {
            dispose();
            new Register().setVisible(true);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}
