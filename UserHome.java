import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class UserHome extends JFrame implements ActionListener {

    private JButton encryptBtn, decryptBtn, logoutBtn;
    private String username;

    public UserHome(String username) {
        this.username = username;

        setTitle("Welcome, " + username);
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));
        setResizable(false);

        JLabel heading = new JLabel("File Encryption & Decryption Tool", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        heading.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JPanel btnPanel = new JPanel(new GridLayout(3,1,10,10));
        encryptBtn = new JButton("Encrypt File");
        decryptBtn = new JButton("Decrypt File");
        logoutBtn = new JButton("Logout");

        btnPanel.add(encryptBtn);
        btnPanel.add(decryptBtn);
        btnPanel.add(logoutBtn);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(20, 80, 20, 80));

        add(heading, BorderLayout.NORTH);
        add(btnPanel, BorderLayout.CENTER);

        encryptBtn.addActionListener(this);
        decryptBtn.addActionListener(this);
        logoutBtn.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == encryptBtn) {
            dispose();
            new EncryptFile(username).setVisible(true);
        } else if (e.getSource() == decryptBtn) {
            dispose();
            new DecryptFile(username).setVisible(true);
        } else if (e.getSource() == logoutBtn) {
            JOptionPane.showMessageDialog(this, "Logged out successfully!");
            dispose();
            new Main().setVisible(true);
        }
    }
}
