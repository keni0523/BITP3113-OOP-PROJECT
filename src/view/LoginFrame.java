package view;

import controller.UserController;
import model.User;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtHousehold;
    private UserController userController;

    public LoginFrame() {
        userController = new UserController();

        setTitle("Electricity & Appliance Wattage Estimator - Login");
        setSize(400, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 2, 10, 10));

        add(new JLabel("  Username:"));
        txtUsername = new JTextField();
        add(txtUsername);

        add(new JLabel("  Password:"));
        txtPassword = new JPasswordField();
        add(txtPassword);

        add(new JLabel("  Household (Register only):"));
        txtHousehold = new JTextField();
        add(txtHousehold);

        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register");
        add(btnLogin);
        add(btnRegister);

        btnLogin.addActionListener(e -> handleLogin());
        btnRegister.addActionListener(e -> handleRegister());
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        User user = userController.login(username, password);
        if (user != null) {
        	JOptionPane.showMessageDialog(this, "Welcome, " + user.getUsername() + " (" + user.getUserId() + ")!");
            // Uncomment the line below once Member 2 finishes ApplianceManagerFrame:
            // new ApplianceManagerFrame(user.getUserId()).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String household = txtHousehold.getText().trim();

        if (username.isEmpty() || password.isEmpty() || household.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill in Username, Password, and Household Name to register.");
            return;
        }

        // Enforce at least 8 characters and at least 1 symbol
        String passwordPattern = "^(?=.*[^a-zA-Z0-9\\s]).{8,}$";
        if (!password.matches(passwordPattern)) {
            JOptionPane.showMessageDialog(
                this,
                "Password must be at least 8 characters long and include at least one symbol (e.g., @, #, $, !).",
                "Weak Password",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (userController.register(username, password, household)) {
            JOptionPane.showMessageDialog(this, "Account registered! You can now log in.");
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed (username may already exist).", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}