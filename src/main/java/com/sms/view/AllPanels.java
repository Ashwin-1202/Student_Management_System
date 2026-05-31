package com.sms.view;

import com.sms.dao.DatabaseConnection;
import com.sms.utils.UITheme;
import com.sms.utils.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

// ════════════════════════════════════════════════════════════════════════════
// CoursePanel
// ════════════════════════════════════════════════════════════════════════════
class CoursePanel extends JPanel {

    private JTextField txtCode, txtName, txtDuration, txtCredits, txtDesc;
    private JComboBox<Object> cmbDept;
    private JTable table;
    private DefaultTableModel tableModel;
    private int selectedId = -1;

    public CoursePanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildForm(), buildTable());
        split.setDividerLocation(360); split.setDividerSize(6); split.setBorder(null);
        add(split, BorderLayout.CENTER);
        loadTable();
    }

    private JScrollPane buildForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 18, 18, 18));

        form.add(UITheme.sectionLabel("Course Details"));
        form.add(Box.createVerticalStrut(14));

        txtCode     = UITheme.styledField(18);
        txtName     = UITheme.styledField(18);
        txtDuration = UITheme.styledField(5);
        txtCredits  = UITheme.styledField(5);
        txtDesc     = UITheme.styledField(18);
        cmbDept     = UITheme.styledCombo();
        cmbDept.addItem("-- Select Department --");
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT department_id,department_name FROM departments ORDER BY department_name")) {
            while (rs.next()) cmbDept.addItem(rs.getInt(1) + "|" + rs.getString(2));
        } catch (SQLException ignored) {}
        cmbDept.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof String str && str.contains("|")) setText(str.split("\\|")[1]);
                return this;
            }
        });

        form.add(fRow("Course Code *",  txtCode));
        form.add(fRow("Course Name *",  txtName));
        form.add(fRow("Department *",   cmbDept));
        form.add(fRow("Duration (Yrs)", txtDuration));
        form.add(fRow("Credits",        txtCredits));
        form.add(fRow("Description",    txtDesc));

        form.add(Box.createVerticalStrut(14));
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setOpaque(false);
        JButton btnAdd = UITheme.primaryButton("➕ Add");
        JButton btnUpd = UITheme.primaryButton("✏ Update");
        JButton btnDel = UITheme.dangerButton ("🗑 Delete");
        JButton btnClr = UITheme.secondaryButton("↺ Clear");
        btnAdd.addActionListener(e -> add());
        btnUpd.addActionListener(e -> update());
        btnDel.addActionListener(e -> delete());
        btnClr.addActionListener(e -> clear());
        btns.add(btnAdd); btns.add(btnUpd); btns.add(btnDel); btns.add(btnClr);
        form.add(btns);

        JScrollPane sp = new JScrollPane(form);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        return sp;
    }

    private JPanel buildTable() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(12, 12, 12, 12)));

        JLabel title = new JLabel("Courses");
        title.setFont(UITheme.FONT_SUBTITLE);

        String[] cols = {"ID","Code","Course Name","Department","Duration","Credits"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) loadRow(); }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(title, BorderLayout.NORTH); panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT co.*,d.department_name FROM courses co LEFT JOIN departments d ON co.department_id=d.department_id ORDER BY co.course_name")) {
            while (rs.next()) tableModel.addRow(new Object[]{
                rs.getInt("course_id"), rs.getString("course_code"), rs.getString("course_name"),
                rs.getString("department_name"), rs.getInt("duration_years"), rs.getInt("credits")});
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void add() {
        if (txtCode.getText().isBlank() || txtName.getText().isBlank()) { ValidationUtil.showError(this,"Code and Name required."); return; }
        Object d = cmbDept.getSelectedItem();
        if (d == null || !d.toString().contains("|")) { ValidationUtil.showError(this,"Select department."); return; }
        int deptId = Integer.parseInt(d.toString().split("\\|")[0]);
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO courses(course_code,course_name,department_id,duration_years,credits,description) VALUES(?,?,?,?,?,?)")) {
            ps.setString(1, txtCode.getText().trim()); ps.setString(2, txtName.getText().trim());
            ps.setInt(3, deptId);
            try { ps.setInt(4, Integer.parseInt(txtDuration.getText().trim())); } catch (NumberFormatException e) { ps.setInt(4, 3); }
            try { ps.setInt(5, Integer.parseInt(txtCredits.getText().trim())); }  catch (NumberFormatException e) { ps.setInt(5, 0); }
            ps.setString(6, txtDesc.getText().trim());
            if (ps.executeUpdate() > 0) { ValidationUtil.showSuccess(this,"Course added."); clear(); loadTable(); }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void update() {
        if (selectedId < 0) { ValidationUtil.showError(this,"Select a course first."); return; }
        Object d = cmbDept.getSelectedItem();
        if (d == null || !d.toString().contains("|")) { ValidationUtil.showError(this,"Select department."); return; }
        int deptId = Integer.parseInt(d.toString().split("\\|")[0]);
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE courses SET course_code=?,course_name=?,department_id=?,duration_years=?,credits=?,description=? WHERE course_id=?")) {
            ps.setString(1, txtCode.getText().trim()); ps.setString(2, txtName.getText().trim());
            ps.setInt(3, deptId);
            try { ps.setInt(4, Integer.parseInt(txtDuration.getText().trim())); } catch (NumberFormatException e) { ps.setInt(4, 3); }
            try { ps.setInt(5, Integer.parseInt(txtCredits.getText().trim())); }  catch (NumberFormatException e) { ps.setInt(5, 0); }
            ps.setString(6, txtDesc.getText().trim()); ps.setInt(7, selectedId);
            if (ps.executeUpdate() > 0) { ValidationUtil.showSuccess(this,"Updated."); clear(); loadTable(); }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void delete() {
        if (selectedId < 0) return;
        if (!ValidationUtil.confirm(this,"Delete this course?")) return;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM courses WHERE course_id=?")) {
            ps.setInt(1, selectedId);
            if (ps.executeUpdate() > 0) { ValidationUtil.showSuccess(this,"Deleted."); clear(); loadTable(); }
        } catch (SQLException e) { ValidationUtil.showError(this,"Cannot delete — may have linked students."); }
    }

    private void loadRow() {
        int row = table.getSelectedRow(); if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        txtCode.setText(tableModel.getValueAt(row, 1).toString());
        txtName.setText(tableModel.getValueAt(row, 2).toString());
    }

    private void clear() {
        selectedId = -1; txtCode.setText(""); txtName.setText(""); txtDuration.setText(""); txtCredits.setText(""); txtDesc.setText("");
    }

    private JPanel fRow(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setOpaque(false); p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label); lbl.setFont(UITheme.FONT_LABEL); lbl.setForeground(UITheme.TEXT_MUTED);
        if (field instanceof JTextField tf) tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(lbl, BorderLayout.NORTH); p.add(field, BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(0, 0, 8, 0));
        return p;
    }
}

// ════════════════════════════════════════════════════════════════════════════
// FacultyPanel
// ════════════════════════════════════════════════════════════════════════════
class FacultyPanel extends JPanel {

    private JTextField txtName, txtQual, txtDesig, txtExp, txtEmail, txtPhone;
    private JComboBox<Object> cmbDept;
    private JTable table;
    private DefaultTableModel tableModel;
    private int selectedId = -1;

    public FacultyPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildForm(), buildTable());
        split.setDividerLocation(360); split.setDividerSize(6); split.setBorder(null);
        add(split, BorderLayout.CENTER);
        loadTable();
    }

    private JScrollPane buildForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 18, 18, 18));

        form.add(UITheme.sectionLabel("Faculty Details"));
        form.add(Box.createVerticalStrut(14));

        txtName  = UITheme.styledField(18); txtQual  = UITheme.styledField(18);
        txtDesig = UITheme.styledField(18); txtExp   = UITheme.styledField(5);
        txtEmail = UITheme.styledField(18); txtPhone = UITheme.styledField(18);
        cmbDept  = UITheme.styledCombo();
        cmbDept.addItem("-- Select Department --");
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT department_id,department_name FROM departments ORDER BY department_name")) {
            while (rs.next()) cmbDept.addItem(rs.getInt(1) + "|" + rs.getString(2));
        } catch (SQLException ignored) {}
        cmbDept.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof String str && str.contains("|")) setText(str.split("\\|")[1]);
                return this;
            }
        });

        form.add(fRow("Full Name *",    txtName));
        form.add(fRow("Department",     cmbDept));
        form.add(fRow("Qualification",  txtQual));
        form.add(fRow("Designation",    txtDesig));
        form.add(fRow("Experience (Yrs)", txtExp));
        form.add(fRow("Email",          txtEmail));
        form.add(fRow("Phone",          txtPhone));

        form.add(Box.createVerticalStrut(14));
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setOpaque(false);
        JButton btnAdd = UITheme.primaryButton("➕ Add");
        JButton btnUpd = UITheme.primaryButton("✏ Update");
        JButton btnDel = UITheme.dangerButton ("🗑 Delete");
        JButton btnClr = UITheme.secondaryButton("↺ Clear");
        btnAdd.addActionListener(e -> add()); btnUpd.addActionListener(e -> update());
        btnDel.addActionListener(e -> delete()); btnClr.addActionListener(e -> clear());
        btns.add(btnAdd); btns.add(btnUpd); btns.add(btnDel); btns.add(btnClr);
        form.add(btns);

        JScrollPane sp = new JScrollPane(form);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        return sp;
    }

    private JPanel buildTable() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(12, 12, 12, 12)));
        JLabel title = new JLabel("Faculty");
        title.setFont(UITheme.FONT_SUBTITLE);
        String[] cols = {"ID","Name","Department","Designation","Email","Phone"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) loadRow(); }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(title, BorderLayout.NORTH); panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT f.*,d.department_name FROM faculty f LEFT JOIN departments d ON f.department_id=d.department_id WHERE f.is_active=1 ORDER BY f.faculty_name")) {
            while (rs.next()) tableModel.addRow(new Object[]{
                rs.getInt("faculty_id"), rs.getString("faculty_name"), rs.getString("department_name"),
                rs.getString("designation"), rs.getString("email"), rs.getString("phone")});
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void add() {
        if (txtName.getText().isBlank()) { ValidationUtil.showError(this,"Name required."); return; }
        Object d = cmbDept.getSelectedItem();
        int deptId = (d != null && d.toString().contains("|")) ? Integer.parseInt(d.toString().split("\\|")[0]) : 0;
        String sql = "INSERT INTO faculty(faculty_name,department_id,qualification,designation,experience,email,phone) VALUES(?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            if (deptId > 0) ps.setInt(2, deptId); else ps.setNull(2, Types.INTEGER);
            ps.setString(3, txtQual.getText().trim()); ps.setString(4, txtDesig.getText().trim());
            try { ps.setInt(5, Integer.parseInt(txtExp.getText().trim())); } catch (NumberFormatException e) { ps.setInt(5, 0); }
            ps.setString(6, txtEmail.getText().trim()); ps.setString(7, txtPhone.getText().trim());
            if (ps.executeUpdate() > 0) { ValidationUtil.showSuccess(this,"Faculty added."); clear(); loadTable(); }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void update() {
        if (selectedId < 0) { ValidationUtil.showError(this,"Select a record first."); return; }
        String sql = "UPDATE faculty SET faculty_name=?,qualification=?,designation=?,experience=?,email=?,phone=? WHERE faculty_id=?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim()); ps.setString(2, txtQual.getText().trim());
            ps.setString(3, txtDesig.getText().trim());
            try { ps.setInt(4, Integer.parseInt(txtExp.getText().trim())); } catch (NumberFormatException e) { ps.setInt(4, 0); }
            ps.setString(5, txtEmail.getText().trim()); ps.setString(6, txtPhone.getText().trim());
            ps.setInt(7, selectedId);
            if (ps.executeUpdate() > 0) { ValidationUtil.showSuccess(this,"Updated."); clear(); loadTable(); }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void delete() {
        if (selectedId < 0) return;
        if (!ValidationUtil.confirm(this,"Delete this faculty member?")) return;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE faculty SET is_active=0 WHERE faculty_id=?")) {
            ps.setInt(1, selectedId);
            if (ps.executeUpdate() > 0) { ValidationUtil.showSuccess(this,"Removed."); clear(); loadTable(); }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void loadRow() {
        int row = table.getSelectedRow(); if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        txtName.setText(tableModel.getValueAt(row, 1).toString());
        Object desig = tableModel.getValueAt(row, 3); if (desig != null) txtDesig.setText(desig.toString());
        Object email = tableModel.getValueAt(row, 4); if (email != null) txtEmail.setText(email.toString());
        Object phone = tableModel.getValueAt(row, 5); if (phone != null) txtPhone.setText(phone.toString());
    }

    private void clear() {
        selectedId = -1; txtName.setText(""); txtQual.setText(""); txtDesig.setText("");
        txtExp.setText(""); txtEmail.setText(""); txtPhone.setText("");
    }

    private JPanel fRow(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setOpaque(false); p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label); lbl.setFont(UITheme.FONT_LABEL); lbl.setForeground(UITheme.TEXT_MUTED);
        if (field instanceof JTextField tf) tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(lbl, BorderLayout.NORTH); p.add(field, BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(0, 0, 8, 0));
        return p;
    }
}

// ════════════════════════════════════════════════════════════════════════════
// FeesPanel
// ════════════════════════════════════════════════════════════════════════════
class FeesPanel extends JPanel {

    private JTextField txtStudentId, txtAmount, txtDueDate;
    private JComboBox<String> cmbFeeType, cmbStatus;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblDue;

    public FeesPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildForm(), buildTable());
        split.setDividerLocation(360); split.setDividerSize(6); split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    private JScrollPane buildForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 18, 18, 18));

        form.add(UITheme.sectionLabel("Fee Management"));
        form.add(Box.createVerticalStrut(14));

        txtStudentId = UITheme.styledField(18);
        JButton btnLoad = UITheme.secondaryButton("Load");
        btnLoad.addActionListener(e -> loadStudentFees());
        JPanel idRow = new JPanel(new BorderLayout(6, 0));
        idRow.setOpaque(false); idRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        idRow.add(txtStudentId, BorderLayout.CENTER); idRow.add(btnLoad, BorderLayout.EAST);
        form.add(fRow("Student ID", idRow));

        lblDue = new JLabel("Total Due: ₹0.00");
        lblDue.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblDue.setForeground(UITheme.DANGER);
        form.add(lblDue); form.add(Box.createVerticalStrut(12));

        cmbFeeType = new JComboBox<>(new String[]{"Tuition","Exam","Hostel","Library","Transport","Miscellaneous"});
        cmbStatus  = new JComboBox<>(new String[]{"Pending","Paid","Overdue","Waived"});
        txtAmount  = UITheme.styledField(12);
        txtDueDate = UITheme.styledField(12); txtDueDate.setToolTipText("YYYY-MM-DD");

        form.add(fRow("Fee Type", cmbFeeType));
        form.add(fRow("Amount (₹)", txtAmount));
        form.add(fRow("Due Date", txtDueDate));
        form.add(fRow("Status", cmbStatus));

        form.add(Box.createVerticalStrut(14));
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setOpaque(false);
        JButton btnAdd  = UITheme.primaryButton("➕ Add Fee");
        JButton btnPaid = UITheme.primaryButton("✅ Mark Paid");
        btnAdd.addActionListener(e  -> addFee());
        btnPaid.addActionListener(e -> markPaid());
        btns.add(btnAdd); btns.add(btnPaid);
        form.add(btns);

        JScrollPane sp = new JScrollPane(form);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        return sp;
    }

    private JPanel buildTable() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(12, 12, 12, 12)));
        JLabel title = new JLabel("Fee Records");
        title.setFont(UITheme.FONT_SUBTITLE);

        String[] cols = {"ID","Type","Amount","Due Date","Paid Date","Mode","Status"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(tableModel);
        UITheme.styleTable(table);

        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String s = val == null ? "" : val.toString();
                setForeground(switch (s) {
                    case "Paid"    -> UITheme.ACCENT;
                    case "Overdue" -> UITheme.DANGER;
                    case "Pending" -> UITheme.WARNING;
                    default        -> UITheme.TEXT_MUTED;
                });
                setFont(UITheme.FONT_LABEL);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(title, BorderLayout.NORTH); panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void loadStudentFees() {
        String sid = txtStudentId.getText().trim();
        if (sid.isEmpty()) { ValidationUtil.showError(this,"Enter student ID."); return; }
        tableModel.setRowCount(0);
        double due = 0;
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fees WHERE student_id=? ORDER BY created_at DESC")) {
            ps.setString(1, sid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString("status");
                    double amount = rs.getDouble("amount");
                    if ("Pending".equals(status) || "Overdue".equals(status)) due += amount;
                    tableModel.addRow(new Object[]{
                        rs.getInt("fee_id"), rs.getString("fee_type"),
                        "₹" + String.format("%.2f", amount),
                        rs.getDate("due_date"), rs.getDate("payment_date"),
                        rs.getString("payment_mode"), status });
                }
            }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
        lblDue.setText("Total Due: ₹" + String.format("%.2f", due));
    }

    private void addFee() {
        String sid = txtStudentId.getText().trim();
        if (sid.isEmpty() || txtAmount.getText().isBlank()) {
            ValidationUtil.showError(this,"Student ID and amount required."); return;
        }
        try {
            double amount = Double.parseDouble(txtAmount.getText().trim());
            String sql = "INSERT INTO fees(student_id,fee_type,amount,due_date,status) VALUES(?,?,?,?,?)";
            try (Connection c = DatabaseConnection.getInstance().getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, sid);
                ps.setString(2, cmbFeeType.getSelectedItem().toString());
                ps.setDouble(3, amount);
                try { ps.setDate(4, java.sql.Date.valueOf(txtDueDate.getText().trim())); }
                catch (Exception e) { ps.setNull(4, Types.DATE); }
                ps.setString(5, cmbStatus.getSelectedItem().toString());
                if (ps.executeUpdate() > 0) { ValidationUtil.showSuccess(this,"Fee added."); loadStudentFees(); }
            }
        } catch (NumberFormatException e) { ValidationUtil.showError(this,"Invalid amount."); }
        catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void markPaid() {
        int row = table.getSelectedRow();
        if (row < 0) { ValidationUtil.showError(this,"Select a fee record."); return; }
        int feeId = (int) tableModel.getValueAt(row, 0);
        String[] modes = {"Cash","Online","Cheque","DD"};
        String mode = (String) JOptionPane.showInputDialog(this, "Payment Mode:", "Mark Paid",
                JOptionPane.QUESTION_MESSAGE, null, modes, modes[0]);
        if (mode == null) return;
        String receipt = "REC" + System.currentTimeMillis();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE fees SET status='Paid', payment_date=CURDATE(), payment_mode=?, receipt_number=? WHERE fee_id=?")) {
            ps.setString(1, mode); ps.setString(2, receipt); ps.setInt(3, feeId);
            if (ps.executeUpdate() > 0) {
                ValidationUtil.showSuccess(this,"Payment recorded. Receipt: " + receipt);
                loadStudentFees();
            }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private JPanel fRow(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setOpaque(false); p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label); lbl.setFont(UITheme.FONT_LABEL); lbl.setForeground(UITheme.TEXT_MUTED);
        if (field instanceof JTextField tf) tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(lbl, BorderLayout.NORTH); p.add(field, BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(0, 0, 8, 0));
        return p;
    }
}

// ════════════════════════════════════════════════════════════════════════════
// ReportsPanel
// ════════════════════════════════════════════════════════════════════════════
class ReportsPanel extends JPanel {

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Reports & Export");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel grid = new JPanel(new GridLayout(2, 3, 16, 16));
        grid.setOpaque(false);

        grid.add(reportCard("👥 Student Report",    "Export all student data to CSV", UITheme.PRIMARY,  this::exportStudentCSV));
        grid.add(reportCard("📅 Attendance Report", "Monthly attendance summary",     UITheme.INFO,     this::exportAttendanceReport));
        grid.add(reportCard("📊 Marks Report",      "Semester-wise marks & CGPA",     UITheme.ACCENT,   this::exportMarksReport));
        grid.add(reportCard("💰 Fee Report",        "Fee collection & pending dues",  UITheme.WARNING,  this::exportFeeReport));
        grid.add(reportCard("🏛 Dept Statistics",   "Department-wise student count",  new Color(139,92,246), this::exportDeptStats));
        grid.add(reportCard("📋 Full Database",     "Export all tables to CSV",       UITheme.DANGER,   this::exportAll));

        add(title, BorderLayout.NORTH);
        add(grid,  BorderLayout.CENTER);
    }

    private JPanel reportCard(String title, String desc, Color accent, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(20, 20, 20, 20)));

        JLabel lblIcon = new JLabel(title.substring(0, 2), SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));

        JLabel lblTitle = new JLabel(title.substring(3));
        lblTitle.setFont(UITheme.FONT_SUBTITLE);
        lblTitle.setForeground(accent);

        JLabel lblDesc = new JLabel("<html>" + desc + "</html>");
        lblDesc.setFont(UITheme.FONT_SMALL);
        lblDesc.setForeground(UITheme.TEXT_MUTED);

        JButton btn = UITheme.primaryButton("Generate →");
        btn.addActionListener(e -> action.run());

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.add(lblTitle);
        content.add(Box.createVerticalStrut(4));
        content.add(lblDesc);
        content.add(Box.createVerticalStrut(12));
        content.add(btn);

        card.add(lblIcon,  BorderLayout.WEST);
        card.add(content,  BorderLayout.CENTER);
        return card;
    }

    private void exportStudentCSV() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("students_" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (java.io.PrintWriter pw = new java.io.PrintWriter(fc.getSelectedFile());
             Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                 "SELECT s.student_id,CONCAT(s.first_name,' ',s.last_name),s.gender,s.phone,s.email," +
                 "d.department_name,co.course_name,s.semester,s.admission_date " +
                 "FROM students s LEFT JOIN departments d ON s.department_id=d.department_id " +
                 "LEFT JOIN courses co ON s.course_id=co.course_id WHERE s.is_active=1")) {
            pw.println("Student ID,Name,Gender,Phone,Email,Department,Course,Semester,Admission Date");
            while (rs.next()) {
                pw.printf("%s,%s,%s,%s,%s,%s,%s,%d,%s%n",
                    rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6),
                    rs.getString(7), rs.getInt(8), rs.getDate(9));
            }
            ValidationUtil.showSuccess(this, "Student report exported!");
        } catch (Exception e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void exportAttendanceReport() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("attendance_report.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (java.io.PrintWriter pw = new java.io.PrintWriter(fc.getSelectedFile());
             Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                 "SELECT s.student_id, CONCAT(s.first_name,' ',s.last_name) AS name," +
                 " COUNT(*) AS total," +
                 " SUM(CASE WHEN a.status='Present' THEN 1 ELSE 0 END) AS present," +
                 " ROUND(SUM(CASE WHEN a.status='Present' THEN 1 ELSE 0 END)*100.0/COUNT(*),1) AS pct" +
                 " FROM attendance a JOIN students s ON a.student_id=s.student_id" +
                 " GROUP BY s.student_id, name ORDER BY pct")) {
            pw.println("Student ID,Name,Total Days,Present,Attendance %");
            while (rs.next())
                pw.printf("%s,%s,%d,%d,%.1f%%%n",
                    rs.getString(1), rs.getString(2), rs.getInt(3), rs.getInt(4), rs.getDouble(5));
            ValidationUtil.showSuccess(this, "Attendance report exported!");
        } catch (Exception e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void exportMarksReport() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("marks_report.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (java.io.PrintWriter pw = new java.io.PrintWriter(fc.getSelectedFile());
             Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                 "SELECT m.student_id, CONCAT(st.first_name,' ',st.last_name), m.subject_name," +
                 " m.semester, m.total_marks, m.max_marks, m.grade, m.grade_points" +
                 " FROM marks m JOIN students st ON m.student_id=st.student_id ORDER BY m.student_id,m.semester")) {
            pw.println("Student ID,Name,Subject,Semester,Total,Max,Grade,Grade Points");
            while (rs.next())
                pw.printf("%s,%s,%s,%d,%.0f,%.0f,%s,%.1f%n",
                    rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4),
                    rs.getDouble(5), rs.getDouble(6), rs.getString(7), rs.getDouble(8));
            ValidationUtil.showSuccess(this, "Marks report exported!");
        } catch (Exception e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void exportFeeReport() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("fee_report.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (java.io.PrintWriter pw = new java.io.PrintWriter(fc.getSelectedFile());
             Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                 "SELECT f.student_id, CONCAT(st.first_name,' ',st.last_name), f.fee_type, f.amount," +
                 " f.status, f.payment_date FROM fees f JOIN students st ON f.student_id=st.student_id ORDER BY f.created_at DESC")) {
            pw.println("Student ID,Name,Fee Type,Amount,Status,Payment Date");
            while (rs.next())
                pw.printf("%s,%s,%s,%.2f,%s,%s%n",
                    rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getDouble(4), rs.getString(5), rs.getDate(6));
            ValidationUtil.showSuccess(this, "Fee report exported!");
        } catch (Exception e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private void exportDeptStats() {
        JFrame frame = new JFrame("Department Statistics");
        frame.setSize(600, 400);
        frame.setLocationRelativeTo(this);
        String[] cols = {"Department","Total Students","Male","Female"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                 "SELECT d.department_name, COUNT(*) AS total," +
                 " SUM(CASE WHEN s.gender='Male' THEN 1 ELSE 0 END) AS male," +
                 " SUM(CASE WHEN s.gender='Female' THEN 1 ELSE 0 END) AS female" +
                 " FROM students s JOIN departments d ON s.department_id=d.department_id" +
                 " WHERE s.is_active=1 GROUP BY d.department_name ORDER BY total DESC")) {
            while (rs.next())
                model.addRow(new Object[]{rs.getString(1),rs.getInt(2),rs.getInt(3),rs.getInt(4)});
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); return; }
        JTable t = new JTable(model);
        UITheme.styleTable(t);
        frame.add(new JScrollPane(t));
        frame.setVisible(true);
    }

    private void exportAll() {
        ValidationUtil.showSuccess(this, "Export All — use individual report buttons to export specific data.");
    }
}

// ════════════════════════════════════════════════════════════════════════════
// NotificationsPanel
// ════════════════════════════════════════════════════════════════════════════
class NotificationsPanel extends JPanel {

    private JTextField  txtTitle;
    private JTextArea   txtMessage;
    private JComboBox<String> cmbType, cmbTarget;
    private JTable      table;
    private DefaultTableModel tableModel;

    public NotificationsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildForm(), buildTable());
        split.setDividerLocation(380); split.setDividerSize(6); split.setBorder(null);
        add(split, BorderLayout.CENTER);
        loadTable();
    }

    private JScrollPane buildForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 18, 18, 18));

        form.add(UITheme.sectionLabel("Send Notification"));
        form.add(Box.createVerticalStrut(14));

        txtTitle   = UITheme.styledField(20);
        cmbType    = new JComboBox<>(new String[]{"General","Attendance","Fee","Exam"});
        cmbTarget  = new JComboBox<>(new String[]{"ALL","ADMIN","STAFF","STUDENT"});
        txtMessage = new JTextArea(5, 20);
        txtMessage.setFont(UITheme.FONT_BODY);
        txtMessage.setLineWrap(true); txtMessage.setWrapStyleWord(true);
        txtMessage.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(8,8,8,8)));

        form.add(fRow("Title *", txtTitle));
        form.add(fRow("Type", cmbType));
        form.add(fRow("Target", cmbTarget));
        form.add(fRow("Message *", new JScrollPane(txtMessage)));

        form.add(Box.createVerticalStrut(14));
        JButton btnSend = UITheme.primaryButton("🔔 Send Notification");
        btnSend.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSend.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSend.addActionListener(e -> send());
        form.add(btnSend);

        JScrollPane sp = new JScrollPane(form);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        return sp;
    }

    private JPanel buildTable() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(12,12,12,12)));
        JLabel title = new JLabel("Notification History");
        title.setFont(UITheme.FONT_SUBTITLE);

        String[] cols = {"ID","Title","Type","Target","Created At"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(tableModel);
        UITheme.styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(title, BorderLayout.NORTH); panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT notification_id,title,type,target_role,created_at FROM notifications ORDER BY created_at DESC LIMIT 50")) {
            while (rs.next())
                tableModel.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getTimestamp(5)});
        } catch (SQLException ignored) {}
    }

    private void send() {
        if (txtTitle.getText().isBlank() || txtMessage.getText().isBlank()) {
            ValidationUtil.showError(this,"Title and message are required."); return;
        }
        String sql = "INSERT INTO notifications(title,message,type,target_role) VALUES(?,?,?,?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtTitle.getText().trim());
            ps.setString(2, txtMessage.getText().trim());
            ps.setString(3, cmbType.getSelectedItem().toString());
            ps.setString(4, cmbTarget.getSelectedItem().toString());
            if (ps.executeUpdate() > 0) {
                ValidationUtil.showSuccess(this,"Notification sent!");
                txtTitle.setText(""); txtMessage.setText("");
                loadTable();
            }
        } catch (SQLException e) { ValidationUtil.showError(this, e.getMessage()); }
    }

    private JPanel fRow(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setOpaque(false); p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label); lbl.setFont(UITheme.FONT_LABEL); lbl.setForeground(UITheme.TEXT_MUTED);
        if (field instanceof JTextField tf) tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(lbl, BorderLayout.NORTH); p.add(field, BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(0, 0, 10, 0));
        return p;
    }
}
