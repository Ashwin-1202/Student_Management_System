package com.sms.view;

import com.sms.dao.DatabaseConnection;
import com.sms.utils.UITheme;
import com.sms.utils.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.*;

/**
 * Marks entry and results panel.
 * Supports per-subject entry with auto grade/GPA calculation.
 */
public class MarksPanel extends JPanel {

    private JTextField    txtStudentId, txtSubjectCode, txtSubjectName;
    private JTextField    txtInternal, txtExternal, txtMaxMarks;
    private JComboBox<String> cmbSemester;
    private JLabel        lblGrade, lblGP, lblTotal, lblCGPA;
    private JTable        table;
    private DefaultTableModel tableModel;

    public MarksPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildEntryPanel(), buildResultsPanel());
        split.setDividerLocation(400);
        split.setDividerSize(6);
        split.setBorder(null);

        add(split, BorderLayout.CENTER);
    }

    // ── Entry form ────────────────────────────────────────────────────────────
    private JScrollPane buildEntryPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 18, 20, 18));

        form.add(UITheme.sectionLabel("Marks Entry"));
        form.add(Box.createVerticalStrut(16));

        txtStudentId = UITheme.styledField(18);
        JButton btnLoad = UITheme.secondaryButton("Load");
        btnLoad.addActionListener(e -> loadStudentMarks());
        JPanel idRow = new JPanel(new BorderLayout(6, 0));
        idRow.setOpaque(false);
        idRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        idRow.add(txtStudentId, BorderLayout.CENTER);
        idRow.add(btnLoad,       BorderLayout.EAST);
        form.add(fieldRow("Student ID *", idRow));

        cmbSemester = new JComboBox<>(new String[]{"1","2","3","4","5","6","7","8"});
        form.add(fieldRow("Semester", cmbSemester));

        txtSubjectCode = UITheme.styledField(18);
        form.add(fieldRow("Subject Code", txtSubjectCode));

        txtSubjectName = UITheme.styledField(18);
        form.add(fieldRow("Subject Name *", txtSubjectName));

        txtInternal = UITheme.styledField(8);
        txtExternal = UITheme.styledField(8);
        txtMaxMarks = UITheme.styledField(8);
        txtMaxMarks.setText("100");

        JPanel marksRow = new JPanel(new GridLayout(1, 3, 8, 0));
        marksRow.setOpaque(false);
        marksRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        marksRow.add(fieldRow("Internal", txtInternal));
        marksRow.add(fieldRow("External", txtExternal));
        marksRow.add(fieldRow("Max Marks", txtMaxMarks));
        form.add(marksRow);

        // Live calculation
        for (JTextField tf : new JTextField[]{txtInternal, txtExternal, txtMaxMarks}) {
            tf.addKeyListener(new java.awt.event.KeyAdapter() {
                public void keyReleased(java.awt.event.KeyEvent e) { calcGrade(); }
            });
        }

        // Results display
        JPanel resultCard = new JPanel(new GridLayout(2, 2, 10, 8));
        resultCard.setBackground(new Color(248, 250, 252));
        resultCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            new EmptyBorder(12, 12, 12, 12)));
        resultCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        lblTotal = new JLabel("Total: —");
        lblTotal.setFont(UITheme.FONT_LABEL);
        lblGrade = new JLabel("Grade: —");
        lblGrade.setFont(UITheme.FONT_LABEL);
        lblGrade.setForeground(UITheme.PRIMARY);
        lblGP    = new JLabel("Grade Points: —");
        lblGP.setFont(UITheme.FONT_LABEL);
        lblCGPA  = new JLabel("CGPA: —");
        lblCGPA.setFont(UITheme.FONT_LABEL);
        lblCGPA.setForeground(UITheme.ACCENT);

        resultCard.add(lblTotal); resultCard.add(lblGrade);
        resultCard.add(lblGP);    resultCard.add(lblCGPA);
        form.add(Box.createVerticalStrut(12));
        form.add(resultCard);
        form.add(Box.createVerticalStrut(16));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);
        JButton btnSave  = UITheme.primaryButton("💾 Save Marks");
        JButton btnClear = UITheme.secondaryButton("↺ Clear");
        btnSave.addActionListener(e -> saveMarks());
        btnClear.addActionListener(e -> clearForm());
        btnRow.add(btnSave); btnRow.add(btnClear);
        form.add(btnRow);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        return scroll;
    }

    // ── Results table ─────────────────────────────────────────────────────────
    private JPanel buildResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            new EmptyBorder(12, 12, 12, 12)));

        JLabel title = new JLabel("Student Marks Record");
        title.setFont(UITheme.FONT_SUBTITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        String[] cols = {"Subject Code","Subject Name","Sem","Internal","External","Total","Max","Grade","GP"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);

        // Color grade column
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(CENTER);
                String g = val == null ? "" : val.toString();
                setForeground(switch (g) {
                    case "O","A+" -> UITheme.ACCENT;
                    case "A","B+" -> UITheme.PRIMARY;
                    case "F"      -> UITheme.DANGER;
                    default       -> UITheme.TEXT_PRIMARY;
                });
                setFont(UITheme.FONT_LABEL);
                return this;
            }
        });

        int[] widths = {90, 180, 40, 70, 70, 70, 60, 60, 60};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        panel.add(title,  BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Logic ─────────────────────────────────────────────────────────────────
    private void calcGrade() {
        try {
            double internal = Double.parseDouble(txtInternal.getText().trim());
            double external = Double.parseDouble(txtExternal.getText().trim());
            double max      = Double.parseDouble(txtMaxMarks.getText().trim());
            double total    = internal + external;
            double pct      = (total / max) * 100;
            String grade    = toGrade(pct);
            double gp       = toGradePoints(pct);

            lblTotal.setText("Total: " + total);
            lblGrade.setText("Grade: " + grade);
            lblGP.setText   ("Grade Points: " + gp);
        } catch (NumberFormatException ignored) {}
    }

    private void saveMarks() {
        String sid = txtStudentId.getText().trim();
        if (sid.isEmpty() || txtSubjectName.getText().isBlank()) {
            ValidationUtil.showError(this, "Student ID and Subject Name are required."); return;
        }
        try {
            double internal = Double.parseDouble(txtInternal.getText().trim());
            double external = Double.parseDouble(txtExternal.getText().trim());
            double max      = Double.parseDouble(txtMaxMarks.getText().trim());
            int    sem      = Integer.parseInt(cmbSemester.getSelectedItem().toString());

            double pct   = ((internal + external) / max) * 100;
            String grade = toGrade(pct);
            double gp    = toGradePoints(pct);

            String sql = """
                INSERT INTO marks
                  (student_id,subject_code,subject_name,semester,internal_marks,external_marks,max_marks,grade,grade_points)
                VALUES(?,?,?,?,?,?,?,?,?)
                ON DUPLICATE KEY UPDATE
                  internal_marks=VALUES(internal_marks), external_marks=VALUES(external_marks),
                  grade=VALUES(grade), grade_points=VALUES(grade_points)
                """;
            try (Connection c = DatabaseConnection.getInstance().getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, sid);
                ps.setString(2, txtSubjectCode.getText().trim());
                ps.setString(3, txtSubjectName.getText().trim());
                ps.setInt   (4, sem);
                ps.setDouble(5, internal);
                ps.setDouble(6, external);
                ps.setDouble(7, max);
                ps.setString(8, grade);
                ps.setDouble(9, gp);
                if (ps.executeUpdate() > 0) {
                    ValidationUtil.showSuccess(this, "Marks saved! Grade: " + grade);
                    loadStudentMarks();
                    clearForm();
                }
            }
        } catch (NumberFormatException e) {
            ValidationUtil.showError(this, "Enter valid numeric marks.");
        } catch (SQLException e) {
            ValidationUtil.showError(this, "DB error: " + e.getMessage());
        }
    }

    private void loadStudentMarks() {
        String sid = txtStudentId.getText().trim();
        if (sid.isEmpty()) return;
        tableModel.setRowCount(0);
        double totalGP = 0; int count = 0;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT * FROM marks WHERE student_id=? ORDER BY semester,subject_name")) {
            ps.setString(1, sid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getString("subject_code"), rs.getString("subject_name"),
                        rs.getInt("semester"),
                        rs.getDouble("internal_marks"), rs.getDouble("external_marks"),
                        rs.getDouble("total_marks"), rs.getDouble("max_marks"),
                        rs.getString("grade"), rs.getDouble("grade_points")
                    });
                    totalGP += rs.getDouble("grade_points"); count++;
                }
            }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }

        if (count > 0) lblCGPA.setText(String.format("CGPA: %.2f", totalGP / count));
    }

    private void clearForm() {
        txtStudentId.setText(""); txtSubjectCode.setText(""); txtSubjectName.setText("");
        txtInternal.setText(""); txtExternal.setText(""); txtMaxMarks.setText("100");
        lblTotal.setText("Total: —"); lblGrade.setText("Grade: —");
        lblGP.setText("Grade Points: —");
    }

    private String toGrade(double pct) {
        if (pct >= 90) return "O";
        if (pct >= 80) return "A+";
        if (pct >= 70) return "A";
        if (pct >= 60) return "B+";
        if (pct >= 50) return "B";
        if (pct >= 40) return "C";
        return "F";
    }

    private double toGradePoints(double pct) {
        if (pct >= 90) return 10; if (pct >= 80) return 9;
        if (pct >= 70) return 8;  if (pct >= 60) return 7;
        if (pct >= 50) return 6;  if (pct >= 40) return 5;
        return 0;
    }

    private JPanel fieldRow(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_LABEL);
        lbl.setForeground(UITheme.TEXT_MUTED);
        if (field instanceof JTextField tf) tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(lbl,   BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(0, 0, 8, 0));
        return p;
    }
}
