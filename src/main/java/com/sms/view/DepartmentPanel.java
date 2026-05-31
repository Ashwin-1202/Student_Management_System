package com.sms.view;

import com.sms.dao.DatabaseConnection;
import com.sms.utils.UITheme;
import com.sms.utils.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

/**
 * Department management panel — CRUD operations.
 */
public class DepartmentPanel extends JPanel {

    private JTextField     txtName, txtHod, txtPhone, txtEmail;
    private JTextArea      txtDesc;
    private JTable         table;
    private DefaultTableModel tableModel;
    private int            selectedId = -1;

    public DepartmentPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildForm(), buildTable());
        split.setDividerLocation(350);
        split.setDividerSize(6);
        split.setBorder(null);

        add(split, BorderLayout.CENTER);
        loadTable();
    }

    private JScrollPane buildForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 18, 18, 18));

        form.add(UITheme.sectionLabel("Department Details"));
        form.add(Box.createVerticalStrut(14));

        txtName  = UITheme.styledField(18);
        txtHod   = UITheme.styledField(18);
        txtPhone = UITheme.styledField(18);
        txtEmail = UITheme.styledField(18);
        txtDesc  = new JTextArea(4, 18);
        txtDesc.setFont(UITheme.FONT_BODY);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            new EmptyBorder(6, 8, 6, 8)));

        form.add(fRow("Department Name *", txtName));
        form.add(fRow("HOD Name",          txtHod));
        form.add(fRow("Phone",             txtPhone));
        form.add(fRow("Email",             txtEmail));
        form.add(fRow("Description",       new JScrollPane(txtDesc)));

        form.add(Box.createVerticalStrut(16));
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setOpaque(false);
        JButton btnAdd    = UITheme.primaryButton("➕ Add");
        JButton btnUpdate = UITheme.primaryButton("✏ Update");
        JButton btnDelete = UITheme.dangerButton ("🗑 Delete");
        JButton btnClear  = UITheme.secondaryButton("↺ Clear");
        btnAdd.addActionListener(e    -> addDept());
        btnUpdate.addActionListener(e -> updateDept());
        btnDelete.addActionListener(e -> deleteDept());
        btnClear.addActionListener(e  -> clearForm());
        btns.add(btnAdd); btns.add(btnUpdate); btns.add(btnDelete); btns.add(btnClear);
        form.add(btns);

        JScrollPane sp = new JScrollPane(form);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        return sp;
    }

    private JPanel buildTable() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER),
            new EmptyBorder(12, 12, 12, 12)));

        JLabel title = new JLabel("Departments");
        title.setFont(UITheme.FONT_SUBTITLE);

        String[] cols = {"ID","Department Name","HOD","Phone","Email"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) loadRowIntoForm();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);

        panel.add(title,  BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM departments ORDER BY department_name")) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("department_id"), rs.getString("department_name"),
                    rs.getString("hod_name"),   rs.getString("phone"), rs.getString("email")
                });
            }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void addDept() {
        if (txtName.getText().isBlank()) { ValidationUtil.showError(this, "Department name required."); return; }
        String sql = "INSERT INTO departments(department_name,hod_name,phone,email,description) VALUES(?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtHod.getText().trim());
            ps.setString(3, txtPhone.getText().trim());
            ps.setString(4, txtEmail.getText().trim());
            ps.setString(5, txtDesc.getText().trim());
            if (ps.executeUpdate() > 0) { ValidationUtil.showSuccess(this, "Department added."); clearForm(); loadTable(); }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void updateDept() {
        if (selectedId < 0) { ValidationUtil.showError(this, "Select a department first."); return; }
        String sql = "UPDATE departments SET department_name=?,hod_name=?,phone=?,email=?,description=? WHERE department_id=?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtHod.getText().trim());
            ps.setString(3, txtPhone.getText().trim());
            ps.setString(4, txtEmail.getText().trim());
            ps.setString(5, txtDesc.getText().trim());
            ps.setInt   (6, selectedId);
            if (ps.executeUpdate() > 0) { ValidationUtil.showSuccess(this, "Updated."); clearForm(); loadTable(); }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void deleteDept() {
        if (selectedId < 0) { ValidationUtil.showError(this, "Select a department first."); return; }
        if (!ValidationUtil.confirm(this, "Delete this department?")) return;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM departments WHERE department_id=?")) {
            ps.setInt(1, selectedId);
            if (ps.executeUpdate() > 0) { ValidationUtil.showSuccess(this, "Deleted."); clearForm(); loadTable(); }
        } catch (SQLException e) { ValidationUtil.showError(this, "Cannot delete — may have linked records."); }
    }

    private void loadRowIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        txtName.setText (tableModel.getValueAt(row, 1).toString());
        Object hod = tableModel.getValueAt(row, 2); txtHod.setText(hod != null ? hod.toString() : "");
        Object ph  = tableModel.getValueAt(row, 3); txtPhone.setText(ph != null ? ph.toString() : "");
        Object em  = tableModel.getValueAt(row, 4); txtEmail.setText(em != null ? em.toString() : "");
    }

    private void clearForm() {
        selectedId = -1;
        txtName.setText(""); txtHod.setText(""); txtPhone.setText(""); txtEmail.setText(""); txtDesc.setText("");
    }

    private JPanel fRow(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_LABEL);
        lbl.setForeground(UITheme.TEXT_MUTED);
        if (field instanceof JTextField tf) tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(lbl, BorderLayout.NORTH); p.add(field, BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(0, 0, 8, 0));
        return p;
    }
}
