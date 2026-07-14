import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.security.MessageDigest;
import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;

public class DecryptFile extends JFrame implements ActionListener {

    private JTextField fileField, keyField;
    private JButton browseBtn, decryptBtn, backBtn;
    private String username;

    public DecryptFile(String username) {
        this.username = username;

        setTitle("Decrypt File - " + username);
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));
        setResizable(false);

        JLabel heading = new JLabel("File Decryption", SwingConstants.CENTER);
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

        decryptBtn = new JButton("Decrypt");
        backBtn = new JButton("Back");

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(decryptBtn);
        btnPanel.add(backBtn);

        add(panel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        browseBtn.addActionListener(this);
        decryptBtn.addActionListener(this);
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
        else if (e.getSource() == decryptBtn) {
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

                File decryptedFile = new File(inputFile.getParent(), "decrypted_" + inputFile.getName());
                if (decryptedFile.exists()) {
                    int choice = JOptionPane.showConfirmDialog(this,
                            decryptedFile.getName() + " already exists. Overwrite?",
                            "Confirm Overwrite", JOptionPane.YES_NO_OPTION);
                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                decryptFile(key, inputFile, decryptedFile);

                JOptionPane.showMessageDialog(this, "File decrypted successfully!\nSaved as: " + decryptedFile.getAbsolutePath());
            } catch (javax.crypto.BadPaddingException bpe) {
                JOptionPane.showMessageDialog(this, "Decryption failed: wrong password or corrupted file.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } 
        else if (e.getSource() == backBtn) {
            dispose();
            new UserHome(username).setVisible(true);
        }
    }

    // Derives the same 128-bit AES key from the password using SHA-256
    // (must match EncryptFile's derivation exactly).
    private static SecretKeySpec deriveKey(String password) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] fullHash = sha.digest(password.getBytes("UTF-8"));
        byte[] keyBytes = new byte[16];
        System.arraycopy(fullHash, 0, keyBytes, 0, 16);
        return new SecretKeySpec(keyBytes, "AES");
    }

    private static void decryptFile(String key, File inputFile, File outputFile) throws Exception {
        SecretKeySpec secretKey = deriveKey(key);

        try (FileInputStream fis = new FileInputStream(inputFile);
             FileOutputStream fos = new FileOutputStream(outputFile)) {

            // The first 16 bytes of the file are the IV written during encryption.
            byte[] ivBytes = new byte[16];
            int read = fis.read(ivBytes);
            if (read != 16) {
                throw new IOException("File is too short or not a valid encrypted file.");
            }
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);

            try (CipherInputStream cis = new CipherInputStream(fis, cipher)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = cis.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }
        }
    }
}
