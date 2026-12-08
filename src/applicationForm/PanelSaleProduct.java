/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package applicationForm;

import com.formdev.flatlaf.FlatClientProperties;
import includeClass.TableColumnAligner;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import mysql_connect.MysqlConnect;

/**
 *
 * @author jayj2
 */
public class PanelSaleProduct extends javax.swing.JPanel {
    
    Connection conn = null;
    
    private final String empId;
    private String cusId = "";
    private String cusDisplayName = "";
    private int exId = -1;
    private BigDecimal bathRate = BigDecimal.ZERO;
    private BigDecimal dolarRate = BigDecimal.ZERO;
    private BigDecimal grandTotal = BigDecimal.ZERO;
    private boolean updatingTable = false;
    private final Map<String, Integer> rowQtyByBarcode = new HashMap<>();
    private Color defaultFieldForeground;
    

    /**
     * Creates new form PanelSaleProduct
     */
    public PanelSaleProduct(String em_id) {
        this.empId = em_id == null ? "" : em_id.trim();
        initComponents();
        configureUI();
        conn = MysqlConnect.connectDB();
        if (conn != null) {
            loadLatestExchangeRate();
            loadDefaultCustomer();
            calculateTotals();
            SwingUtilities.invokeLater(() -> txtBarcode.requestFocusInWindow());
        } else {
            setSaleControlsEnabled(false);
            JOptionPane.showMessageDialog(
                    this,
                    "ບໍ່ສາມາດເຊື່ອມຕໍ່ຖານຂໍ້ມູນ MySQL ໄດ້",
                    "ຜິດພາດ",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void configureUI() {
        jLabel12.setText("ໂດລາ");
        jLabel13.setText("$");

        defaultFieldForeground = txtTotal.getForeground();

        txtTotal.setEditable(false);
        txtBath_rate.setEditable(false);
        txtDolar_rate.setEditable(false);
        txtBath.setEditable(false);
        txtDolar.setEditable(false);
        txtChange.setEditable(false);

        txtBarcode.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ສະແກນ ຫຼື ປ້ອນລະຫັດບາໂຄດ ແລ້ວກົດ Enter");
        txtBarcode.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        txtPay.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ປ້ອນຈຳນວນເງິນທີ່ຮັບ");

        jTable1.setRowHeight(30);
        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableColumnAligner.alignCenter(jTable1, 0, 2, 3);
        TableColumnAligner.alignRight(jTable1, 4, 5);

        jTable1.getModel().addTableModelListener(e -> {
            if (!updatingTable && e.getType() == TableModelEvent.UPDATE
                    && e.getColumn() == 3 && e.getFirstRow() >= 0) {
                handleQuantityEdit(e.getFirstRow());
            }
        });

        txtBarcode.addActionListener(e -> addProductByBarcode());
        btnSearch.addActionListener(e -> openCustomerSearchDialog());

        txtPay.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateChange();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateChange();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateChange();
            }
        });

        txtPay.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                BigDecimal pay = parseMoneyOrNull(txtPay.getText());
                if (pay != null) {
                    txtPay.setText(formatMoney(pay));
                }
            }
        });

        txtPay.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (c == KeyEvent.VK_BACK_SPACE || c == KeyEvent.VK_DELETE || c == KeyEvent.VK_ENTER) {
                    return;
                }
                if (c == '.' && txtPay.getText().contains(".")) {
                    e.consume();
                    return;
                }
                if (!(Character.isDigit(c) || c == '.' || c == ',')) {
                    e.consume();
                }
            }
        });
    }

    private void setSaleControlsEnabled(boolean enabled) {
        txtBarcode.setEnabled(enabled);
        btnSearch.setEnabled(enabled);
        btnPay.setEnabled(enabled);
    }

    private boolean ensureConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                conn = MysqlConnect.connectDB();
            }
        } catch (SQLException e) {
            conn = MysqlConnect.connectDB();
        }
        return conn != null;
    }

    private void loadLatestExchangeRate() {
        if (!ensureConnection()) {
            return;
        }
        String sql = "SELECT id, dolar, bath FROM exchange_rate ORDER BY ex_date DESC, id DESC LIMIT 1";
        try (PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                exId = result.getInt("id");
                dolarRate = result.getBigDecimal("dolar");
                bathRate = result.getBigDecimal("bath");
                txtBath_rate.setText(formatDecimal(bathRate));
                txtDolar_rate.setText(formatDecimal(dolarRate));
            } else {
                exId = -1;
                bathRate = BigDecimal.ZERO;
                dolarRate = BigDecimal.ZERO;
                txtBath_rate.setText("");
                txtDolar_rate.setText("");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "ຜິດພາດ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDefaultCustomer() {
        if (!ensureConnection()) {
            return;
        }
        String sql = """
                SELECT cus_id,
                       TRIM(CONCAT(COALESCE(cus_name, ''), ' ', COALESCE(cus_lname, ''))) AS full_name
                FROM customer
                ORDER BY CASE WHEN cus_id = 'CUS0000001' THEN 0 ELSE 1 END, cus_id ASC
                LIMIT 1
                """;
        try (PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                cusId = result.getString("cus_id");
                cusDisplayName = result.getString("full_name");
                txtCustomerName.setText(cusDisplayName);
            } else {
                cusId = "";
                cusDisplayName = "";
                txtCustomerName.setText("");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "ຜິດພາດ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openCustomerSearchDialog() {
        if (!ensureConnection()) {
            JOptionPane.showMessageDialog(this, "ບໍ່ສາມາດເຊື່ອມຕໍ່ຖານຂໍ້ມູນໄດ້", "ຜິດພາດ", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "ຄົ້ນຫາລູກຄ້າ", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(680, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(8, 8));

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField searchField = new JTextField();
        searchField.setFont(new Font("Lao_SomVang", Font.PLAIN, 14));
        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ຄົ້ນຫາດ້ວຍລະຫັດ, ຊື່, ນາມສະກຸນ ຫຼື ເບີໂທ...");
        searchField.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);

        String currentText = txtCustomerName.getText().trim();
        if (!currentText.isEmpty() && !currentText.equals(cusDisplayName)) {
            searchField.setText(currentText);
        }

        DefaultTableModel customerModel = new DefaultTableModel(
                new Object[]{"ລະຫັດລູກຄ້າ", "ຊື່", "ນາມສະກຸນ", "ເບີໂທ", "ທີ່ຢູ່"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable customerTable = new JTable(customerModel);
        customerTable.setFont(new Font("Lao_SomVang", Font.PLAIN, 12));
        customerTable.setRowHeight(28);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        Runnable loadCustomers = () -> {
            String keyword = "%" + searchField.getText().trim() + "%";
            String sql = """
                    SELECT cus_id,
                           COALESCE(cus_name, '') AS cus_name,
                           COALESCE(cus_lname, '') AS cus_lname,
                           COALESCE(tel, '') AS tel,
                           COALESCE(address, '') AS address
                    FROM customer
                    WHERE cus_id LIKE ? OR cus_name LIKE ? OR cus_lname LIKE ? OR tel LIKE ?
                    ORDER BY cus_id ASC
                    """;
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setString(1, keyword);
                statement.setString(2, keyword);
                statement.setString(3, keyword);
                statement.setString(4, keyword);
                try (ResultSet result = statement.executeQuery()) {
                    customerModel.setRowCount(0);
                    while (result.next()) {
                        customerModel.addRow(new Object[]{
                            result.getString("cus_id"),
                            result.getString("cus_name"),
                            result.getString("cus_lname"),
                            result.getString("tel"),
                            result.getString("address")
                        });
                    }
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(dialog, e.getMessage(), "ຜິດພາດ", JOptionPane.ERROR_MESSAGE);
            }
        };

        final boolean[] selected = {false};
        Runnable chooseCustomer = () -> {
            int row = customerTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "ກະລຸນາເລືອກລູກຄ້າ", "ແຈ້ງເຕືອນ", JOptionPane.WARNING_MESSAGE);
                return;
            }
            cusId = String.valueOf(customerModel.getValueAt(row, 0)).trim();
            String first = String.valueOf(customerModel.getValueAt(row, 1)).trim();
            String last = String.valueOf(customerModel.getValueAt(row, 2)).trim();
            cusDisplayName = (first + " " + last).trim();
            txtCustomerName.setText(cusDisplayName);
            selected[0] = true;
            dialog.dispose();
        };

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                loadCustomers.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                loadCustomers.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                loadCustomers.run();
            }
        });

        customerTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && customerTable.getSelectedRow() >= 0) {
                    chooseCustomer.run();
                }
            }
        });

        JButton btnChoose = new JButton("ເລືອກ");
        btnChoose.setFont(new Font("Lao_SomVang", Font.PLAIN, 13));
        btnChoose.addActionListener(e -> chooseCustomer.run());

        JButton btnClose = new JButton("ປິດ");
        btnClose.setFont(new Font("Lao_SomVang", Font.PLAIN, 13));
        btnClose.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnChoose);
        buttonPanel.add(btnClose);

        content.add(searchField, BorderLayout.NORTH);
        content.add(new JScrollPane(customerTable), BorderLayout.CENTER);
        content.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(content);

        loadCustomers.run();
        dialog.setVisible(true);

        if (!selected[0]) {
            txtCustomerName.setText(cusDisplayName);
        }
    }

    private void addProductByBarcode() {
        String barcode = txtBarcode.getText().trim();
        if (barcode.isEmpty()) {
            return;
        }
        if (!ensureConnection()) {
            JOptionPane.showMessageDialog(this, "ບໍ່ສາມາດເຊື່ອມຕໍ່ຖານຂໍ້ມູນໄດ້", "ຜິດພາດ", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = """
                SELECT barcode, product_name, unit, quantity, retail_price, status
                FROM product
                WHERE barcode = ?
                """;
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, barcode);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    JOptionPane.showMessageDialog(this, "ບໍ່ພົບລະຫັດສິນຄ້າ: " + barcode, "ແຈ້ງເຕືອນ", JOptionPane.WARNING_MESSAGE);
                    txtBarcode.selectAll();
                    txtBarcode.requestFocusInWindow();
                    return;
                }

                String dbBarcode = result.getString("barcode");
                String productName = result.getString("product_name");
                String unit = result.getString("unit");
                int stockQty = result.getInt("quantity");
                BigDecimal retailPrice = result.getBigDecimal("retail_price");
                String status = result.getString("status");

                if ("ບໍ່ມີ".equals(status) || stockQty <= 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "ສິນຄ້າ " + productName + " ໝົດສະຕັອກ ຫຼື ບໍ່ພ້ອມຂາຍ",
                            "ແຈ້ງເຕືອນ",
                            JOptionPane.WARNING_MESSAGE
                    );
                    txtBarcode.setText("");
                    txtBarcode.requestFocusInWindow();
                    return;
                }

                DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
                updatingTable = true;
                try {
                    int existingRow = findRowByBarcode(model, dbBarcode);
                    if (existingRow >= 0) {
                        int currentQty = rowQtyByBarcode.getOrDefault(dbBarcode, 0);
                        int newQty = currentQty + 1;
                        if (newQty > stockQty) {
                            JOptionPane.showMessageDialog(
                                    this,
                                    "ຈຳນວນສິນຄ້າໃນສະຕັອກບໍ່ພຽງພໍ (ຄົງເຫຼືອ: " + stockQty + ")",
                                    "ແຈ້ງເຕືອນ",
                                    JOptionPane.WARNING_MESSAGE
                            );
                            txtBarcode.setText("");
                            txtBarcode.requestFocusInWindow();
                            return;
                        }
                        BigDecimal lineTotal = retailPrice.multiply(BigDecimal.valueOf(newQty));
                        model.setValueAt(newQty, existingRow, 3);
                        model.setValueAt(formatMoney(retailPrice), existingRow, 4);
                        model.setValueAt(formatMoney(lineTotal), existingRow, 5);
                        rowQtyByBarcode.put(dbBarcode, newQty);
                    } else {
                        model.addRow(new Object[]{
                            dbBarcode,
                            productName,
                            unit,
                            1,
                            formatMoney(retailPrice),
                            formatMoney(retailPrice)
                        });
                        rowQtyByBarcode.put(dbBarcode, 1);
                    }
                } finally {
                    updatingTable = false;
                }

                txtBarcode.setText("");
                txtBarcode.requestFocusInWindow();
                calculateTotals();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "ຜິດພາດ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int findRowByBarcode(DefaultTableModel model, String barcode) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (barcode.equals(String.valueOf(model.getValueAt(i, 0)).trim())) {
                return i;
            }
        }
        return -1;
    }

    private void handleQuantityEdit(int row) {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        if (row < 0 || row >= model.getRowCount()) {
            return;
        }
        String barcode = String.valueOf(model.getValueAt(row, 0)).trim();
        int previousQty = rowQtyByBarcode.getOrDefault(barcode, 1);
        String rawQty = String.valueOf(model.getValueAt(row, 3)).replaceAll("[,\\s\\u00A0]", "");

        int newQty;
        try {
            newQty = Integer.parseInt(rawQty);
            if (newQty <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ກະລຸນາປ້ອນຈຳນວນເປັນຕົວເລກທີ່ຫຼາຍກວ່າ 0", "ແຈ້ງເຕືອນ", JOptionPane.WARNING_MESSAGE);
            restoreRowQuantity(model, row, previousQty);
            return;
        }

        if (!ensureConnection()) {
            restoreRowQuantity(model, row, previousQty);
            return;
        }

        try (PreparedStatement statement = conn.prepareStatement("SELECT quantity FROM product WHERE barcode = ?")) {
            statement.setString(1, barcode);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    JOptionPane.showMessageDialog(this, "ບໍ່ພົບສິນຄ້າໃນລະບົບ", "ແຈ້ງເຕືອນ", JOptionPane.WARNING_MESSAGE);
                    restoreRowQuantity(model, row, previousQty);
                    return;
                }
                int stockQty = result.getInt("quantity");
                if (newQty > stockQty) {
                    JOptionPane.showMessageDialog(
                            this,
                            "ຈຳນວນສິນຄ້າໃນສະຕັອກບໍ່ພຽງພໍ (ຄົງເຫຼືອ: " + stockQty + ")",
                            "ແຈ້ງເຕືອນ",
                            JOptionPane.WARNING_MESSAGE
                    );
                    restoreRowQuantity(model, row, previousQty);
                    return;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "ຜິດພາດ", JOptionPane.ERROR_MESSAGE);
            restoreRowQuantity(model, row, previousQty);
            return;
        }

        BigDecimal unitPrice = parseMoneyOrNull(String.valueOf(model.getValueAt(row, 4)));
        if (unitPrice == null) {
            unitPrice = BigDecimal.ZERO;
        }
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(newQty));

        updatingTable = true;
        try {
            model.setValueAt(newQty, row, 3);
            model.setValueAt(formatMoney(lineTotal), row, 5);
            rowQtyByBarcode.put(barcode, newQty);
        } finally {
            updatingTable = false;
        }
        calculateTotals();
    }

    private void restoreRowQuantity(DefaultTableModel model, int row, int previousQty) {
        updatingTable = true;
        try {
            model.setValueAt(previousQty, row, 3);
        } finally {
            updatingTable = false;
        }
    }

    private void calculateTotals() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < model.getRowCount(); i++) {
            BigDecimal lineTotal = parseMoneyOrNull(String.valueOf(model.getValueAt(i, 5)));
            if (lineTotal != null) {
                total = total.add(lineTotal);
            }
        }
        grandTotal = total;
        txtTotal.setText(formatMoney(grandTotal));

        if (bathRate != null && bathRate.signum() > 0) {
            BigDecimal bathValue = grandTotal.divide(bathRate, 2, RoundingMode.HALF_UP);
            txtBath.setText(formatDecimal(bathValue));
        } else {
            txtBath.setText("0.00");
        }

        if (dolarRate != null && dolarRate.signum() > 0) {
            BigDecimal dolarValue = grandTotal.divide(dolarRate, 2, RoundingMode.HALF_UP);
            txtDolar.setText(formatDecimal(dolarValue));
        } else {
            txtDolar.setText("0.00");
        }

        updateChange();
    }

    private void updateChange() {
        BigDecimal pay = parseMoneyOrNull(txtPay.getText());
        if (pay == null) {
            txtChange.setText("0");
            txtChange.setForeground(defaultFieldForeground);
            return;
        }
        BigDecimal change = pay.subtract(grandTotal);
        txtChange.setText(formatMoney(change));
        txtChange.setForeground(change.signum() < 0 ? Color.RED : defaultFieldForeground);
    }

    private void stopTableEditing() {
        if (jTable1.isEditing() && jTable1.getCellEditor() != null) {
            jTable1.getCellEditor().stopCellEditing();
        }
    }

    private void resetSaleForm() {
        stopTableEditing();
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        updatingTable = true;
        try {
            model.setRowCount(0);
        } finally {
            updatingTable = false;
        }
        rowQtyByBarcode.clear();
        txtBarcode.setText("");
        txtPay.setText("");
        txtChange.setText("0");
        txtChange.setForeground(defaultFieldForeground);
        loadLatestExchangeRate();
        loadDefaultCustomer();
        calculateTotals();
        txtBarcode.requestFocusInWindow();
    }

    private boolean isAutoIncrementColumn(String tableName, String columnName) throws SQLException {
        String sql = """
                SELECT EXTRA
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?
                """;
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, tableName);
            statement.setString(2, columnName);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    String extra = result.getString("EXTRA");
                    return extra != null && extra.toLowerCase(Locale.ROOT).contains("auto_increment");
                }
            }
        }
        return false;
    }

    private int nextNumericId(String tableName, String idColumn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(" + idColumn + "), 0) + 1 FROM " + tableName;
        try (PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                return result.getInt(1);
            }
            return 1;
        }
    }

    int saveSaleToDatabase(BigDecimal pay, BigDecimal change) throws SQLException {
        if (!ensureConnection()) {
            throw new SQLException("ບໍ່ສາມາດເຊື່ອມຕໍ່ຖານຂໍ້ມູນ MySQL ໄດ້");
        }
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        boolean salesAutoInc = isAutoIncrementColumn("sales", "sale_id");
        boolean detailAutoInc = isAutoIncrementColumn("sales_product", "id");

        String insertSaleSql = salesAutoInc
                ? "INSERT INTO sales (ex_id, cus_id, emp_id, subtotal, pay, money_change) VALUES (?, ?, ?, ?, ?, ?)"
                : "INSERT INTO sales (sale_id, ex_id, cus_id, emp_id, subtotal, pay, money_change) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String updateStockSql = "UPDATE product SET quantity = quantity - ? WHERE barcode = ? AND quantity >= ?";
        String insertDetailSql = detailAutoInc
                ? "INSERT INTO sales_product (sales_id, product_id, qty, price, total) VALUES (?, ?, ?, ?, ?)"
                : "INSERT INTO sales_product (id, sales_id, product_id, qty, price, total) VALUES (?, ?, ?, ?, ?, ?)";

        boolean previousAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try {
            int saleId;
            if (salesAutoInc) {
                try (PreparedStatement saleStmt = conn.prepareStatement(insertSaleSql, Statement.RETURN_GENERATED_KEYS)) {
                    saleStmt.setInt(1, exId);
                    saleStmt.setString(2, cusId);
                    saleStmt.setString(3, empId);
                    saleStmt.setBigDecimal(4, grandTotal);
                    saleStmt.setBigDecimal(5, pay);
                    saleStmt.setBigDecimal(6, change);
                    saleStmt.executeUpdate();
                    try (ResultSet keys = saleStmt.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("ບໍ່ສາມາດສ້າງລະຫັດບິນຂາຍໄດ້");
                        }
                        saleId = keys.getInt(1);
                    }
                }
            } else {
                saleId = nextNumericId("sales", "sale_id");
                try (PreparedStatement saleStmt = conn.prepareStatement(insertSaleSql)) {
                    saleStmt.setInt(1, saleId);
                    saleStmt.setInt(2, exId);
                    saleStmt.setString(3, cusId);
                    saleStmt.setString(4, empId);
                    saleStmt.setBigDecimal(5, grandTotal);
                    saleStmt.setBigDecimal(6, pay);
                    saleStmt.setBigDecimal(7, change);
                    saleStmt.executeUpdate();
                }
            }

            int nextDetailId = detailAutoInc ? 0 : nextNumericId("sales_product", "id");
            try (PreparedStatement stockStmt = conn.prepareStatement(updateStockSql);
                 PreparedStatement detailStmt = conn.prepareStatement(insertDetailSql)) {
                for (int i = 0; i < model.getRowCount(); i++) {
                    String barcode = String.valueOf(model.getValueAt(i, 0)).trim();
                    String productName = String.valueOf(model.getValueAt(i, 1)).trim();
                    int qty = Integer.parseInt(String.valueOf(model.getValueAt(i, 3)).replaceAll("[,\\s\\u00A0]", ""));
                    BigDecimal price = parseMoneyOrNull(String.valueOf(model.getValueAt(i, 4)));
                    BigDecimal lineTotal = parseMoneyOrNull(String.valueOf(model.getValueAt(i, 5)));
                    if (price == null || lineTotal == null) {
                        throw new SQLException("ຂໍ້ມູນລາຄາຂອງສິນຄ້າ " + productName + " ບໍ່ຖືກຕ້ອງ");
                    }

                    stockStmt.setInt(1, qty);
                    stockStmt.setString(2, barcode);
                    stockStmt.setInt(3, qty);
                    if (stockStmt.executeUpdate() == 0) {
                        throw new SQLException("ສິນຄ້າ " + productName + " (" + barcode + ") ໃນສະຕັອກບໍ່ພຽງພໍ");
                    }

                    if (detailAutoInc) {
                        detailStmt.setInt(1, saleId);
                        detailStmt.setString(2, barcode);
                        detailStmt.setInt(3, qty);
                        detailStmt.setBigDecimal(4, price);
                        detailStmt.setBigDecimal(5, lineTotal);
                    } else {
                        detailStmt.setInt(1, nextDetailId++);
                        detailStmt.setInt(2, saleId);
                        detailStmt.setString(3, barcode);
                        detailStmt.setInt(4, qty);
                        detailStmt.setBigDecimal(5, price);
                        detailStmt.setBigDecimal(6, lineTotal);
                    }
                    detailStmt.addBatch();
                }
                detailStmt.executeBatch();
            }

            conn.commit();
            return saleId;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // Ignore rollback failure so original exception surfaces.
            }
            throw e;
        } finally {
            try {
                conn.setAutoCommit(previousAutoCommit);
            } catch (SQLException ignored) {
                // Ignore auto-commit restore failure.
            }
        }
    }

    private BigDecimal parseMoneyOrNull(String text) {
        if (text == null) {
            return null;
        }
        String cleaned = text.replaceAll("[,\\s\\u00A0]", "");
        if (cleaned.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String formatMoney(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        DecimalFormat df = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.US));
        return df.format(value);
    }

    private String formatDecimal(BigDecimal value) {
        if (value == null) {
            return "0.00";
        }
        DecimalFormat df = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return df.format(value);
    }

    /**
     * This method is called from within the constructor to initialize the form. WARNING: Do NOT modify this code. The content of this method is always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        txtBarcode = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtCustomerName = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        txtPay = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtChange = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        txtTotal = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        txtBath_rate = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        txtDolar_rate = new javax.swing.JTextField();
        txtBath = new javax.swing.JTextField();
        txtDolar = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        btnPay = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        jTable1.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ບາໂຄດ", "ລາຍການ", "ຫົວໜ່ວຍ", "ຈຳນວນ", "ລາຄາຕໍ່ໜ່ວຍ", "ລາຄາລ່ວມ"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, true, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jLabel1.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel1.setText("ລະຫັດບາໂຄດ");

        txtBarcode.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel2.setText("ຊື່ລູກຄ້າ");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, -1, -1));

        txtCustomerName.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        txtCustomerName.addActionListener(this::txtCustomerNameActionPerformed);
        jPanel1.add(txtCustomerName, new org.netbeans.lib.awtextra.AbsoluteConstraints(56, 6, 203, -1));

        btnSearch.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        btnSearch.setText("ຄົ້ນຫາ");
        jPanel1.add(btnSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(265, 10, 91, -1));

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel3.setText("ຮັບເງິນ (Cash Received)");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, -1, -1));

        txtPay.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        txtPay.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtPay.addActionListener(this::txtPayActionPerformed);
        jPanel2.add(txtPay, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 300, -1));

        jLabel7.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel7.setText("ເງິນທ່ອນ (Change)");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, -1, -1));

        txtChange.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        txtChange.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtChange.addActionListener(this::txtChangeActionPerformed);
        jPanel2.add(txtChange, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 300, -1));

        jLabel15.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel15.setText("ກີບ");
        jPanel2.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 110, -1, -1));

        jLabel16.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel16.setText("ກີບ");
        jPanel2.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 40, -1, -1));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 280, 360, 150));

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtTotal.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        txtTotal.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTotal.addActionListener(this::txtTotalActionPerformed);
        jPanel3.add(txtTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 40, 180, -1));

        jLabel6.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel6.setText("ຍອດເງິນຕ້ອງຊຳລະ (GRAND TOTAL)");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 0, 280, -1));

        jLabel8.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel8.setText("ກີບ");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 40, -1, -1));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 360, 80));

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel10.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel10.setText("ບາດ");
        jPanel4.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, -1, -1));

        txtBath_rate.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        txtBath_rate.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtBath_rate.addActionListener(this::txtBath_rateActionPerformed);
        jPanel4.add(txtBath_rate, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 40, 130, -1));

        jLabel11.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel11.setText("ອັດຕາແລກປ່ຽນ (Exchange Rate)");
        jPanel4.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 0, 280, -1));

        jLabel12.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel12.setText("ບາດ");
        jPanel4.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, -1));

        txtDolar_rate.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        txtDolar_rate.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtDolar_rate.addActionListener(this::txtDolar_rateActionPerformed);
        jPanel4.add(txtDolar_rate, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 80, 130, -1));

        txtBath.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        txtBath.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtBath.addActionListener(this::txtBathActionPerformed);
        jPanel4.add(txtBath, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 40, 140, -1));

        txtDolar.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        txtDolar.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtDolar.addActionListener(this::txtDolarActionPerformed);
        jPanel4.add(txtDolar, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 80, 140, -1));

        jLabel13.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel13.setText("S");
        jPanel4.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 80, -1, -1));

        jLabel14.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        jLabel14.setText("B");
        jPanel4.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 40, -1, -1));

        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, 360, 120));

        btnPay.setBackground(new java.awt.Color(51, 255, 204));
        btnPay.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        btnPay.setForeground(new java.awt.Color(0, 51, 51));
        btnPay.setText("ຊຳລະ ແລະ ບັນທືກ");
        btnPay.addActionListener(this::btnPayActionPerformed);
        jPanel1.add(btnPay, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 440, 360, 40));

        btnDelete.setBackground(new java.awt.Color(255, 153, 153));
        btnDelete.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        btnDelete.setForeground(new java.awt.Color(255, 0, 0));
        btnDelete.setText("ລົບລາຍການທີ່ເລືອກ");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        btnCancel.setBackground(new java.awt.Color(153, 153, 153));
        btnCancel.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        btnCancel.setForeground(new java.awt.Color(51, 51, 51));
        btnCancel.setText("ຍົກເລິກ");
        btnCancel.addActionListener(this::btnCancelActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBarcode, javax.swing.GroupLayout.DEFAULT_SIZE, 379, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 243, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 378, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txtBarcode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(7, 7, 7))
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtCustomerNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCustomerNameActionPerformed
        openCustomerSearchDialog();
    }//GEN-LAST:event_txtCustomerNameActionPerformed

    private void txtPayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPayActionPerformed
        BigDecimal pay = parseMoneyOrNull(txtPay.getText());
        if (pay != null) {
            txtPay.setText(formatMoney(pay));
        }
        updateChange();
        btnPay.requestFocusInWindow();
    }//GEN-LAST:event_txtPayActionPerformed

    private void txtTotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalActionPerformed
        // Read-only grand total field.
    }//GEN-LAST:event_txtTotalActionPerformed

    private void txtChangeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtChangeActionPerformed
        // Read-only change field.
    }//GEN-LAST:event_txtChangeActionPerformed

    private void txtBath_rateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBath_rateActionPerformed
        // Read-only exchange rate field.
    }//GEN-LAST:event_txtBath_rateActionPerformed

    private void txtDolar_rateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDolar_rateActionPerformed
        // Read-only exchange rate field.
    }//GEN-LAST:event_txtDolar_rateActionPerformed

    private void txtBathActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBathActionPerformed
        // Read-only converted Bath field.
    }//GEN-LAST:event_txtBathActionPerformed

    private void txtDolarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDolarActionPerformed
        // Read-only converted Dollar field.
    }//GEN-LAST:event_txtDolarActionPerformed

    private void btnPayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPayActionPerformed
        stopTableEditing();
        if (!ensureConnection()) {
            JOptionPane.showMessageDialog(this, "ບໍ່ສາມາດເຊື່ອມຕໍ່ຖານຂໍ້ມູນ MySQL ໄດ້", "ຜິດພາດ", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (jTable1.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "ກະລຸນາເພີ່ມສິນຄ້າກ່ອນຊຳລະເງິນ", "ແຈ້ງເຕືອນ", JOptionPane.WARNING_MESSAGE);
            txtBarcode.requestFocusInWindow();
            return;
        }
        if (empId.isBlank()) {
            JOptionPane.showMessageDialog(this, "ບໍ່ພົບລະຫັດພະນັກງານຜູ້ຂາຍ", "ຜິດພາດ", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (exId <= 0) {
            loadLatestExchangeRate();
        }
        if (exId <= 0) {
            JOptionPane.showMessageDialog(this, "ບໍ່ພົບຂໍ້ມູນອັດຕາແລກປ່ຽນໃນຖານຂໍ້ມູນ", "ຜິດພາດ", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (cusId.isBlank()) {
            loadDefaultCustomer();
        }
        if (cusId.isBlank()) {
            JOptionPane.showMessageDialog(this, "ກະລຸນາເລືອກລູກຄ້າກ່ອນຊຳລະເງິນ", "ແຈ້ງເຕືອນ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal initialPay = parseMoneyOrNull(txtPay.getText());
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        List<Object[]> cartItems = new ArrayList<>(model.getRowCount());
        for (int i = 0; i < model.getRowCount(); i++) {
            cartItems.add(new Object[]{
                model.getValueAt(i, 1),
                model.getValueAt(i, 2),
                model.getValueAt(i, 3),
                model.getValueAt(i, 4),
                model.getValueAt(i, 5)
            });
        }

        Window ancestor = SwingUtilities.getWindowAncestor(this);
        java.awt.Frame parentFrame = ancestor instanceof java.awt.Frame f ? f : null;

        DialogPay dia = new DialogPay(
                parentFrame,
                true,
                cusDisplayName,
                empId,
                cartItems,
                grandTotal,
                bathRate,
                dolarRate,
                initialPay
        );
        dia.setVisible(true);
        if (!dia.isConfirmed()) {
            return;
        }

        BigDecimal pay = dia.getPaidAmount();
        BigDecimal change = dia.getChangeAmount();
        txtPay.setText(formatMoney(pay));
        updateChange();

        try {
            int saleId = saveSaleToDatabase(pay, change);
            if (dia.isPrintReceipt()) {
                DialogPay.showReceiptDialog(
                        parentFrame,
                        saleId,
                        cusDisplayName,
                        empId,
                        cartItems,
                        grandTotal,
                        pay,
                        change
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "ຊຳລະ ແລະ ບັນທຶກການຂາຍສຳເລັດ!\nລະຫັດບິນ: " + saleId
                        + "\nຍອດລວມ: " + formatMoney(grandTotal) + " ກີບ"
                        + "\nຮັບເງິນ: " + formatMoney(pay) + " ກີບ"
                        + "\nເງິນທ່ອນ: " + formatMoney(change) + " ກີບ",
                        "ສຳເລັດ",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
            resetSaleForm();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "ບັນທຶກບໍ່ສຳເລັດ", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnPayActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        stopTableEditing();
        int row = jTable1.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "ກະລຸນາເລືອກລາຍການທີ່ຕ້ອງການລົບ", "ແຈ້ງເຕືອນ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        String barcode = String.valueOf(model.getValueAt(row, 0)).trim();
        rowQtyByBarcode.remove(barcode);
        updatingTable = true;
        try {
            model.removeRow(row);
        } finally {
            updatingTable = false;
        }
        calculateTotals();
        txtBarcode.requestFocusInWindow();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        stopTableEditing();
        if (jTable1.getRowCount() > 0) {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "ທ່ານຕ້ອງການຍົກເລີກລາຍການຂາຍທັງໝົດ ຫຼື ບໍ່?",
                    "ຢືນຢັນ",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }
        resetSaleForm();
    }//GEN-LAST:event_btnCancelActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnPay;
    private javax.swing.JButton btnSearch;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField txtBarcode;
    private javax.swing.JTextField txtBath;
    private javax.swing.JTextField txtBath_rate;
    private javax.swing.JTextField txtChange;
    private javax.swing.JTextField txtCustomerName;
    private javax.swing.JTextField txtDolar;
    private javax.swing.JTextField txtDolar_rate;
    private javax.swing.JTextField txtPay;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables
}
