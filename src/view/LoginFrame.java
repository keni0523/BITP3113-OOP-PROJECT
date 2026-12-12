package view;

import controller.UserController;
import model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginFrame extends JFrame {
    private UserController userController;
    private CardLayout cardLayout;
    private JPanel rightCardContainer;

    // Login fields
    private JTextField txtLoginUser;
    private JPasswordField txtLoginPass;

    // Register fields
    private JTextField txtRegUser;
    private JPasswordField txtRegPass;
    private JTextField txtRegHousehold;

    public LoginFrame() {
        userController = new UserController();

        setTitle("Electricity & Appliance Wattage Estimator");
        setSize(620, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        add(createLeftSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        rightCardContainer = new JPanel(cardLayout);
        rightCardContainer.add(createLoginCard(), "LOGIN");
        rightCardContainer.add(createRegisterCard(), "REGISTER");

        add(rightCardContainer, BorderLayout.CENTER);
    }

    // --- LEFT PANEL: CENTERED ICON & TITLE ONLY ---
    private JPanel createLeftSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 380));
        sidebar.setBackground(new Color(18, 82, 94)); // Deep slate teal
        sidebar.setBorder(new EmptyBorder(20, 20, 20, 20));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel lblIcon = new JLabel("⚡", SwingConstants.CENTER);
        lblIcon.setFont(new Font("SansSerif", Font.PLAIN, 36));
        lblIcon.setForeground(new Color(130, 224, 210));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblLine1 = new JLabel("Wattage & Bill", SwingConstants.CENTER);
        lblLine1.setFont(new Font("SansSerif", Font.BOLD, 21));
        lblLine1.setForeground(Color.WHITE);
        lblLine1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblLine2 = new JLabel("Estimator", SwingConstants.CENTER);
        lblLine2.setFont(new Font("SansSerif", Font.BOLD, 21));
        lblLine2.setForeground(Color.WHITE);
        lblLine2.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(lblIcon);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        sidebar.add(lblLine1);
        sidebar.add(Box.createRigidArea(new Dimension(0, 2)));
        sidebar.add(lblLine2);
        sidebar.add(Box.createVerticalGlue());

        return sidebar;
    }

    // --- RIGHT CARD 1: SIGN IN ---
    private JPanel createLoginCard() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(32, 35, 24, 35));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel lblHeading = new JLabel("Welcome Back");
        lblHeading.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblHeading.setForeground(new Color(30, 35, 45));
        lblHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Sign in to your household account");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(Color.GRAY);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtLoginUser = styleTextField();
        txtLoginPass = stylePasswordField();

        JCheckBox chkShow = new JCheckBox("Show password");
        chkShow.setBackground(Color.WHITE);
        chkShow.setFont(new Font("SansSerif", Font.PLAIN, 11));
        chkShow.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkShow.addActionListener(e ->
            txtLoginPass.setEchoChar(chkShow.isSelected() ? (char) 0 : '•')
        );

        JButton btnLogin = styleButton("Sign In", new Color(18, 82, 94));
        btnLogin.addActionListener(e -> handleLogin());

        JPanel switchPanel = createCenteredSwitchLink("No account yet? Create one", "REGISTER");

        panel.add(lblHeading);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(lblSub);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(createFieldLabel("Username"));
        panel.add(txtLoginUser);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));
        panel.add(createFieldLabel("Password"));
        panel.add(txtLoginPass);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(chkShow);
        panel.add(Box.createRigidArea(new Dimension(0, 16)));
        panel.add(btnLogin);
        panel.add(Box.createVerticalGlue());
        panel.add(switchPanel);

        return panel;
    }

    // --- RIGHT CARD 2: REGISTER ---
    private JPanel createRegisterCard() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(24, 35, 20, 35));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel lblHeading = new JLabel("Create Account");
        lblHeading.setFont(new Font("SansSerif", Font.BOLD, 21));
        lblHeading.setForeground(new Color(30, 35, 45));
        lblHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtRegUser = styleTextField();
        txtRegPass = stylePasswordField();
        txtRegHousehold = styleTextField();

        JCheckBox chkShow = new JCheckBox("Show password (8+ chars & 1 symbol)");
        chkShow.setBackground(Color.WHITE);
        chkShow.setFont(new Font("SansSerif", Font.PLAIN, 11));
        chkShow.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkShow.addActionListener(e ->
            txtRegPass.setEchoChar(chkShow.isSelected() ? (char) 0 : '•')
        );

        JButton btnRegister = styleButton("Register Household", new Color(28, 130, 95));
        btnRegister.addActionListener(e -> handleRegister());

        JPanel switchPanel = createCenteredSwitchLink("Already registered? Back to Sign In", "LOGIN");

        panel.add(lblHeading);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));
        panel.add(createFieldLabel("Username"));
        panel.add(txtRegUser);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(createFieldLabel("Password"));
        panel.add(txtRegPass);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(chkShow);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(createFieldLabel("Household Name (e.g. Unit A-12)"));
        panel.add(txtRegHousehold);
        panel.add(Box.createRigidArea(new Dimension(0, 14)));
        panel.add(btnRegister);
        panel.add(Box.createVerticalGlue());
        panel.add(switchPanel);

        return panel;
    }

    // --- UI STYLING HELPERS ---
    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(new Color(60, 65, 75));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField styleTextField() {
        JTextField tf = new JTextField();
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    private JPasswordField stylePasswordField() {
        JPasswordField pf = new JPasswordField();
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        pf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return pf;
    }

    private JButton styleButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private JPanel createCenteredSwitchLink(String text, String targetCard) {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        wrapper.setBackground(Color.WHITE);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel link = new JLabel("<html><u>" + text + "</u></html>");
        link.setFont(new Font("SansSerif", Font.PLAIN, 12));
        link.setForeground(new Color(18, 82, 94));
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(rightCardContainer, targetCard);
            }
        });

        wrapper.add(link);
        return wrapper;
    }

    // --- DATABASE ACTIONS ---
    private void handleLogin() {
        String username = txtLoginUser.getText().trim();
        String password = new String(txtLoginPass.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = userController.login(username, password);
        if (user != null) {
            JOptionPane.showMessageDialog(this, "Welcome, " + user.getUsername() + "!");
            // Uncomment once Member 2 finishes ApplianceManagerFrame:
            // new ApplianceManagerFrame(user.getUserId()).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        String username = txtRegUser.getText().trim();
        String password = new String(txtRegPass.getPassword()).trim();
        String household = txtRegHousehold.getText().trim();

        if (username.isEmpty() || password.isEmpty() || household.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields to register.", "Missing Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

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
            JOptionPane.showMessageDialog(this, "Account registered! Please sign in.");
            txtRegUser.setText("");
            txtRegPass.setText("");
            txtRegHousehold.setText("");
            cardLayout.show(rightCardContainer, "LOGIN");
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed (username may already exist).", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}