# File Encryption & Decryption Tool (Java Swing)

A desktop GUI application built in **Java** that lets registered users encrypt and decrypt files using **AES encryption**. Built as a semester project to apply core Java, OOP, GUI (Swing), and cryptography (`javax.crypto`) concepts in a single working application.

## Features

- **User Registration & Login** — create an account and log in before accessing the tool
- **Passwords are hashed (SHA-256)** — never stored in plain text
- **AES File Encryption** — encrypt any file (text, image, pdf, etc.) using a password
- **AES File Decryption** — decrypt a previously encrypted file with the correct password
- **AES/CBC mode with random IV** — every encryption produces different ciphertext, even for the same file and password (avoids the pattern-leakage weakness of plain AES/ECB)
- Simple, clean Swing UI with Login → Home → Encrypt/Decrypt screens
- File picker (`JFileChooser`) so users don't need to type file paths manually
- Overwrite confirmation before replacing an existing output file
- Friendly error messages (e.g. wrong password vs. missing file)

## Tech Stack

- **Java** (JDK 21, but compatible with Java 8+)
- **Swing** for the GUI (`JFrame`, `JPanel`, `GridBagLayout`, etc.)
- **javax.crypto** for AES encryption/decryption (`Cipher`, `CipherInputStream`, `CipherOutputStream`)
- **java.security.MessageDigest** for SHA-256 password hashing

## Project Structure

```
File E&D/
├── Main.java          # Entry point — welcome screen with Login/Register options
├── Register.java       # User registration screen + password hashing + in-memory user store
├── Login.java           # User login screen
├── UserHome.java     # Dashboard after login — choose Encrypt or Decrypt
├── EncryptFile.java    # File picker + password input + AES encryption logic
├── DecryptFile.java    # File picker + password input + AES decryption logic
└── README.md
```

## How It Works

1. **Register** with a username and password (password is hashed with SHA-256 before storing).
2. **Login** with the same credentials.
3. From the **Home** screen, choose **Encrypt File** or **Decrypt File**.
4. Browse and select a file, enter a password, and click Encrypt/Decrypt.
5. The output file is saved in the same folder as `encrypted_<filename>` or `decrypted_<filename>`.

Internally, a 128-bit AES key is derived from the password using SHA-256, and each file is encrypted with `AES/CBC/PKCS5Padding` using a freshly generated random IV, which is stored as the first 16 bytes of the output file so it can be read back during decryption.

## How to Run

```bash
# Compile
javac *.java

# Run
java Main
```

Requires JDK 8 or above.

## Known Limitations

- User accounts are stored **in memory only** — they are lost when the application is closed/restarted (no database or file-based persistence). This was intentionally kept out of scope for this version of the project.
- Single AES key derivation scheme — no per-user salt, so this is a learning/demo implementation rather than a production-grade credential store.

## Possible Future Improvements

- Persist user accounts to a file or database (e.g. SQLite) so accounts survive restarts
- Add salted password hashing (e.g. PBKDF2/bcrypt) instead of a single SHA-256 pass
- Support drag-and-drop file selection
- Add a progress bar for encrypting/decrypting large files
- Switch to AES/GCM for authenticated encryption (detects tampering, not just corruption)

## Author

Built by Akshat jain as a semester project for a Java Programming course.
