import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;

public class EncryptFile extends JFrame implements ActionListener {

    private JTextField fileField, keyField;
    private JButton browseBtn, encryptBtn, backBtn;
    private String username;

    public EncryptFile(String username) {
        this.username = username;

        setTitle("Encrypt File - " + username);
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));
        setResizable(false);

        JLabel heading = new JLabel("File Encryption", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(heading, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10,10,10,10);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel fileLabel = new JLabel("Select File:");
        c.gridx = 0; c.gridy = 0;
        panel.add(fileLabel, c);

        fileField = new JTextField();
        c.gridx = 1; c.gridy = 0;
        panel.add(fileField, c);

        browseBtn = new JButton("Browse");
        c.gridx = 2; c.gridy = 0;
        panel.add(browseBtn, c);

        JLabel keyLabel = new JLabel("Enter Password:");
        c.gridx = 0; c.gridy = 1;
        panel.add(keyLabel, c);

        keyField = new JTextField();
        c.gridx = 1; c.gridy = 1; c.gridwidth = 2;
        panel.add(keyField, c);

        encryptBtn = new JButton("Encrypt");
        backBtn = new JButton("Back");

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(encryptBtn);
        btnPanel.add(backBtn);

        add(panel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        browseBtn.addActionListener(this);
        encryptBtn.addActionListener(this);
        backBtn.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == browseBtn) {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                fileField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        } 
        else if (e.getSource() == encryptBtn) {
            String filePath = fileField.getText().trim();
            String key = keyField.getText().trim();

            if (filePath.isEmpty() || key.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select file and enter password!");
                return;
            }

            try {
                File inputFile = new File(filePath);
                if (!inputFile.exists() || !inputFile.isFile()) {
                    JOptionPane.showMessageDialog(this, "Selected file does not exist!");
                    return;
                }

                File encryptedFile = new File(inputFile.getParent(), "encrypted_" + inputFile.getName());
                if (encryptedFile.exists()) {
                    int choice = JOptionPane.showConfirmDialog(this,
                            encryptedFile.getName() + " already exists. Overwrite?",
                            "Confirm Overwrite", JOptionPane.YES_NO_OPTION);
                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                encryptFile(key, inputFile, encryptedFile);

                JOptionPane.showMessageDialog(this, "File encrypted successfully!\nSaved as: " + encryptedFile.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } 
        else if (e.getSource() == backBtn) {
            dispose();
            new UserHome(username).setVisible(true);
        }
    }

    // Derives a 128-bit AES key from any-length password using SHA-256.
    private static SecretKeySpec deriveKey(String password) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] fullHash = sha.digest(password.getBytes("UTF-8"));
        byte[] keyBytes = new byte[16]; // AES-128
        System.arraycopy(fullHash, 0, keyBytes, 0, 16);
        return new SecretKeySpec(keyBytes, "AES");
    }

    private static void encryptFile(String key, File inputFile, File outputFile) throws Exception {
        SecretKeySpec secretKey = deriveKey(key);

        // Generate a random IV for every encryption so identical files don't
        // produce identical ciphertext (ECB mode would leak this pattern).
        byte[] ivBytes = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(ivBytes);
        IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);

        try (FileInputStream fis = new FileInputStream(inputFile);
             FileOutputStream fos = new FileOutputStream(outputFile)) {

            // Store the IV at the start of the file; it's needed to decrypt later.
            fos.write(ivBytes);

            try (CipherOutputStream cos = new CipherOutputStream(fos, cipher)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    cos.write(buffer, 0, bytesRead);
                }
            }
        }
    }
}
