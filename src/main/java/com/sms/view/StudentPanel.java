package com.sms.view;

import com.sms.controller.StudentController;
import com.sms.dao.DatabaseConnection;
import com.sms.model.Student;
import com.sms.utils.UITheme;
import com.sms.utils.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Student management panel — list + add/edit form.
 */
public class StudentPanel extends JPanel {

    private final StudentController ctrl = new StudentController();

    // ── Form fields ──────────────────────────────────────────────────────────
    private JTextField  txtId, txtFirst, txtLast, txtPhone, txtEmail;
    private JTextField  txtAddress, txtCity, txtState, txtZip, txtRoll;
    private JTextField  txtDob, txtNationality, txtAdmDate;
    private JTextField  txtParentName, txtParentPhone, txtParentOccupation, txtEmergency;
    private JComboBox<String> cmbGender, cmbBlood, cmbYear, cmbSemester, cmbSection;
    private JComboBox<Object> cmbDept, cmbCourse;
    private JLabel      lblPhoto;
    private byte[]      photoBytes;

    // ── Table ─────────────────────────────────────────────────────────────────
    private JTable           table;
    private DefaultTableModel tableModel;

    // ── Search ────────────────────────────────────────────────────────────────
    private JTextField txtSearch;

    private boolean editMode = false;

    public StudentPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildFormPanel(), buildTablePanel());
        split.setDividerLocation(430);
        split.setDividerSize(6);
        split.setBorder(null);
        split.setBackground(UITheme.BG);

        add(split, BorderLayout.CENTER);
        loadTable("");
    }

    // ── Form panel ────────────────────────────────────────────────────────────
    private JScrollPane buildFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Student ID row
        txtId = UITheme.styledField(15);
        txtId.setEditable(false);
        txtId.setText(ctrl.generateNextId());
        txtId.setBackground(new Color(241, 245, 249));

        // Personal section
        form.add(UITheme.sectionLabel("Personal Information"));
        form.add(Box.createVerticalStrut(10));
        form.add(row("Student ID *", txtId));

        txtFirst = UITheme.styledField(15);
        txtLast  = UITheme.styledField(15);
        form.add(row2("First Name *", txtFirst, "Last Name *", txtLast));

        cmbGender = new JComboBox<>(new String[]{"Male","Female","Other"});
        cmbBlood   = new JComboBox<>(new String[]{"A+","A-","B+","B-","AB+","AB-","O+","O-","Unknown"});
        form.add(row2("Gender *", cmbGender, "Blood Group", cmbBlood));

        txtDob         = UITheme.styledField(15);   txtDob.setToolTipText("YYYY-MM-DD");
        txtNationality = UITheme.styledField(15);   txtNationality.setText("Indian");
        form.add(row2("Date of Birth", txtDob, "Nationality", txtNationality));

        // Photo
        lblPhoto = new JLabel("No Photo", SwingConstants.CENTER);
        lblPhoto.setPreferredSize(new Dimension(90, 90));
        lblPhoto.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        lblPhoto.setFont(UITheme.FONT_SMALL);
        JButton btnPhoto = UITheme.secondaryButton("Upload Photo");
        btnPhoto.addActionListener(e -> choosePhoto());
        JPanel photoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        photoRow.setOpaque(false);
        photoRow.add(lblPhoto);
        photoRow.add(btnPhoto);
        form.add(photoRow);
        form.add(Box.createVerticalStrut(12));

        // Contact
        form.add(UITheme.sectionLabel("Contact Information"));
        form.add(Box.createVerticalStrut(10));

        txtPhone = UITheme.styledField(15);
        txtEmail = UITheme.styledField(15);
        form.add(row2("Phone", txtPhone, "Email", txtEmail));

        txtAddress = UITheme.styledField(15);
        form.add(row("Address", txtAddress));

        txtCity  = UITheme.styledField(15);
        txtState = UITheme.styledField(15);
        form.add(row2("City", txtCity, "State", txtState));

        txtZip = UITheme.styledField(8);
        form.add(row("Zip Code", txtZip));

        // Academic
        form.add(Box.createVerticalStrut(8));
        form.add(UITheme.sectionLabel("Academic Information"));
        form.add(Box.createVerticalStrut(10));

        txtRoll = UITheme.styledField(15);
        form.add(row("Roll Number", txtRoll));

        loadDeptCombos(form);

        cmbYear     = new JComboBox<>(new String[]{"1","2","3","4"});
        cmbSemester = new JComboBox<>(new String[]{"1","2","3","4","5","6","7","8"});
        form.add(row2("Year", cmbYear, "Semester", cmbSemester));

        cmbSection  = new JComboBox<>(new String[]{"A","B","C","D"});
        txtAdmDate  = UITheme.styledField(15);  txtAdmDate.setToolTipText("YYYY-MM-DD");
        form.add(row2("Section", cmbSection, "Admission Date", txtAdmDate));

        // Guardian
        form.add(Box.createVerticalStrut(8));
        form.add(UITheme.sectionLabel("Guardian Information"));
        form.add(Box.createVerticalStrut(10));

        txtParentName       = UITheme.styledField(15);
        txtParentPhone      = UITheme.styledField(15);
        form.add(row2("Parent Name", txtParentName, "Parent Phone", txtParentPhone));

        txtParentOccupation = UITheme.styledField(15);
        txtEmergency        = UITheme.styledField(15);
        form.add(row2("Parent Occupation", txtParentOccupation, "Emergency Contact", txtEmergency));

        // Buttons
        form.add(Box.createVerticalStrut(16));
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);

        JButton btnSave   = UITheme.primaryButton("💾 Save");
        JButton btnUpdate = UITheme.primaryButton("✏ Update");
        JButton btnDelete = UITheme.dangerButton ("🗑 Delete");
        JButton btnClear  = UITheme.secondaryButton("↺ Clear");

        btnSave.addActionListener(e -> saveStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearForm());

        btnRow.add(btnSave);
        btnRow.add(btnUpdate);
        btnRow.add(btnDelete);
        btnRow.add(btnClear);
        form.add(btnRow);
        form.add(Box.createVerticalStrut(20));

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        return scroll;
    }

    private void loadDeptCombos(JPanel form) {
        cmbDept   = UITheme.styledCombo();
        cmbCourse = UITheme.styledCombo();

        cmbDept.addItem("-- Select Department --");
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT department_id, department_name FROM departments ORDER BY department_name")) {
            while (rs.next()) {
                cmbDept.addItem(rs.getInt("department_id") + "|" + rs.getString("department_name"));
            }
        } catch (SQLException ignored) {}

        cmbDept.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                if (value instanceof String s && s.contains("|"))
                    setText(s.split("\\|")[1]);
                return this;
            }
        });

        cmbDept.addActionListener(e -> loadCourses());

        form.add(row2("Department", cmbDept, "Course", cmbCourse));
    }

    private void loadCourses() {
        cmbCourse.removeAllItems();
        cmbCourse.addItem("-- Select Course --");
        Object sel = cmbDept.getSelectedItem();
        if (sel == null || !sel.toString().contains("|")) return;
        int deptId = Integer.parseInt(sel.toString().split("\\|")[0]);
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT course_id, course_name FROM courses WHERE department_id=? ORDER BY course_name")) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cmbCourse.addItem(rs.getInt("course_id") + "|" + rs.getString("course_name"));
                }
            }
        } catch (SQLException ignored) {}
        cmbCourse.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                if (value instanceof String s && s.contains("|"))
                    setText(s.split("\\|")[1]);
                return this;
            }
        });
    }

    // ── Table panel ───────────────────────────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG);

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        txtSearch = UITheme.styledField(25);
        txtSearch.putClientProperty("JTextField.placeholderText", "Search by name, ID, department…");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { loadTable(txtSearch.getText()); }
            public void removeUpdate(DocumentEvent e)  { loadTable(txtSearch.getText()); }
            public void changedUpdate(DocumentEvent e) {}
        });

        JButton btnRefresh = UITheme.secondaryButton("⟳ Refresh");
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadTable(""); });

        JLabel lblCount = new JLabel();
        searchBar.add(new JLabel("🔍 "));
        searchBar.add(txtSearch);
        searchBar.add(btnRefresh);

        // Table
        String[] cols = {"ID","Name","Department","Course","Sem","Phone","Email","Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Double-click → load into form
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) loadRowIntoForm();
            }
        });

        // Right-click context menu
        JPopupMenu popup = new JPopupMenu();
        JMenuItem miEdit = new JMenuItem("✏ Edit");
        JMenuItem miDel  = new JMenuItem("🗑 Delete");
        miEdit.addActionListener(e -> loadRowIntoForm());
        miDel.addActionListener(e -> deleteStudent());
        popup.add(miEdit);
        popup.add(miDel);
        table.setComponentPopupMenu(popup);

        // Column widths
        int[] widths = {100, 150, 130, 110, 40, 110, 160, 70};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Status column coloring
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, sel, focus, row, col);
                boolean active = "Active".equals(value);
                setForeground(active ? UITheme.ACCENT : UITheme.DANGER);
                setFont(UITheme.FONT_LABEL);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(scroll,    BorderLayout.CENTER);
        return panel;
    }

    // ── Data loading ──────────────────────────────────────────────────────────
    private void loadTable(String query) {
        tableModel.setRowCount(0);
        List<Student> list = ctrl.searchStudents("", query, query, "", "");
        for (Student s : list) {
            tableModel.addRow(new Object[]{
                s.getStudentId(),
                s.getFullName(),
                s.getDepartmentName(),
                s.getCourseName(),
                s.getSemester(),
                s.getPhone(),
                s.getEmail(),
                s.isActive() ? "Active" : "Inactive"
            });
        }
    }

    // ── CRUD actions ──────────────────────────────────────────────────────────
    private void saveStudent() {
        Student s = buildStudentFromForm();
        if (s == null) return;
        if (ctrl.addStudent(s)) {
            ValidationUtil.showSuccess(this, "Student saved successfully!\nID: " + s.getStudentId());
            clearForm();
            loadTable("");
        } else {
            ValidationUtil.showError(this, "Failed to save student. Check for duplicate ID.");
        }
    }

    private void updateStudent() {
        if (!editMode) { ValidationUtil.showError(this, "Select a student from the table first."); return; }
        Student s = buildStudentFromForm();
        if (s == null) return;
        if (ctrl.updateStudent(s)) {
            ValidationUtil.showSuccess(this, "Student updated successfully.");
            clearForm();
            loadTable("");
        } else {
            ValidationUtil.showError(this, "Update failed.");
        }
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row < 0) { ValidationUtil.showError(this, "Select a student to delete."); return; }
        String id = tableModel.getValueAt(row, 0).toString();
        if (ValidationUtil.confirm(this, "Delete student " + id + "? (Soft delete — data is preserved)")) {
            if (ctrl.deleteStudent(id)) {
                ValidationUtil.showSuccess(this, "Student removed.");
                clearForm();
                loadTable("");
            } else {
                ValidationUtil.showError(this, "Delete failed.");
            }
        }
    }

    // ── Form helpers ──────────────────────────────────────────────────────────
    private Student buildStudentFromForm() {
        if (txtFirst.getText().isBlank() || txtLast.getText().isBlank()) {
            ValidationUtil.showError(this, "First name and last name are required.");
            return null;
        }
        if (!txtEmail.getText().isBlank() && !ValidationUtil.isValidEmail(txtEmail.getText())) {
            ValidationUtil.showError(this, "Invalid email address.");
            return null;
        }
        if (!txtPhone.getText().isBlank() && !ValidationUtil.isValidPhone(txtPhone.getText())) {
            ValidationUtil.showError(this, "Invalid phone number (10 digits, starts with 6-9).");
            return null;
        }

        Student s = new Student();
        s.setStudentId   (txtId.getText().trim());
        s.setFirstName   (txtFirst.getText().trim());
        s.setLastName    (txtLast.getText().trim());
        s.setGender      (cmbGender.getSelectedItem().toString());
        s.setBloodGroup  (cmbBlood.getSelectedItem().toString());
        s.setNationality (txtNationality.getText().trim());
        s.setPhone       (txtPhone.getText().trim());
        s.setEmail       (txtEmail.getText().trim());
        s.setAddress     (txtAddress.getText().trim());
        s.setCity        (txtCity.getText().trim());
        s.setState       (txtState.getText().trim());
        s.setZipCode     (txtZip.getText().trim());
        s.setRollNumber  (txtRoll.getText().trim());
        s.setYear        (Integer.parseInt(cmbYear.getSelectedItem().toString()));
        s.setSemester    (Integer.parseInt(cmbSemester.getSelectedItem().toString()));
        s.setSection     (cmbSection.getSelectedItem().toString());
        s.setParentName  (txtParentName.getText().trim());
        s.setParentPhone (txtParentPhone.getText().trim());
        s.setParentOccupation(txtParentOccupation.getText().trim());
        s.setEmergencyContact(txtEmergency.getText().trim());
        s.setPhoto       (photoBytes);
        s.setActive      (true);

        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
        try { if (!txtDob.getText().isBlank())     s.setDob(fmt.parse(txtDob.getText())); } catch (ParseException ignored) {}
        try { if (!txtAdmDate.getText().isBlank())  s.setAdmissionDate(fmt.parse(txtAdmDate.getText())); } catch (ParseException ignored) {}

        Object dept = cmbDept.getSelectedItem();
        if (dept != null && dept.toString().contains("|"))
            s.setDepartmentId(Integer.parseInt(dept.toString().split("\\|")[0]));

        Object course = cmbCourse.getSelectedItem();
        if (course != null && course.toString().contains("|"))
            s.setCourseId(Integer.parseInt(course.toString().split("\\|")[0]));

        return s;
    }

    private void loadRowIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        String id = tableModel.getValueAt(row, 0).toString();
        Student s = ctrl.getStudentById(id);
        if (s == null) return;

        editMode = true;
        txtId.setText(s.getStudentId());
        txtFirst.setText(s.getFirstName());
        txtLast.setText(s.getLastName());
        cmbGender.setSelectedItem(s.getGender());
        if (s.getBloodGroup() != null) cmbBlood.setSelectedItem(s.getBloodGroup());
        txtNationality.setText(s.getNationality());
        if (s.getDob() != null)          txtDob.setText(new SimpleDateFormat("yyyy-MM-dd").format(s.getDob()));
        txtPhone.setText(s.getPhone());
        txtEmail.setText(s.getEmail());
        txtAddress.setText(s.getAddress());
        txtCity.setText(s.getCity());
        txtState.setText(s.getState());
        txtZip.setText(s.getZipCode());
        txtRoll.setText(s.getRollNumber());
        cmbYear.setSelectedItem(String.valueOf(s.getYear()));
        cmbSemester.setSelectedItem(String.valueOf(s.getSemester()));
        if (s.getSection() != null) cmbSection.setSelectedItem(s.getSection());
        if (s.getAdmissionDate() != null) txtAdmDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(s.getAdmissionDate()));
        txtParentName.setText(s.getParentName());
        txtParentPhone.setText(s.getParentPhone());
        txtParentOccupation.setText(s.getParentOccupation());
        txtEmergency.setText(s.getEmergencyContact());
        photoBytes = s.getPhoto();
        if (photoBytes != null) {
            ImageIcon img = new ImageIcon(new ImageIcon(photoBytes)
                    .getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH));
            lblPhoto.setIcon(img);
            lblPhoto.setText("");
        }
    }

    private void clearForm() {
        editMode = false;
        txtId.setText(ctrl.generateNextId());
        txtFirst.setText(""); txtLast.setText("");
        txtPhone.setText(""); txtEmail.setText("");
        txtAddress.setText(""); txtCity.setText(""); txtState.setText(""); txtZip.setText("");
        txtRoll.setText(""); txtDob.setText(""); txtNationality.setText("Indian");
        txtAdmDate.setText(""); txtParentName.setText(""); txtParentPhone.setText("");
        txtParentOccupation.setText(""); txtEmergency.setText("");
        cmbGender.setSelectedIndex(0); cmbBlood.setSelectedIndex(0);
        cmbYear.setSelectedIndex(0);   cmbSemester.setSelectedIndex(0);
        cmbSection.setSelectedIndex(0);
        cmbDept.setSelectedIndex(0);   cmbCourse.removeAllItems();
        lblPhoto.setIcon(null); lblPhoto.setText("No Photo");
        photoBytes = null;
    }

    private void choosePhoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Images (jpg, png, gif)", "jpg","jpeg","png","gif"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File f = fc.getSelectedFile();
                photoBytes = java.nio.file.Files.readAllBytes(f.toPath());
                ImageIcon img = new ImageIcon(new ImageIcon(photoBytes)
                        .getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH));
                lblPhoto.setIcon(img);
                lblPhoto.setText("");
            } catch (Exception ex) {
                ValidationUtil.showError(this, "Could not load image.");
            }
        }
    }

    // ── Layout helpers ────────────────────────────────────────────────────────
    private JPanel row(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(6, 2));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_LABEL);
        lbl.setForeground(UITheme.TEXT_MUTED);
        if (field instanceof JTextField tf) tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(lbl,   BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(0, 0, 6, 0));
        return p;
    }

    private JPanel row2(String l1, JComponent f1, String l2, JComponent f2) {
        JPanel p = new JPanel(new GridLayout(1, 2, 10, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        p.add(row(l1, f1));
        p.add(row(l2, f2));
        return p;
    }
}
