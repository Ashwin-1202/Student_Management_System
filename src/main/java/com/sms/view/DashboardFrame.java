package com.sms.view;

import com.sms.controller.StudentController;
import com.sms.dao.DatabaseConnection;
import com.sms.model.User;
import com.sms.utils.SessionManager;
import com.sms.utils.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Main application window.
 * Sidebar navigation + content area.
 */
public class DashboardFrame extends JFrame {

    private final User currentUser;
    private final StudentController studentCtrl = new StudentController();

    private JPanel  contentArea;
    private JLabel  lblDateTime;
    private JButton activeSideBtn;

    public DashboardFrame(User user) {
        this.currentUser = user;

        setTitle("Student Management System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1100, 650));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { confirmExit(); }
        });

        buildUI();
        startClock();
    }

    // ── Build layout ──────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG);
        setContentPane(root);

        root.add(buildSidebar(),  BorderLayout.WEST);
        root.add(buildTopBar(),   BorderLayout.NORTH);
        root.add(buildContent(),  BorderLayout.CENTER);
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(230, 0));

        // Logo area
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoPanel.setBackground(UITheme.SIDEBAR_BG);
        logoPanel.setBorder(new EmptyBorder(20, 10, 10, 10));

        JLabel logo = new JLabel("🎓 SMS Portal");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Color.WHITE);
        logoPanel.add(logo);
        sidebar.add(logoPanel);

        // Divider
        sidebar.add(divider());

        // Nav items
        addNavGroup(sidebar, "MAIN");
        activeSideBtn = addNavBtn(sidebar, "🏠", "Dashboard",   () -> showDashboard());
        addNavBtn(sidebar, "👥", "Students",    () -> showPanel(new StudentPanel()));
        addNavBtn(sidebar, "📅", "Attendance",  () -> showPanel(new AttendancePanel()));
        addNavBtn(sidebar, "📊", "Marks",       () -> showPanel(new MarksPanel()));

        addNavGroup(sidebar, "ADMINISTRATION");
        addNavBtn(sidebar, "🏛",  "Departments", () -> showPanel(new DepartmentPanel()));
        addNavBtn(sidebar, "📚", "Courses",     () -> showPanel(new CoursePanel()));
        addNavBtn(sidebar, "👤", "Faculty",     () -> showPanel(new FacultyPanel()));
        addNavBtn(sidebar, "💰", "Fees",        () -> showPanel(new FeesPanel()));

        addNavGroup(sidebar, "REPORTS");
        addNavBtn(sidebar, "📄", "Reports",     () -> showPanel(new ReportsPanel()));
        addNavBtn(sidebar, "🔔", "Notifications",() -> showPanel(new NotificationsPanel()));

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(divider());

        // Logout
        JButton btnLogout = addNavBtn(sidebar, "🚪", "Logout", this::doLogout);

        return sidebar;
    }

    private JComponent divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(30, 41, 59));
        sep.setBackground(UITheme.SIDEBAR_BG);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    private void addNavGroup(JPanel parent, String title) {
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(new Color(71, 85, 105));
        lbl.setBorder(new EmptyBorder(14, 16, 4, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(lbl);
    }

    private JButton addNavBtn(JPanel parent, String icon, String label, Runnable action) {
        JButton btn = new JButton(icon + "  " + label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (this == activeSideBtn) {
                    g2.setColor(UITheme.SIDEBAR_ACTIVE);
                    g2.fillRoundRect(4, 2, getWidth()-8, getHeight()-4, 6, 6);
                } else if (getModel().isRollover()) {
                    g2.setColor(UITheme.SIDEBAR_HOVER);
                    g2.fillRoundRect(4, 2, getWidth()-8, getHeight()-4, 6, 6);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(UITheme.SIDEBAR_TEXT);
        btn.setBackground(UITheme.SIDEBAR_BG);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            activeSideBtn = btn;
            parent.repaint();
            action.run();
        });

        parent.add(btn);
        return btn;
    }

    // ── Top bar ───────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
            new EmptyBorder(10, 20, 10, 20)
        ));
        bar.setPreferredSize(new Dimension(0, 60));

        JLabel title = new JLabel("Student Management System");
        title.setFont(UITheme.FONT_SUBTITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);

        lblDateTime = new JLabel();
        lblDateTime.setFont(UITheme.FONT_SMALL);
        lblDateTime.setForeground(UITheme.TEXT_MUTED);

        JLabel user = new JLabel("👤 " + currentUser.getFullName() + "  (" + currentUser.getRole() + ")");
        user.setFont(UITheme.FONT_BODY);
        user.setForeground(UITheme.TEXT_PRIMARY);

        right.add(lblDateTime);
        right.add(new JSeparator(SwingConstants.VERTICAL));
        right.add(user);

        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Content area ──────────────────────────────────────────────────────────
    private JPanel buildContent() {
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UITheme.BG);
        showDashboard();
        return contentArea;
    }

    private void showPanel(JPanel panel) {
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ── Dashboard home panel ──────────────────────────────────────────────────
    private void showDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Heading
        JLabel hdr = new JLabel("Dashboard Overview");
        hdr.setFont(UITheme.FONT_TITLE);
        hdr.setForeground(UITheme.TEXT_PRIMARY);
        hdr.setBorder(new EmptyBorder(0, 0, 20, 0));

        // Stats row
        JPanel stats = new JPanel(new GridLayout(1, 6, 14, 0));
        stats.setOpaque(false);

        stats.add(UITheme.statsCard("Total Students",  String.valueOf(studentCtrl.getTotalStudents()),  UITheme.PRIMARY));
        stats.add(UITheme.statsCard("Male",            String.valueOf(studentCtrl.getMaleStudents()),   UITheme.INFO));
        stats.add(UITheme.statsCard("Female",          String.valueOf(studentCtrl.getFemaleStudents()), new Color(236, 72, 153)));
        stats.add(UITheme.statsCard("Departments",     String.valueOf(getDeptCount()),                  UITheme.ACCENT));
        stats.add(UITheme.statsCard("Courses",         String.valueOf(getCourseCount()),                UITheme.WARNING));
        stats.add(UITheme.statsCard("Faculty",         String.valueOf(getFacultyCount()),               new Color(139, 92, 246)));

        // Recent students table
        JPanel tableCard = buildRecentStudentsCard();

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);
        center.add(stats,     BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);

        panel.add(hdr,    BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);

        showPanel(panel);
    }

    private JPanel buildRecentStudentsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel title = new JLabel("Recently Added Students");
        title.setFont(UITheme.FONT_SUBTITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        String[] cols = {"Student ID", "Name", "Department", "Course", "Semester", "Phone", "Admission Date"};
        Object[][] data = getRecentStudentsData();

        JTable table = new JTable(data, cols);
        UITheme.styleTable(table);
        table.setEnabled(false);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(title,  BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ── DB helpers ────────────────────────────────────────────────────────────
    private Object[][] getRecentStudentsData() {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("""
                 SELECT s.student_id,
                        CONCAT(s.first_name,' ',s.last_name) AS name,
                        d.department_name, co.course_name,
                        s.semester, s.phone, s.admission_date
                 FROM students s
                 LEFT JOIN departments d  ON s.department_id = d.department_id
                 LEFT JOIN courses     co ON s.course_id     = co.course_id
                 WHERE s.is_active = 1
                 ORDER BY s.created_at DESC LIMIT 10
                 """)) {
            java.util.List<Object[]> rows = new java.util.ArrayList<>();
            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("department_name"),
                    rs.getString("course_name"),
                    rs.getInt   ("semester"),
                    rs.getString("phone"),
                    rs.getDate  ("admission_date")
                });
            }
            return rows.toArray(new Object[0][]);
        } catch (SQLException e) { return new Object[0][]; }
    }

    private int getDeptCount() {
        return dbCount("SELECT COUNT(*) FROM departments");
    }
    private int getCourseCount() {
        return dbCount("SELECT COUNT(*) FROM courses");
    }
    private int getFacultyCount() {
        return dbCount("SELECT COUNT(*) FROM faculty WHERE is_active=1");
    }
    private int dbCount(String sql) {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { /* ignore */ }
        return 0;
    }

    // ── Clock ─────────────────────────────────────────────────────────────────
    private void startClock() {
        SimpleDateFormat fmt = new SimpleDateFormat("EEE, dd MMM yyyy  |  HH:mm:ss");
        Timer t = new Timer(1000, e -> lblDateTime.setText(fmt.format(new Date())));
        t.start();
        lblDateTime.setText(fmt.format(new Date()));
    }

    // ── Logout / Exit ─────────────────────────────────────────────────────────
    private void doLogout() {
        if (JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            SessionManager.getInstance().logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private void confirmExit() {
        if (JOptionPane.showConfirmDialog(this,
                "Exit the application?", "Exit",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            SessionManager.getInstance().logout();
            DatabaseConnection.closeConnection();
            System.exit(0);
        }
    }
}
