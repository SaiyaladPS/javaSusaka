package applicationForm;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import mysql_connect.MysqlConnect;
import org.mindrot.jbcrypt.BCrypt;
import org.netbeans.lib.awtextra.AbsoluteConstraints;
import org.netbeans.lib.awtextra.AbsoluteLayout;

/** Employee maintenance panel backed by the employee, provinces, districts and villages tables. */
public class PanelEmployee extends JPanel {
    private Connection conn;
    private DefaultTableModel model;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton add;
    private javax.swing.JButton cancel;
    private javax.swing.JButton choosePhoto;
    private javax.swing.JButton delete;
    private javax.swing.JComboBox district;
    private javax.swing.JSpinner dob;
    private javax.swing.JButton dobDatePicker;
    private javax.swing.JButton edit;
    private javax.swing.JTextField empId;
    private javax.swing.JPanel employeeFormPanel;
    private javax.swing.JScrollPane employeeScrollPane;
    private javax.swing.JTextField firstName;
    private javax.swing.JComboBox<String> gender;
    private javax.swing.JTextField lastName;
    private javax.swing.JLabel lblDateOfBirth;
    private javax.swing.JLabel lblDistrict;
    private javax.swing.JLabel lblEmployeeId;
    private javax.swing.JLabel lblFirstName;
    private javax.swing.JLabel lblGender;
    private javax.swing.JLabel lblLastName;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblPhone;
    private javax.swing.JLabel lblProvince;
    private javax.swing.JLabel lblStartDate;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JLabel lblVillage;
    private javax.swing.JTextField password;
    private javax.swing.JTextField phone;
    private javax.swing.JLabel photo;
    private javax.swing.JComboBox<Choice> province;
    private javax.swing.JTextField search;
    private javax.swing.JSpinner startDate;
    private javax.swing.JButton startDatePicker;
    private javax.swing.JComboBox<String> status;
    private javax.swing.JTable table;
    private javax.swing.JTextField username;
    private javax.swing.JComboBox village;
    // End of variables declaration//GEN-END:variables

    private final List<String[]> addressIds = new ArrayList<>();
    private final Map<String, byte[]> photoByEmployee = new HashMap<>();
    private byte[] photoBytes;
    private boolean loadingChoices;

    public PanelEmployee() {
        initComponents();
        model = (DefaultTableModel) table.getModel();
        conn = MysqlConnect.connectDB();
        if (conn != null) {
            loadProvinces();
            loadEmployees("");
            nextId();
        } else {
            setActionsEnabled(false);
        }
    }

    private static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(new Font("Lao_SomVang", Font.PLAIN, 13));
        return f;
    }

    private static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Lao_SomVang", Font.PLAIN, 12));
        return label;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        employeeFormPanel = new javax.swing.JPanel();
        lblEmployeeId = new javax.swing.JLabel();
        empId = new javax.swing.JTextField();
        lblDateOfBirth = new javax.swing.JLabel();
        dob = new javax.swing.JSpinner();
        dobDatePicker = new javax.swing.JButton();
        lblUsername = new javax.swing.JLabel();
        username = new javax.swing.JTextField();
        lblFirstName = new javax.swing.JLabel();
        firstName = new javax.swing.JTextField();
        lblProvince = new javax.swing.JLabel();
        province = new javax.swing.JComboBox<>();
        lblPassword = new javax.swing.JLabel();
        password = new javax.swing.JTextField();
        lblLastName = new javax.swing.JLabel();
        lastName = new javax.swing.JTextField();
        lblDistrict = new javax.swing.JLabel();
        district = new javax.swing.JComboBox();
        lblStatus = new javax.swing.JLabel();
        status = new javax.swing.JComboBox<>();
        lblGender = new javax.swing.JLabel();
        gender = new javax.swing.JComboBox<>();
        lblVillage = new javax.swing.JLabel();
        village = new javax.swing.JComboBox();
        lblPhone = new javax.swing.JLabel();
        phone = new javax.swing.JTextField();
        photo = new javax.swing.JLabel();
        choosePhoto = new javax.swing.JButton();
        lblStartDate = new javax.swing.JLabel();
        startDate = new javax.swing.JSpinner();
        startDatePicker = new javax.swing.JButton();
        add = new javax.swing.JButton();
        edit = new javax.swing.JButton();
        delete = new javax.swing.JButton();
        cancel = new javax.swing.JButton();
        search = new javax.swing.JTextField();
        employeeScrollPane = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        employeeFormPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "ຈັດການຂໍ້ມູນພະນັກງານ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Lao_SomVang", 0, 14))); // NOI18N
        employeeFormPanel.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        employeeFormPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblEmployeeId.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblEmployeeId.setText("ລະຫັດພະນັກງານ");
        employeeFormPanel.add(lblEmployeeId, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 95, 22));

        empId.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        employeeFormPanel.add(empId, new org.netbeans.lib.awtextra.AbsoluteConstraints(115, 20, 150, 24));

        lblDateOfBirth.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblDateOfBirth.setText("ວັນເກີດ");
        employeeFormPanel.add(lblDateOfBirth, new org.netbeans.lib.awtextra.AbsoluteConstraints(275, 20, 58, 22));

        dob.setModel(new javax.swing.SpinnerDateModel());
        dob.setEditor(new javax.swing.JSpinner.DateEditor(dob, "yyyy-MM-dd"));
        dob.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        dob.setToolTipText("ຄລິກສ່ວນວັນ ເດືອນ ຫຼື ປີ ແລ້ວປັບດ້ວຍລູກສອນ");
        employeeFormPanel.add(dob, new org.netbeans.lib.awtextra.AbsoluteConstraints(333, 20, 125, 24));

        dobDatePicker.setText("▦");
        dobDatePicker.setToolTipText("ເລືອກວັນເກີດຈາກປະຕິທິນ");
        dobDatePicker.addActionListener(this::dobDatePickerActionPerformed);
        employeeFormPanel.add(dobDatePicker, new org.netbeans.lib.awtextra.AbsoluteConstraints(462, 20, 28, 24));

        lblUsername.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblUsername.setText("ຊື່ຜູ້ໃຊ້");
        employeeFormPanel.add(lblUsername, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 20, 70, 22));

        username.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        employeeFormPanel.add(username, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 20, 170, 24));

        lblFirstName.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblFirstName.setText("ຊື່");
        employeeFormPanel.add(lblFirstName, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 49, 95, 22));

        firstName.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        firstName.addActionListener(this::firstNameActionPerformed);
        employeeFormPanel.add(firstName, new org.netbeans.lib.awtextra.AbsoluteConstraints(115, 49, 150, 24));

        lblProvince.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblProvince.setText("ແຂວງ");
        employeeFormPanel.add(lblProvince, new org.netbeans.lib.awtextra.AbsoluteConstraints(275, 49, 58, 22));

        province.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        province.addActionListener(this::provinceActionPerformed);
        employeeFormPanel.add(province, new org.netbeans.lib.awtextra.AbsoluteConstraints(333, 49, 160, 24));

        lblPassword.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblPassword.setText("ລະຫັດຜ່ານ");
        employeeFormPanel.add(lblPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 49, 70, 22));

        password.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        employeeFormPanel.add(password, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 49, 170, 24));

        lblLastName.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblLastName.setText("ນາມສະກຸນ");
        employeeFormPanel.add(lblLastName, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 78, 95, 22));

        lastName.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        employeeFormPanel.add(lastName, new org.netbeans.lib.awtextra.AbsoluteConstraints(115, 78, 150, 24));

        lblDistrict.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblDistrict.setText("ເມືອງ");
        employeeFormPanel.add(lblDistrict, new org.netbeans.lib.awtextra.AbsoluteConstraints(275, 78, 58, 22));

        district.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        district.addActionListener(this::districtActionPerformed);
        employeeFormPanel.add(district, new org.netbeans.lib.awtextra.AbsoluteConstraints(333, 78, 160, 24));

        lblStatus.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblStatus.setText("ສະຖານະ");
        employeeFormPanel.add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 78, 70, 22));

        status.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        status.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Employee", "Admin" }));
        employeeFormPanel.add(status, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 78, 170, 24));

        lblGender.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblGender.setText("ເພດ");
        employeeFormPanel.add(lblGender, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 107, 95, 22));

        gender.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        gender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ຊາຍ", "ຍິງ" }));
        employeeFormPanel.add(gender, new org.netbeans.lib.awtextra.AbsoluteConstraints(115, 107, 150, 24));

        lblVillage.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblVillage.setText("ບ້ານ");
        employeeFormPanel.add(lblVillage, new org.netbeans.lib.awtextra.AbsoluteConstraints(275, 107, 58, 22));

        village.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        employeeFormPanel.add(village, new org.netbeans.lib.awtextra.AbsoluteConstraints(333, 107, 160, 24));

        lblPhone.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblPhone.setText("ເບີໂທ");
        employeeFormPanel.add(lblPhone, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 107, 70, 22));

        phone.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        employeeFormPanel.add(phone, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 107, 170, 24));

        photo.setBackground(new java.awt.Color(255, 225, 225));
        photo.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        photo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        photo.setText("ຮູບພະນັກງານ");
        photo.setOpaque(true);
        employeeFormPanel.add(photo, new org.netbeans.lib.awtextra.AbsoluteConstraints(1125, 20, 88, 96));

        choosePhoto.setBackground(new java.awt.Color(245, 175, 55));
        choosePhoto.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        choosePhoto.setForeground(new java.awt.Color(0, 0, 0));
        choosePhoto.setText("ເລືອກຮູບ");
        choosePhoto.addActionListener(this::choosePhotoActionPerformed);
        employeeFormPanel.add(choosePhoto, new org.netbeans.lib.awtextra.AbsoluteConstraints(1125, 121, 88, 24));

        lblStartDate.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblStartDate.setText("ວັນເລີ່ມວຽກ");
        employeeFormPanel.add(lblStartDate, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 136, 95, 22));

        startDate.setModel(new javax.swing.SpinnerDateModel());
        startDate.setEditor(new javax.swing.JSpinner.DateEditor(startDate, "yyyy-MM-dd"));
        startDate.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        startDate.setToolTipText("ຄລິກສ່ວນວັນ ເດືອນ ຫຼື ປີ ແລ້ວປັບດ້ວຍລູກສອນ");
        employeeFormPanel.add(startDate, new org.netbeans.lib.awtextra.AbsoluteConstraints(115, 136, 125, 24));

        startDatePicker.setText("▦");
        startDatePicker.setToolTipText("ເລືອກວັນເລີ່ມວຽກຈາກປະຕິທິນ");
        startDatePicker.addActionListener(this::startDatePickerActionPerformed);
        employeeFormPanel.add(startDatePicker, new org.netbeans.lib.awtextra.AbsoluteConstraints(242, 136, 28, 24));

        add.setBackground(new java.awt.Color(25, 105, 210));
        add.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        add.setForeground(new java.awt.Color(255, 255, 255));
        add.setText("ເພີ່ມ");
        add.addActionListener(this::addActionPerformed);
        employeeFormPanel.add(add, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 104, 70, 30));

        edit.setBackground(new java.awt.Color(38, 190, 215));
        edit.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        edit.setForeground(new java.awt.Color(255, 255, 255));
        edit.setText("ແກ້ໄຂ");
        edit.addActionListener(this::editActionPerformed);
        employeeFormPanel.add(edit, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 104, 70, 30));

        delete.setBackground(new java.awt.Color(205, 65, 65));
        delete.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        delete.setForeground(new java.awt.Color(255, 255, 255));
        delete.setText("ລຶບ");
        delete.addActionListener(this::deleteActionPerformed);
        employeeFormPanel.add(delete, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 104, 60, 30));

        cancel.setBackground(new java.awt.Color(30, 150, 120));
        cancel.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        cancel.setForeground(new java.awt.Color(255, 255, 255));
        cancel.setText("ຍົກເລີກ");
        cancel.addActionListener(this::cancelActionPerformed);
        employeeFormPanel.add(cancel, new org.netbeans.lib.awtextra.AbsoluteConstraints(1020, 104, 70, 30));

        add(employeeFormPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(72, 14, 1220, 240));

        search.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchKeyReleased(evt);
            }
        });
        add(search, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 280, 260, 26));

        employeeScrollPane.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                employeeScrollPaneMouseClicked(evt);
            }
        });

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ລະຫັດ", "ຊື່", "ນາມສະກຸນ", "ເພດ", "ວັນເກີດ", "ບ້ານ", "ເມືອງ", "ແຂວງ", "ເບີໂທ", "ວັນເລີ່ມວຽກ", "ຊື່ຜູ້ໃຊ້", "ສະຖານະ", "ຮູບ"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, javax.swing.ImageIcon.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table.setRowHeight(59);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableMouseClicked(evt);
            }
        });
        employeeScrollPane.setViewportView(table);
        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setPreferredWidth(65);
            table.getColumnModel().getColumn(1).setPreferredWidth(70);
            table.getColumnModel().getColumn(2).setPreferredWidth(75);
            table.getColumnModel().getColumn(3).setPreferredWidth(45);
            table.getColumnModel().getColumn(4).setPreferredWidth(75);
            table.getColumnModel().getColumn(5).setPreferredWidth(60);
            table.getColumnModel().getColumn(6).setPreferredWidth(65);
            table.getColumnModel().getColumn(7).setPreferredWidth(80);
            table.getColumnModel().getColumn(8).setPreferredWidth(75);
            table.getColumnModel().getColumn(9).setPreferredWidth(75);
            table.getColumnModel().getColumn(10).setPreferredWidth(65);
            table.getColumnModel().getColumn(11).setPreferredWidth(70);
            table.getColumnModel().getColumn(12).setPreferredWidth(55);
        }

        add(employeeScrollPane, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 314, 1330, 340));
    }// </editor-fold>//GEN-END:initComponents

    private void firstNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_firstNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_firstNameActionPerformed

    private void employeeScrollPaneMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_employeeScrollPaneMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_employeeScrollPaneMouseClicked

    private void addField(JLabel label, Component input, int x, int y, int width, int labelWidth) {
        addAt(employeeFormPanel, label, x, y, labelWidth, 24);
        addAt(employeeFormPanel, input, x + labelWidth, y, width, 25);
    }

    private void addAt(JPanel parent, Component component, int x, int y, int width, int height) {
        parent.add(component, new AbsoluteConstraints(x, y, width, height));
    }
    private void addActionPerformed(java.awt.event.ActionEvent evt) { insertEmployee(); }
    private void editActionPerformed(java.awt.event.ActionEvent evt) { updateEmployee(); }
    private void deleteActionPerformed(java.awt.event.ActionEvent evt) { deleteEmployee(); }
    private void cancelActionPerformed(java.awt.event.ActionEvent evt) { clearForm(); }
    private void choosePhotoActionPerformed(java.awt.event.ActionEvent evt) { choosePhoto(); }
    private void dobDatePickerActionPerformed(java.awt.event.ActionEvent evt) { showCalendarPicker(dob); }
    private void startDatePickerActionPerformed(java.awt.event.ActionEvent evt) { showCalendarPicker(startDate); }
    private void searchKeyReleased(java.awt.event.KeyEvent evt) { loadEmployees(search.getText()); }
    private void tableMouseClicked(java.awt.event.MouseEvent evt) { selectEmployee(); }
    private void provinceActionPerformed(java.awt.event.ActionEvent evt) { if (!loadingChoices) loadDistricts(); }
    private void districtActionPerformed(java.awt.event.ActionEvent evt) { if (!loadingChoices) loadVillages(); }

    private void showCalendarPicker(javax.swing.JSpinner target) {
        java.util.Calendar displayedMonth = java.util.Calendar.getInstance();
        displayedMonth.setTime((java.util.Date) target.getValue());
        displayedMonth.set(java.util.Calendar.DAY_OF_MONTH, 1);

        java.util.Locale laoLocale = new java.util.Locale("lo", "LA");
        String[] monthNames = java.text.DateFormatSymbols.getInstance(laoLocale).getMonths();
        javax.swing.JDialog dialog = new javax.swing.JDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "ເລືອກວັນທີ",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        javax.swing.JPanel content = new javax.swing.JPanel(new java.awt.BorderLayout(8, 8));
        content.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        javax.swing.JComboBox<String> monthChoice = new javax.swing.JComboBox<>(
                java.util.Arrays.copyOf(monthNames, 12));
        javax.swing.JSpinner yearChoice = new javax.swing.JSpinner(
                new javax.swing.SpinnerNumberModel(displayedMonth.get(java.util.Calendar.YEAR), 1800, 2200, 1));
        javax.swing.JPanel header = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 8, 0));
        header.add(monthChoice);
        header.add(yearChoice);
        content.add(header, java.awt.BorderLayout.NORTH);

        javax.swing.JPanel days = new javax.swing.JPanel(new java.awt.GridLayout(0, 7, 4, 4));
        content.add(days, java.awt.BorderLayout.CENTER);
        javax.swing.JButton close = new javax.swing.JButton("ປິດ");
        close.addActionListener(evt -> dialog.dispose());
        javax.swing.JPanel footer = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
        footer.add(close);
        content.add(footer, java.awt.BorderLayout.SOUTH);

        boolean[] updatingHeader = {false};
        Runnable refreshCalendar = () -> {
            updatingHeader[0] = true;
            monthChoice.setSelectedIndex(displayedMonth.get(java.util.Calendar.MONTH));
            yearChoice.setValue(displayedMonth.get(java.util.Calendar.YEAR));
            updatingHeader[0] = false;

            days.removeAll();
            String[] weekDays = {"ຈ", "ອ", "ພ", "ພຫ", "ສ", "ອາ", "ທ"};
            for (String weekDay : weekDays) {
                javax.swing.JLabel label = new javax.swing.JLabel(weekDay, javax.swing.SwingConstants.CENTER);
                label.setFont(new java.awt.Font("Lao_SomVang", java.awt.Font.BOLD, 12));
                days.add(label);
            }

            int firstDayOffset = (displayedMonth.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7;
            for (int i = 0; i < firstDayOffset; i++) days.add(new javax.swing.JLabel(""));
            int dayCount = displayedMonth.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
            for (int day = 1; day <= dayCount; day++) {
                final int selectedDay = day;
                javax.swing.JButton dayButton = new javax.swing.JButton(Integer.toString(day));
                dayButton.setMargin(new java.awt.Insets(2, 2, 2, 2));
                dayButton.addActionListener(evt -> {
                    java.util.Calendar chosen = (java.util.Calendar) displayedMonth.clone();
                    chosen.set(java.util.Calendar.DAY_OF_MONTH, selectedDay);
                    chosen.set(java.util.Calendar.HOUR_OF_DAY, 0);
                    chosen.set(java.util.Calendar.MINUTE, 0);
                    chosen.set(java.util.Calendar.SECOND, 0);
                    chosen.set(java.util.Calendar.MILLISECOND, 0);
                    target.setValue(chosen.getTime());
                    dialog.dispose();
                });
                days.add(dayButton);
            }
            days.revalidate();
            days.repaint();
        };

        monthChoice.addActionListener(evt -> {
            if (!updatingHeader[0] && monthChoice.getSelectedIndex() >= 0) {
                displayedMonth.set(java.util.Calendar.MONTH, monthChoice.getSelectedIndex());
                refreshCalendar.run();
            }
        });
        yearChoice.addChangeListener(evt -> {
            if (!updatingHeader[0]) {
                displayedMonth.set(java.util.Calendar.YEAR, (Integer) yearChoice.getValue());
                refreshCalendar.run();
            }
        });
        refreshCalendar.run();
        dialog.setContentPane(content);
        dialog.pack();
        dialog.setMinimumSize(new java.awt.Dimension(300, 300));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void setActionsEnabled(boolean enabled) {
        setEnabledRecursively(this, enabled);
    }

    private void setEnabledRecursively(java.awt.Container container, boolean enabled) {
        for (Component component : container.getComponents()) {
            component.setEnabled(enabled);
            if (component instanceof java.awt.Container) setEnabledRecursively((java.awt.Container) component, enabled);
        }
    }

    private void loadProvinces() {
        loadingChoices = true;
        province.removeAllItems();
        province.addItem(new Choice("", "-- ເລືອກແຂວງ --"));
        try (PreparedStatement ps = conn.prepareStatement("SELECT provid, provname FROM provinces ORDER BY provname"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) province.addItem(new Choice(rs.getString(1), rs.getString(2)));
        } catch (SQLException ex) { showError(ex); }
        loadingChoices = false;
    }

    private void loadDistricts() {
        Choice p = (Choice) province.getSelectedItem();
        loadingChoices = true;
        district.removeAllItems(); district.addItem(new Choice("", "-- ເລືອກເມືອງ --"));
        village.removeAllItems(); village.addItem(new Choice("", "-- ເລືອກບ້ານ --"));
        if (p != null && !p.id.isEmpty()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT distid, distname FROM districts WHERE provid=? ORDER BY distname")) {
                ps.setString(1, p.id);
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) district.addItem(new Choice(rs.getString(1), rs.getString(2))); }
            } catch (SQLException ex) { showError(ex); }
        }
        loadingChoices = false;
    }

    private void loadVillages() {
        Choice d = (Choice) district.getSelectedItem();
        loadingChoices = true;
        village.removeAllItems(); village.addItem(new Choice("", "-- ເລືອກບ້ານ --"));
        if (d != null && !d.id.isEmpty()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT vid, vname FROM villages WHERE distid=? ORDER BY vname")) {
                ps.setString(1, d.id);
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) village.addItem(new Choice(rs.getString(1), rs.getString(2))); }
            } catch (SQLException ex) { showError(ex); }
        }
        loadingChoices = false;
    }

    private void loadEmployees(String query) {
        if (conn == null) return;
        String sql = "SELECT e.emp_id,e.emp_name,e.emp_lname,e.gender,e.date_of_b,v.vname,d.distname,p.provname,e.tel,e.start_date,e.username,e.status,e.picture,e.village_id,d.distid,p.provid "
                + "FROM employee e JOIN villages v ON e.village_id=v.vid JOIN districts d ON v.distid=d.distid JOIN provinces p ON d.provid=p.provid "
                + "WHERE CONCAT_WS(' ',e.emp_id,e.emp_name,e.emp_lname,e.gender,e.tel,e.username,e.status,v.vname,d.distname,p.provname) LIKE ? ORDER BY e.emp_id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + query.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                model.setRowCount(0);
                addressIds.clear();
                photoByEmployee.clear();
                while (rs.next()) {
                    byte[] picture = rs.getBytes(13);
                    photoByEmployee.put(rs.getString(1), picture);
                    ImageIcon thumbnail = picture == null ? null : new ImageIcon(new ImageIcon(picture).getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH));
                    model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getDate(5), rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9), rs.getDate(10), rs.getString(11), rs.getString(12), thumbnail});
                    addressIds.add(new String[]{rs.getString(14), rs.getString(15), rs.getString(16)});
                }
            }
        } catch (SQLException ex) { showError(ex); }
    }

    private void nextId() {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(MAX(CAST(SUBSTRING(emp_id,4) AS UNSIGNED)),0)+1 FROM employee"); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) empId.setText("EMP" + String.format("%03d", rs.getInt(1)));
        } catch (SQLException ex) { showError(ex); }
    }

    private void insertEmployee() {
        if (table.getSelectedRow() >= 0) { warn("ກົດຍົກເລີກກ່ອນເພີ່ມລາຍການໃໝ່"); return; }
        if (!validateForm(true)) return;
        String sql = "INSERT INTO employee(emp_id,emp_name,emp_lname,gender,date_of_b,village_id,tel,start_date,picture,username,password,status) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindEmployee(ps, true);
            if (ps.executeUpdate() > 0) { JOptionPane.showMessageDialog(this, "ເພີ່ມພະນັກງານສຳເລັດ"); loadEmployees(search.getText()); clearForm(); }
        } catch (SQLException ex) { showError(ex); }
    }

    private void updateEmployee() {
        if (table.getSelectedRow() < 0) { warn("ກະລຸນາເລືອກພະນັກງານຈາກຕາຕະລາງກ່ອນ"); return; }
        if (!validateForm(false)) return;
        String sql = "UPDATE employee SET emp_name=?,emp_lname=?,gender=?,date_of_b=?,village_id=?,tel=?,start_date=?,picture=?,username=?,password=?,status=? WHERE emp_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindEmployee(ps, false);
            if (ps.executeUpdate() > 0) { JOptionPane.showMessageDialog(this, "ແກ້ໄຂຂໍ້ມູນສຳເລັດ"); loadEmployees(search.getText()); clearForm(); }
        } catch (SQLException ex) { showError(ex); }
    }

    private void bindEmployee(PreparedStatement ps, boolean insert) throws SQLException {
        int i = 1;
        if (insert) ps.setString(i++, empId.getText().trim());
        ps.setString(i++, firstName.getText().trim()); ps.setString(i++, lastName.getText().trim());
        ps.setString(i++, (String) gender.getSelectedItem()); ps.setDate(i++, Date.valueOf(selectedDate(dob)));
        ps.setString(i++, selectedId(village)); ps.setString(i++, phone.getText().trim()); ps.setDate(i++, Date.valueOf(selectedDate(startDate)));
        if (photoBytes == null) ps.setNull(i++, java.sql.Types.BLOB); else ps.setBytes(i++, photoBytes);
        ps.setString(i++, username.getText().trim());
        String enteredPassword = password.getText();
        ps.setString(i++, enteredPassword.isBlank() && !insert ? originalPassword() : BCrypt.hashpw(enteredPassword, BCrypt.gensalt()));
        ps.setString(i++, (String) status.getSelectedItem());
        if (!insert) ps.setString(i, empId.getText().trim());
    }

    private String originalPassword() {
        int row = table.getSelectedRow();
        if (row < 0) return "";
        try (PreparedStatement ps = conn.prepareStatement("SELECT password FROM employee WHERE emp_id=?")) {
            ps.setString(1, empId.getText().trim());
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getString(1); }
        } catch (SQLException ex) { showError(ex); }
        return "";
    }

    private boolean validateForm(boolean creating) {
        if (firstName.getText().isBlank() || lastName.getText().isBlank() || phone.getText().isBlank() || username.getText().isBlank()) {
            warn("ກະລຸນາປ້ອນຊື່, ນາມສະກຸນ, ເບີໂທ ແລະ ຊື່ຜູ້ໃຊ້ໃຫ້ຄົບ"); return false;
        }
        if (creating && password.getText().isBlank()) { warn("ກະລຸນາປ້ອນລະຫັດຜ່ານ"); password.requestFocus(); return false; }
        if (selectedId(village).isEmpty()) { warn("ກະລຸນາເລືອກບ້ານ"); return false; }
        try { selectedDate(dob); selectedDate(startDate); }
        catch (RuntimeException ex) { warn("ກະລຸນາກວດສອບວັນເກີດ ແລະ ວັນເລີ່ມວຽກ"); return false; }
        return true;
    }

    private LocalDate selectedDate(Object dateInput) {
        if (dateInput instanceof javax.swing.JSpinner) {
            java.util.Date value = (java.util.Date) ((javax.swing.JSpinner) dateInput).getValue();
            return new Date(value.getTime()).toLocalDate();
        }
        if (dateInput instanceof JTextField) {
            return LocalDate.parse(((JTextField) dateInput).getText().trim());
        }
        throw new IllegalStateException("Unsupported date input component");
    }

    private void setDateValue(Object dateInput, java.util.Date value) {
        if (dateInput instanceof javax.swing.JSpinner) {
            ((javax.swing.JSpinner) dateInput).setValue(value);
        } else if (dateInput instanceof JTextField) {
            ((JTextField) dateInput).setText(new Date(value.getTime()).toLocalDate().toString());
        }
    }

    private void deleteEmployee() {
        if (table.getSelectedRow() < 0) { warn("ກະລຸນາເລືອກພະນັກງານຈາກຕາຕະລາງກ່ອນ"); return; }
        if (JOptionPane.showConfirmDialog(this, "ຕ້ອງການລຶບ " + empId.getText() + " ຫຼືບໍ່?", "ຢືນຢັນ", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM employee WHERE emp_id=?")) {
            ps.setString(1, empId.getText().trim());
            if (ps.executeUpdate() > 0) { loadEmployees(search.getText()); clearForm(); }
        } catch (SQLException ex) { showError(ex); }
    }

    private void selectEmployee() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return;
        int row = table.convertRowIndexToModel(viewRow);
        empId.setText(String.valueOf(model.getValueAt(row, 0)));
        firstName.setText(String.valueOf(model.getValueAt(row, 1))); lastName.setText(String.valueOf(model.getValueAt(row, 2)));
        gender.setSelectedItem(model.getValueAt(row, 3));
        setDateValue(dob, Date.valueOf(String.valueOf(model.getValueAt(row, 4))));
        phone.setText(String.valueOf(model.getValueAt(row, 8)));
        setDateValue(startDate, Date.valueOf(String.valueOf(model.getValueAt(row, 9))));
        username.setText(String.valueOf(model.getValueAt(row, 10))); password.setText(""); status.setSelectedItem(model.getValueAt(row, 11));
        photoBytes = photoByEmployee.get(empId.getText()); showPhoto(photoBytes);
        String[] ids = addressIds.get(row);
        loadingChoices = true;
        selectChoice(province, ids[2]);
        loadingChoices = false; loadDistricts();
        loadingChoices = true;
        selectChoice(district, ids[1]);
        loadingChoices = false; loadVillages();
        loadingChoices = true; selectChoice(village, ids[0]); loadingChoices = false;
    }

    private void selectChoice(JComboBox<Choice> box, String id) {
        for (int i = 0; i < box.getItemCount(); i++) if (box.getItemAt(i).id.equals(id)) { box.setSelectedIndex(i); return; }
    }

    private String selectedId(JComboBox<Choice> box) { Choice c = (Choice) box.getSelectedItem(); return c == null ? "" : c.id; }

    private void clearForm() {
        table.clearSelection(); firstName.setText(""); lastName.setText(""); phone.setText("");
        setDateValue(dob, new java.util.Date()); setDateValue(startDate, new java.util.Date());
        username.setText(""); password.setText(""); gender.setSelectedIndex(0); status.setSelectedIndex(0); photoBytes = null;
        showPhoto(null);
        loadingChoices = true; province.setSelectedIndex(province.getItemCount() > 0 ? 0 : -1); loadingChoices = false;
        loadDistricts(); nextId();
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Image files", "png", "jpg", "jpeg", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { photoBytes = java.nio.file.Files.readAllBytes(chooser.getSelectedFile().toPath()); showPhoto(photoBytes); }
            catch (IOException ex) { showError(ex); }
        }
    }

    private void showPhoto(byte[] bytes) {
        if (bytes == null) { photo.setIcon(null); photo.setText("ຮູບພະນັກງານ"); return; }
        ImageIcon image = new ImageIcon(bytes);
        Image scaled = image.getImage().getScaledInstance(63, 76, Image.SCALE_SMOOTH);
        photo.setText(""); photo.setIcon(new ImageIcon(scaled));
    }

    private static class EmployeePhotoRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        protected void setValue(Object value) {
            if (value instanceof ImageIcon) {
                setText("");
                setIcon((ImageIcon) value);
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setIcon(null);
                setText("");
            }
        }
    }

    private void warn(String message) { JOptionPane.showMessageDialog(this, message, "ກວດສອບຂໍ້ມູນ", JOptionPane.WARNING_MESSAGE); }
    private void showError(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "ຂໍ້ຜິດພາດ", JOptionPane.ERROR_MESSAGE); }

    private static class Choice {
        final String id, name;
        Choice(String id, String name) { this.id = id; this.name = name; }
        @Override public String toString() { return name; }
    }

}
