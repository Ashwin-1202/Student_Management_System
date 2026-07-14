package com.sms.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import com.sms.controller.LoginController;
import com.sms.model.User;
import com.sms.utils.UITheme;

/**
 * Login screen — modern split-panel design.
 */
public class LoginFrame extends JFrame {

    private final LoginController controller = new LoginController();

    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox      chkRemember;
    private JCheckBox      chkShow;
    private JButton        btnLogin;
    private JLabel         lblStatus;

    public LoginFrame() {
        setTitle("Student Management System — Login");
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 900, 560, 20, 20));

        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.SIDEBAR_BG);
        setContentPane(root);

        // ── Left branding panel ───────────────────────────────────────────────
        JPanel left = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, UITheme.PRIMARY,
                    0, getHeight(), new Color(15, 23, 42));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        left.setLayout(new GridBagLayout());
        left.setPreferredSize(new Dimension(380, 560));

        JPanel brandContent = new JPanel();
        brandContent.setLayout(new BoxLayout(brandContent, BoxLayout.Y_AXIS));
        brandContent.setOpaque(false);

        JLabel icon = new JLabel("🎓", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("SMS Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("<html><center>Student Management System<br>Academic Excellence Platform</center></html>");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(new Color(148, 163, 184));
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setHorizontalAlignment(SwingConstants.CENTER);

        brandContent.add(icon);
        brandContent.add(Box.createVerticalStrut(12));
        brandContent.add(title);
        brandContent.add(Box.createVerticalStrut(8));
        brandContent.add(sub);

        left.add(brandContent);

        // ── Right login panel ─────────────────────────────────────────────────
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(new EmptyBorder(40, 50, 40, 50));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setMaximumSize(new Dimension(360, Integer.MAX_VALUE));

        // Close button (top right)
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topRow.setOpaque(false);
        JButton btnClose = new JButton("✕");
        btnClose.setFont(UITheme.FONT_BODY);
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setForeground(UITheme.TEXT_MUTED);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> System.exit(0));
        topRow.add(btnClose);

        JLabel hdr = new JLabel("Welcome Back!");
        hdr.setFont(UITheme.FONT_TITLE);
        hdr.setForeground(UITheme.TEXT_PRIMARY);
        hdr.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub2 = new JLabel("Sign in to your administrator account");
        sub2.setFont(UITheme.FONT_BODY);
        sub2.setForeground(UITheme.TEXT_MUTED);
        sub2.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UITheme.FONT_LABEL);
        lblUser.setForeground(UITheme.TEXT_PRIMARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = UITheme.styledField(20);
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUsername.setText("admin");

        // Password
        JLabel lblPwd = new JLabel("Password");
        lblPwd.setFont(UITheme.FONT_LABEL);
        lblPwd.setForeground(UITheme.TEXT_PRIMARY);
        lblPwd.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pwdRow = new JPanel(new BorderLayout());
        pwdRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        pwdRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        pwdRow.setOpaque(false);

        txtPassword = new JPasswordField();
        txtPassword.setFont(UITheme.FONT_BODY);
        txtPassword.setBackground(UITheme.FIELD_BG);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        txtPassword.setText("Admin@123");

        chkShow = new JCheckBox("👁");
        chkShow.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        chkShow.setOpaque(false);
        chkShow.setBorderPainted(false);
        chkShow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chkShow.addActionListener(e -> txtPassword.setEchoChar(
            chkShow.isSelected() ? (char) 0 : '●'));

        pwdRow.add(txtPassword, BorderLayout.CENTER);
        pwdRow.add(chkShow,     BorderLayout.EAST);

        // Remember / Forgot row
        JPanel optRow = new JPanel(new BorderLayout());
        optRow.setOpaque(false);
        optRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        optRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        chkRemember = new JCheckBox("Remember me");
        chkRemember.setFont(UITheme.FONT_SMALL);
        chkRemember.setOpaque(false);

        JLabel forgot = new JLabel("<html><u>Forgot password?</u></html>");
        forgot.setFont(UITheme.FONT_SMALL);
        forgot.setForeground(UITheme.PRIMARY);
        forgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        optRow.add(chkRemember, BorderLayout.WEST);
        optRow.add(forgot,      BorderLayout.EAST);

        // Status label
        lblStatus = new JLabel(" ");
        lblStatus.setFont(UITheme.FONT_SMALL);
        lblStatus.setForeground(UITheme.DANGER);
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Login button
        btnLogin = UITheme.primaryButton("Sign In →");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Reset button
        JButton btnReset = UITheme.secondaryButton("Reset");
        btnReset.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnReset.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Default credentials hint
        JLabel hint = new JLabel("Done by Ashwin V.");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(hdr);
        form.add(Box.createVerticalStrut(4));
        form.add(sub2);
        form.add(Box.createVerticalStrut(24));
        form.add(lblUser);
        form.add(Box.createVerticalStrut(4));
        form.add(txtUsername);
        form.add(Box.createVerticalStrut(14));
        form.add(lblPwd);
        form.add(Box.createVerticalStrut(4));
        form.add(pwdRow);
        form.add(Box.createVerticalStrut(8));
        form.add(optRow);
        form.add(Box.createVerticalStrut(6));
        form.add(lblStatus);
        form.add(Box.createVerticalStrut(16));
        form.add(btnLogin);
        form.add(Box.createVerticalStrut(10));
        form.add(btnReset);
        form.add(Box.createVerticalStrut(16));
        form.add(hint);

        right.add(form);

        root.add(left,  BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);

        // ── Drag to move (undecorated window) ─────────────────────────────────
        Point[] dragOrigin = {new Point()};
        left.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { dragOrigin[0] = e.getPoint(); }
        });
        left.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point loc = getLocation();
                setLocation(loc.x + e.getX() - dragOrigin[0].x,
                            loc.y + e.getY() - dragOrigin[0].y);
            }
        });

        // ── Action listeners ──────────────────────────────────────────────────
        btnLogin.addActionListener(e -> doLogin());
        btnReset.addActionListener(e -> { txtUsername.setText(""); txtPassword.setText(""); lblStatus.setText(" "); });

        // Enter key triggers login
        KeyAdapter enter = new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin(); }
        };
        txtUsername.addKeyListener(enter);
        txtPassword.addKeyListener(enter);
    }

    private void doLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            lblStatus.setText("Please enter username and password.");
            return;
        }

        lblStatus.setText("Authenticating…");
        lblStatus.setForeground(UITheme.INFO);
        btnLogin.setEnabled(false);

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override protected User doInBackground() {
                return controller.login(user, pass);
            }
            @Override protected void done() {
                try {
                    User u = get();
                    if (u != null) {
                        lblStatus.setText("Login successful!");
                        lblStatus.setForeground(UITheme.ACCENT);
                        Timer timer = new Timer(500, ev -> {
                            dispose();
                            new DashboardFrame(u).setVisible(true);
                        });
                        timer.setRepeats(false);
                        timer.start();
                    } else {
                        lblStatus.setText("Invalid username or password.");
                        lblStatus.setForeground(UITheme.DANGER);
                        txtPassword.setText("");
                        btnLogin.setEnabled(true);
                    }
                } catch (Exception ex) {
                    lblStatus.setText("Error: " + ex.getMessage());
                    lblStatus.setForeground(UITheme.DANGER);
                    btnLogin.setEnabled(true);
                }
            }
        };
        worker.execute();
    }
}
