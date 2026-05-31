package com.sms.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.sms.dao.DatabaseConnection;
import com.sms.utils.UITheme;
import com.sms.utils.ValidationUtil;

/**
 * Attendance management panel.
 * Allows marking daily attendance and viewing monthly reports.
 */
public class AttendancePanel extends JPanel {

    private JComboBox<String> cmbDept, cmbCourse, cmbSemester, cmbSubject, cmbStatus;
    private JTextField        txtDate;
    private JTable            table;
    private DefaultTableModel tableModel;
    private JLabel            lblSummary;

    public AttendancePanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        add(buildFooter(),  BorderLayout.SOUTH);

        loadStudentsForAttendance();
    }

    // ── Header controls ───────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel card = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));

        card.add(label("Date:"));
        txtDate = UITheme.styledField(10);
        txtDate.setText(
    new SimpleDateFormat("yyyy-MM-dd")
        .format(new java.util.Date())
);
        card.add(txtDate);

        card.add(label("Department:"));
        cmbDept = new JComboBox<>();
        cmbDept.setFont(UITheme.FONT_BODY);
        loadDepts();
        card.add(cmbDept);

        card.add(label("Course:"));
        cmbCourse = new JComboBox<>();
        cmbCourse.setFont(UITheme.FONT_BODY);
        cmbDept.addActionListener(e -> loadCourses());
        card.add(cmbCourse);

        card.add(label("Semester:"));
        cmbSemester = new JComboBox<>(new String[]{"All","1","2","3","4","5","6","7","8"});
        cmbSemester.setFont(UITheme.FONT_BODY);
        card.add(cmbSemester);

        card.add(label("Subject:"));
        cmbSubject = new JComboBox<>(new String[]{"All Subjects","Mathematics","Physics",
                "Chemistry","English","Computer Science","Electronics","Mechanics","Economics"});
        cmbSubject.setFont(UITheme.FONT_BODY);
        card.add(cmbSubject);

        JButton btnLoad = UITheme.primaryButton("📋 Load Students");
        btnLoad.addActionListener(e -> loadStudentsForAttendance());
        card.add(btnLoad);

        JButton btnReport = UITheme.secondaryButton("📊 Monthly Report");
        btnReport.addActionListener(e -> showMonthlyReport());
        card.add(btnReport);

        return card;
    }

    // ── Table ─────────────────────────────────────────────────────────────────
    private JPanel buildContent() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel title = new JLabel("Mark Attendance");
        title.setFont(UITheme.FONT_SUBTITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        String[] cols = {"#", "Student ID", "Name", "Department", "Course", "Semester", "Status", "Remarks"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int col) { return col == 6 || col == 7; }
            public Class<?> getColumnClass(int col) {
                return (col == 6) ? String.class : Object.class;
            }
        };

        table = new JTable(tableModel);
        UITheme.styleTable(table);

        // Status column — dropdown
        JComboBox<String> statusEditor = new JComboBox<>(new String[]{"Present","Absent","Late","Leave"});
        table.getColumnModel().getColumn(6).setCellEditor(new DefaultCellEditor(statusEditor));

        // Color-code status
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(CENTER);
                if ("Present".equals(val)) { setForeground(UITheme.ACCENT);  setFont(UITheme.FONT_LABEL); }
                else if ("Absent".equals(val)) { setForeground(UITheme.DANGER);  setFont(UITheme.FONT_LABEL); }
                else if ("Late".equals(val))   { setForeground(UITheme.WARNING); setFont(UITheme.FONT_LABEL); }
                else if ("Leave".equals(val))  { setForeground(UITheme.INFO);    setFont(UITheme.FONT_LABEL); }
                else setForeground(UITheme.TEXT_PRIMARY);
                return this;
            }
        });

        int[] widths = {40, 110, 160, 140, 120, 70, 90, 160};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        // Quick mark all buttons
        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        quickBtns.setOpaque(false);
        quickBtns.add(new JLabel("Mark All:"));
        for (String status : new String[]{"Present","Absent","Late","Leave"}) {
            JButton b = UITheme.secondaryButton(status);
            b.addActionListener(e -> markAll(status));
            quickBtns.add(b);
        }

        card.add(title,     BorderLayout.NORTH);
        card.add(quickBtns, BorderLayout.BEFORE_FIRST_LINE);
        card.add(scroll,    BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        lblSummary = new JLabel(" ");
        lblSummary.setFont(UITheme.FONT_BODY);
        lblSummary.setForeground(UITheme.TEXT_MUTED);

        JButton btnSave = UITheme.primaryButton("💾 Save Attendance");
        btnSave.addActionListener(e -> saveAttendance());

        footer.add(lblSummary, BorderLayout.WEST);
        footer.add(btnSave,    BorderLayout.EAST);
        return footer;
    }

    // ── Data loading ──────────────────────────────────────────────────────────
    private void loadDepts() {
        cmbDept.removeAllItems();
        cmbDept.addItem("All Departments");
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT department_id, department_name FROM departments ORDER BY department_name")) {
            while (rs.next()) cmbDept.addItem(rs.getInt(1) + "|" + rs.getString(2));
        } catch (SQLException ignored) {}
    }

    private void loadCourses() {
        cmbCourse.removeAllItems();
        cmbCourse.addItem("All Courses");
        Object sel = cmbDept.getSelectedItem();
        if (sel == null || !sel.toString().contains("|")) return;
        int deptId = Integer.parseInt(sel.toString().split("\\|")[0]);
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT course_id, course_name FROM courses WHERE department_id=?")) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) cmbCourse.addItem(rs.getInt(1) + "|" + rs.getString(2));
            }
        } catch (SQLException ignored) {}
    }

    private void loadStudentsForAttendance() {
        tableModel.setRowCount(0);
        StringBuilder sql = new StringBuilder("""
            SELECT s.student_id, CONCAT(s.first_name,' ',s.last_name) AS name,
                   d.department_name, c.course_name, s.semester,
                   COALESCE(a.status, 'Present') AS att_status, a.remarks
            FROM students s
            LEFT JOIN departments d ON s.department_id = d.department_id
            LEFT JOIN courses     c ON s.course_id     = c.course_id
            LEFT JOIN attendance  a ON s.student_id    = a.student_id
                                    AND a.date          = ?
                                    AND (a.subject = ? OR ? = 'All Subjects')
            WHERE s.is_active = 1
            """);

        java.util.List<Object> params = new ArrayList<>();
        params.add(txtDate.getText().trim());

        String subj = cmbSubject.getSelectedItem() == null ? "All Subjects" : cmbSubject.getSelectedItem().toString();
        params.add(subj);
        params.add(subj);

        Object deptSel = cmbDept.getSelectedItem();
        if (deptSel != null && deptSel.toString().contains("|")) {
            sql.append(" AND s.department_id = ?");
            params.add(Integer.parseInt(deptSel.toString().split("\\|")[0]));
        }

        String sem = cmbSemester.getSelectedItem() == null ? "All" : cmbSemester.getSelectedItem().toString();
        if (!"All".equals(sem)) {
            sql.append(" AND s.semester = ?");
            params.add(Integer.parseInt(sem));
        }

        sql.append(" ORDER BY s.first_name, s.last_name");

        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                int idx = 1;
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        idx++,
                        rs.getString("student_id"),
                        rs.getString("name"),
                        rs.getString("department_name"),
                        rs.getString("course_name"),
                        rs.getInt   ("semester"),
                        rs.getString("att_status"),
                        rs.getString("remarks")
                    });
                }
            }
        } catch (SQLException e) {
            ValidationUtil.showError(this, "Error loading students: " + e.getMessage());
        }
        updateSummary();
    }

    private void saveAttendance() {
        if (tableModel.getRowCount() == 0) {
            ValidationUtil.showError(this, "No students loaded.");
            return;
        }
        String dateStr = txtDate.getText().trim();
        String subject = cmbSubject.getSelectedItem() == null ? "" : cmbSubject.getSelectedItem().toString();

        int saved = 0, failed = 0;
        String sql = """
            INSERT INTO attendance (student_id, date, status, subject, marked_by)
            VALUES (?, ?, ?, ?, 1)
            ON DUPLICATE KEY UPDATE status = VALUES(status), remarks = VALUES(remarks)
            """;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String studentId = tableModel.getValueAt(i, 1).toString();
                String status    = tableModel.getValueAt(i, 6).toString();
                ps.setString(1, studentId);
                ps.setString(2, dateStr);
                ps.setString(3, status);
                ps.setString(4, subject);
                try { ps.executeUpdate(); saved++; }
                catch (SQLException ex) { failed++; }
            }
        } catch (SQLException e) {
            ValidationUtil.showError(this, "Database error: " + e.getMessage());
            return;
        }
        ValidationUtil.showSuccess(this, "Attendance saved!\n✅ Saved: " + saved + "   ❌ Failed: " + failed);
        updateSummary();
    }

    private void markAll(String status) {
        for (int i = 0; i < tableModel.getRowCount(); i++)
            tableModel.setValueAt(status, i, 6);
        updateSummary();
    }

    private void updateSummary() {
        int present = 0, absent = 0, late = 0, leave = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String s = tableModel.getValueAt(i, 6) == null ? "" : tableModel.getValueAt(i, 6).toString();
            switch (s) {
                case "Present" -> present++;
                case "Absent"  -> absent++;
                case "Late"    -> late++;
                case "Leave"   -> leave++;
            }
        }
        lblSummary.setText(String.format(
            "Total: %d   ✅ Present: %d   ❌ Absent: %d   ⏰ Late: %d   🏖 Leave: %d",
            tableModel.getRowCount(), present, absent, late, leave));
    }

    private void showMonthlyReport() {
        String studentId = JOptionPane.showInputDialog(this, "Enter Student ID for Monthly Report:");
        if (studentId == null || studentId.isBlank()) return;

        String[] monthNames = {"January","February","March","April","May","June",
                               "July","August","September","October","November","December"};
        String month = (String) JOptionPane.showInputDialog(this, "Select Month:",
                "Monthly Report", JOptionPane.QUESTION_MESSAGE, null, monthNames,
                monthNames[Calendar.getInstance().get(Calendar.MONTH)]);
        if (month == null) return;

        int monthIdx = Arrays.asList(monthNames).indexOf(month) + 1;
        int year     = Calendar.getInstance().get(Calendar.YEAR);

        String sql = """
            SELECT date, status, subject FROM attendance
            WHERE student_id = ? AND YEAR(date) = ? AND MONTH(date) = ?
            ORDER BY date
            """;

        JFrame report = new JFrame("Monthly Attendance Report — " + studentId);
        report.setSize(700, 500);
        report.setLocationRelativeTo(this);

        String[] cols = {"Date", "Status", "Subject"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        int present = 0, absent = 0, late = 0, leave = 0;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setInt   (2, year);
            ps.setInt   (3, monthIdx);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString("status");
                    model.addRow(new Object[]{rs.getDate("date"), status, rs.getString("subject")});
                    switch (status) {
                        case "Present" -> present++;
                        case "Absent"  -> absent++;
                        case "Late"    -> late++;
                        case "Leave"   -> leave++;
                    }
                }
            }
        } catch (SQLException e) {
            ValidationUtil.showError(this, "Error: " + e.getMessage());
            return;
        }

        JTable t = new JTable(model);
        UITheme.styleTable(t);
        JScrollPane scroll = new JScrollPane(t);

        int total = present + absent + late + leave;
        double pct = total == 0 ? 0 : (present * 100.0 / total);

        JLabel summary = new JLabel(String.format(
            "<html><b>%s — %s %d</b> &nbsp;|&nbsp; Present: %d &nbsp; Absent: %d &nbsp; Late: %d &nbsp; Leave: %d &nbsp;|&nbsp; <b>Attendance: %.1f%%</b></html>",
            studentId, month, year, present, absent, late, leave, pct));
        summary.setBorder(new EmptyBorder(10, 12, 10, 12));

        report.getContentPane().add(summary, BorderLayout.NORTH);
        report.getContentPane().add(scroll,  BorderLayout.CENTER);
        report.setVisible(true);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_LABEL);
        l.setForeground(UITheme.TEXT_MUTED);
        return l;
    }
}
