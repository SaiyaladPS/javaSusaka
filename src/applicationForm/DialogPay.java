/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package applicationForm;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import config.ThemeConfig;
import includeClass.TableColumnAligner;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Acer_Nitro5
 */
public class DialogPay extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DialogPay.class.getName());
    private static final DateTimeFormatter RECEIPT_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private BigDecimal grandTotal = BigDecimal.ZERO;
    private BigDecimal bathRate = BigDecimal.ZERO;
    private BigDecimal dolarRate = BigDecimal.ZERO;
    private BigDecimal paidAmount = BigDecimal.ZERO;
    private BigDecimal changeAmount = BigDecimal.ZERO;
    private boolean confirmed = false;
    private boolean printReceipt = false;

    private DefaultTableModel itemsModel;
    private Color defaultChangeForeground;

    /**
     * Creates new form DialogPay
     */
    public DialogPay(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        configureRuntimeBehavior();
        setLocationRelativeTo(parent);
    }

    public DialogPay(java.awt.Frame parent, boolean modal,
                     String customerName,
                     String employeeId,
                     List<Object[]> cartItems,
                     BigDecimal grandTotal,
                     BigDecimal bathRate,
                     BigDecimal dolarRate,
                     BigDecimal initialPay) {
        this(parent, modal);
        setSaleData(customerName, employeeId, cartItems, grandTotal, bathRate, dolarRate, initialPay);
        setLocationRelativeTo(parent);
    }

    private void configureRuntimeBehavior() {
        itemsModel = (DefaultTableModel) tblItems.getModel();
        tblItems.setRowHeight(28);
        tblItems.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableColumnAligner.alignCenter(tblItems, 1, 2);
        TableColumnAligner.alignRight(tblItems, 3, 4);

        lblDateValue.setText("ວັນທີ: " + LocalDateTime.now().format(RECEIPT_DATE_FORMAT));

        txtCashReceived.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ປ້ອນຈຳນວນເງິນທີ່ຮັບ (ກີບ)");
        txtCashReceived.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);

        defaultChangeForeground = txtCashChange.getForeground();

        btnCancel.setIcon(new FlatSVGIcon("images_svg/cancel.svg", 16, 16));
        btnConfirmPrint.setIcon(new FlatSVGIcon("images_svg/print.svg", 16, 16));
        btnConfirm.setIcon(new FlatSVGIcon("images_svg/done.svg", 16, 16));

        txtCashReceived.getDocument().addDocumentListener(new DocumentListener() {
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

        txtCashReceived.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                BigDecimal pay = parseMoneyOrNull(txtCashReceived.getText());
                if (pay != null) {
                    txtCashReceived.setText(formatMoney(pay));
                }
            }
        });

        txtCashReceived.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (c == KeyEvent.VK_BACK_SPACE || c == KeyEvent.VK_DELETE || c == KeyEvent.VK_ENTER) {
                    return;
                }
                if (c == '.' && txtCashReceived.getText().contains(".")) {
                    e.consume();
                    return;
                }
                if (!(Character.isDigit(c) || c == '.' || c == ',')) {
                    e.consume();
                }
            }
        });

        getRootPane().registerKeyboardAction(
                e -> {
                    confirmed = false;
                    dispose();
                },
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void appendDigits(String digits) {
        String raw = txtCashReceived.getText().replaceAll("[,\\s\\u00A0]", "");
        if (raw.length() + digits.length() > 12) {
            return;
        }
        if (raw.contains(".")) {
            txtCashReceived.setText(raw + digits);
        } else if (raw.isEmpty() || "0".equals(raw)) {
            if ("0".equals(digits) || "000".equals(digits)) {
                txtCashReceived.setText("0");
            } else {
                txtCashReceived.setText(formatMoney(new BigDecimal(digits)));
            }
        } else {
            txtCashReceived.setText(formatMoney(new BigDecimal(raw + digits)));
        }
        txtCashReceived.requestFocusInWindow();
    }

    private void backspaceCash() {
        String raw = txtCashReceived.getText().replaceAll("[,\\s\\u00A0]", "");
        if (raw.isEmpty()) {
            return;
        }
        String next = raw.substring(0, raw.length() - 1);
        if (next.isEmpty()) {
            txtCashReceived.setText("");
        } else if (next.contains(".")) {
            txtCashReceived.setText(next);
        } else {
            txtCashReceived.setText(formatMoney(new BigDecimal(next)));
        }
        txtCashReceived.requestFocusInWindow();
    }

    private void addQuickCash(long amount) {
        BigDecimal current = parseMoneyOrNull(txtCashReceived.getText());
        if (current == null) {
            current = BigDecimal.ZERO;
        }
        txtCashReceived.setText(formatMoney(current.add(BigDecimal.valueOf(amount))));
        txtCashReceived.requestFocusInWindow();
    }

    public void setSaleData(String customerName,
                            String employeeId,
                            List<Object[]> cartItems,
                            BigDecimal grandTotal,
                            BigDecimal bathRate,
                            BigDecimal dolarRate,
                            BigDecimal initialPay) {
        this.grandTotal = grandTotal == null ? BigDecimal.ZERO : grandTotal;
        this.bathRate = bathRate == null ? BigDecimal.ZERO : bathRate;
        this.dolarRate = dolarRate == null ? BigDecimal.ZERO : dolarRate;
        this.paidAmount = BigDecimal.ZERO;
        this.changeAmount = BigDecimal.ZERO;
        this.confirmed = false;
        this.printReceipt = false;

        lblCustomerValue.setText("ລູກຄ້າ: " + (customerName == null || customerName.isBlank() ? "-" : customerName.trim()));
        lblEmpValue.setText("ພະນັກງານ: " + (employeeId == null || employeeId.isBlank() ? "-" : employeeId.trim()));
        lblDateValue.setText("ວັນທີ: " + LocalDateTime.now().format(RECEIPT_DATE_FORMAT));

        itemsModel.setRowCount(0);
        if (cartItems != null) {
            for (Object[] row : cartItems) {
                itemsModel.addRow(row);
            }
        }

        lblTotalKip.setText(formatMoney(this.grandTotal) + " ກີບ");
        if (this.bathRate.signum() > 0) {
            BigDecimal bathValue = this.grandTotal.divide(this.bathRate, 2, RoundingMode.HALF_UP);
            lblTotalBath.setText(formatDecimal(bathValue) + " B");
        } else {
            lblTotalBath.setText("0.00 B");
        }
        if (this.dolarRate.signum() > 0) {
            BigDecimal dolarValue = this.grandTotal.divide(this.dolarRate, 2, RoundingMode.HALF_UP);
            lblTotalDolar.setText(formatDecimal(dolarValue) + " $");
        } else {
            lblTotalDolar.setText("0.00 $");
        }

        if (initialPay != null && initialPay.signum() > 0) {
            txtCashReceived.setText(formatMoney(initialPay));
        } else {
            txtCashReceived.setText("");
        }
        updateChange();
        SwingUtilities.invokeLater(() -> txtCashReceived.requestFocusInWindow());
    }

    private void updateChange() {
        BigDecimal pay = parseMoneyOrNull(txtCashReceived.getText());
        if (pay == null) {
            txtCashChange.setText("0");
            txtCashChange.setForeground(defaultChangeForeground);
            return;
        }
        BigDecimal change = pay.subtract(grandTotal);
        txtCashChange.setText(formatMoney(change));
        if (change.signum() < 0) {
            txtCashChange.setForeground(Color.RED);
        } else {
            txtCashChange.setForeground(new Color(0, 128, 64));
        }
    }

    private void confirmPayment(boolean withPrint) {
        BigDecimal pay = parseMoneyOrNull(txtCashReceived.getText());
        if (pay == null || pay.compareTo(grandTotal) < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "ຈຳນວນເງິນທີ່ຮັບຕ້ອງບໍ່ໜ້ອຍກວ່າຍອດເງິນຕ້ອງຊຳລະ",
                    "ແຈ້ງເຕືອນ",
                    JOptionPane.WARNING_MESSAGE
            );
            txtCashReceived.requestFocusInWindow();
            txtCashReceived.selectAll();
            return;
        }
        this.paidAmount = pay;
        this.changeAmount = pay.subtract(grandTotal);
        this.printReceipt = withPrint;
        this.confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public boolean isPrintReceipt() {
        return printReceipt;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public BigDecimal getChangeAmount() {
        return changeAmount;
    }

    public static void showReceiptDialog(java.awt.Frame parent,
                                         int saleId,
                                         String customerName,
                                         String employeeId,
                                         List<Object[]> cartItems,
                                         BigDecimal grandTotal,
                                         BigDecimal pay,
                                         BigDecimal change) {
        JDialog receiptDialog = new JDialog(parent, "ໃບບິນຮັບເງິນ #" + saleId, true);
        receiptDialog.setSize(420, 520);
        receiptDialog.setLocationRelativeTo(parent);
        receiptDialog.setLayout(new BorderLayout(8, 8));

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("              ໃບບິນຮັບເງິນ\n");
        sb.append("========================================\n");
        sb.append("ເລກທີບິນ: #").append(saleId).append("\n");
        sb.append("ວັນທີ: ").append(LocalDateTime.now().format(RECEIPT_DATE_FORMAT)).append("\n");
        sb.append("ລູກຄ້າ: ").append(customerName == null || customerName.isBlank() ? "-" : customerName).append("\n");
        sb.append("ພະນັກງານ: ").append(employeeId == null || employeeId.isBlank() ? "-" : employeeId).append("\n");
        sb.append("----------------------------------------\n");
        if (cartItems != null) {
            for (Object[] item : cartItems) {
                String name = String.valueOf(item[0]);
                String unit = String.valueOf(item[1]);
                String qty = String.valueOf(item[2]);
                String price = String.valueOf(item[3]);
                String total = String.valueOf(item[4]);
                sb.append(name).append(" (").append(unit).append(")\n");
                sb.append("   ").append(qty).append(" x ").append(price).append(" = ").append(total).append(" ກີບ\n");
            }
        }
        sb.append("----------------------------------------\n");
        sb.append("ຍອດລວມ:    ").append(formatMoneyStatic(grandTotal)).append(" ກີບ\n");
        sb.append("ຮັບເງິນ:     ").append(formatMoneyStatic(pay)).append(" ກີບ\n");
        sb.append("ເງິນທ່ອນ:   ").append(formatMoneyStatic(change)).append(" ກີບ\n");
        sb.append("========================================\n");
        sb.append("           ຂໍຂອບໃຈທີ່ໃຊ້ບໍລິການ\n");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new Font("Lao_SomVang", Font.PLAIN, 13));
        textArea.setEditable(false);
        textArea.setMargin(new Insets(12, 14, 12, 14));

        JButton btnPrint = new JButton("ພິມໃບບິນ");
        btnPrint.setFont(new Font("Lao_SomVang", Font.PLAIN, 13));
        btnPrint.setIcon(new FlatSVGIcon("images_svg/print.svg", 16, 16));
        btnPrint.addActionListener(e -> {
            try {
                textArea.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(receiptDialog, ex.getMessage(), "ຜິດພາດ", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnClose = new JButton("ປິດ");
        btnClose.setFont(new Font("Lao_SomVang", Font.PLAIN, 13));
        btnClose.addActionListener(e -> receiptDialog.dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        btnPanel.add(btnPrint);
        btnPanel.add(btnClose);

        receiptDialog.add(new JScrollPane(textArea), BorderLayout.CENTER);
        receiptDialog.add(btnPanel, BorderLayout.SOUTH);
        receiptDialog.setVisible(true);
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
        return formatMoneyStatic(value);
    }

    private static String formatMoneyStatic(BigDecimal value) {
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
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblCustomerValue = new javax.swing.JLabel();
        lblEmpValue = new javax.swing.JLabel();
        lblDateValue = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblItems = new javax.swing.JTable();
        panelTotal = new javax.swing.JPanel();
        lblTotalKip = new javax.swing.JLabel();
        lblTotalBath = new javax.swing.JLabel();
        lblTotalDolar = new javax.swing.JLabel();
        panelPay = new javax.swing.JPanel();
        lblCash = new javax.swing.JLabel();
        txtCashReceived = new javax.swing.JTextField();
        btnNum7 = new javax.swing.JButton();
        btnNum8 = new javax.swing.JButton();
        btnNum9 = new javax.swing.JButton();
        btnNum4 = new javax.swing.JButton();
        btnNum5 = new javax.swing.JButton();
        btnNum6 = new javax.swing.JButton();
        btnNum1 = new javax.swing.JButton();
        btnNum2 = new javax.swing.JButton();
        btnNum3 = new javax.swing.JButton();
        btnNum0 = new javax.swing.JButton();
        btnNum000 = new javax.swing.JButton();
        btnBackspace = new javax.swing.JButton();
        btnExact = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnAdd10k = new javax.swing.JButton();
        btnAdd20k = new javax.swing.JButton();
        btnAdd50k = new javax.swing.JButton();
        btnAdd100k = new javax.swing.JButton();
        btnAdd200k = new javax.swing.JButton();
        btnAdd500k = new javax.swing.JButton();
        lblChange = new javax.swing.JLabel();
        txtCashChange = new javax.swing.JTextField();
        btnCancel = new javax.swing.JButton();
        btnConfirmPrint = new javax.swing.JButton();
        btnConfirm = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("ຊຳລະເງິນ (Payment)");
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        mainPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTitle.setFont(new java.awt.Font("Lao_SomVang", 1, 18)); // NOI18N
        lblTitle.setText("ຢືນຢັນການຊຳລະເງິນ");
        mainPanel.add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 10, 300, 28));

        lblCustomerValue.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        lblCustomerValue.setText("ລູກຄ້າ: -");
        mainPanel.add(lblCustomerValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 42, 220, 22));

        lblEmpValue.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        lblEmpValue.setText("ພະນັກງານ: -");
        mainPanel.add(lblEmpValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(244, 42, 180, 22));

        lblDateValue.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        lblDateValue.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblDateValue.setText("ວັນທີ: -");
        mainPanel.add(lblDateValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 42, 214, 22));

        tblItems.setFont(new java.awt.Font("Lao_SomVang", 0, 12)); // NOI18N
        tblItems.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ລາຍການ", "ຫົວໜ່ວຍ", "ຈຳນວນ", "ລາຄາ", "ລວມ"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblItems);

        mainPanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 70, 628, 115));

        panelTotal.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "ຍອດເງິນຕ້ອງຊຳລະ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Lao_SomVang", 0, 14))); // NOI18N
        panelTotal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTotalKip.setFont(new java.awt.Font("Lao_SomVang", 1, 22)); // NOI18N
        lblTotalKip.setForeground(new java.awt.Color(0, 102, 204));
        lblTotalKip.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotalKip.setText("0 ກີບ");
        panelTotal.add(lblTotalKip, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 22, 592, 32));

        lblTotalBath.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblTotalBath.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotalBath.setText("0.00 B");
        panelTotal.add(lblTotalBath, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 56, 135, 22));

        lblTotalDolar.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblTotalDolar.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotalDolar.setText("0.00 $");
        panelTotal.add(lblTotalDolar, new org.netbeans.lib.awtextra.AbsoluteConstraints(477, 56, 135, 22));

        mainPanel.add(panelTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 193, 628, 86));

        panelPay.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "ການຮັບເງິນ ແລະ ເງິນທ່ອນ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Lao_SomVang", 0, 14))); // NOI18N
        panelPay.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblCash.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblCash.setText("ຮັບເງິນ (ກີບ):");
        panelPay.add(lblCash, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 30, 115, 28));

        txtCashReceived.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        txtCashReceived.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCashReceived.addActionListener(this::txtCashReceivedActionPerformed);
        panelPay.add(txtCashReceived, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 26, 477, 34));

        btnNum7.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        btnNum7.setText("7");
        btnNum7.setFocusable(false);
        btnNum7.addActionListener(this::btnNum7ActionPerformed);
        panelPay.add(btnNum7, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 70, 104, 36));

        btnNum8.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        btnNum8.setText("8");
        btnNum8.setFocusable(false);
        btnNum8.addActionListener(this::btnNum8ActionPerformed);
        panelPay.add(btnNum8, new org.netbeans.lib.awtextra.AbsoluteConstraints(126, 70, 104, 36));

        btnNum9.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        btnNum9.setText("9");
        btnNum9.setFocusable(false);
        btnNum9.addActionListener(this::btnNum9ActionPerformed);
        panelPay.add(btnNum9, new org.netbeans.lib.awtextra.AbsoluteConstraints(238, 70, 104, 36));

        btnNum4.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        btnNum4.setText("4");
        btnNum4.setFocusable(false);
        btnNum4.addActionListener(this::btnNum4ActionPerformed);
        panelPay.add(btnNum4, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 112, 104, 36));

        btnNum5.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        btnNum5.setText("5");
        btnNum5.setFocusable(false);
        btnNum5.addActionListener(this::btnNum5ActionPerformed);
        panelPay.add(btnNum5, new org.netbeans.lib.awtextra.AbsoluteConstraints(126, 112, 104, 36));

        btnNum6.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        btnNum6.setText("6");
        btnNum6.setFocusable(false);
        btnNum6.addActionListener(this::btnNum6ActionPerformed);
        panelPay.add(btnNum6, new org.netbeans.lib.awtextra.AbsoluteConstraints(238, 112, 104, 36));

        btnNum1.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        btnNum1.setText("1");
        btnNum1.setFocusable(false);
        btnNum1.addActionListener(this::btnNum1ActionPerformed);
        panelPay.add(btnNum1, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 154, 104, 36));

        btnNum2.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        btnNum2.setText("2");
        btnNum2.setFocusable(false);
        btnNum2.addActionListener(this::btnNum2ActionPerformed);
        panelPay.add(btnNum2, new org.netbeans.lib.awtextra.AbsoluteConstraints(126, 154, 104, 36));

        btnNum3.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        btnNum3.setText("3");
        btnNum3.setFocusable(false);
        btnNum3.addActionListener(this::btnNum3ActionPerformed);
        panelPay.add(btnNum3, new org.netbeans.lib.awtextra.AbsoluteConstraints(238, 154, 104, 36));

        btnNum0.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        btnNum0.setText("0");
        btnNum0.setFocusable(false);
        btnNum0.addActionListener(this::btnNum0ActionPerformed);
        panelPay.add(btnNum0, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 196, 104, 36));

        btnNum000.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        btnNum000.setText("000");
        btnNum000.setFocusable(false);
        btnNum000.addActionListener(this::btnNum000ActionPerformed);
        panelPay.add(btnNum000, new org.netbeans.lib.awtextra.AbsoluteConstraints(126, 196, 104, 36));

        btnBackspace.setBackground(new java.awt.Color(255, 224, 224));
        btnBackspace.setFont(new java.awt.Font("Lao_SomVang", 1, 14)); // NOI18N
        btnBackspace.setForeground(new java.awt.Color(180, 30, 30));
        btnBackspace.setText("ລົບ");
        btnBackspace.setFocusable(false);
        btnBackspace.addActionListener(this::btnBackspaceActionPerformed);
        panelPay.add(btnBackspace, new org.netbeans.lib.awtextra.AbsoluteConstraints(238, 196, 104, 36));

        btnExact.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        btnExact.setText("ພໍດີ");
        btnExact.setFocusable(false);
        btnExact.addActionListener(this::btnExactActionPerformed);
        panelPay.add(btnExact, new org.netbeans.lib.awtextra.AbsoluteConstraints(358, 70, 123, 36));

        btnClear.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        btnClear.setText("ລ້າງ");
        btnClear.setFocusable(false);
        btnClear.addActionListener(this::btnClearActionPerformed);
        panelPay.add(btnClear, new org.netbeans.lib.awtextra.AbsoluteConstraints(489, 70, 123, 36));

        btnAdd10k.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        btnAdd10k.setText("+10,000");
        btnAdd10k.setFocusable(false);
        btnAdd10k.addActionListener(this::btnAdd10kActionPerformed);
        panelPay.add(btnAdd10k, new org.netbeans.lib.awtextra.AbsoluteConstraints(358, 112, 123, 36));

        btnAdd20k.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        btnAdd20k.setText("+20,000");
        btnAdd20k.setFocusable(false);
        btnAdd20k.addActionListener(this::btnAdd20kActionPerformed);
        panelPay.add(btnAdd20k, new org.netbeans.lib.awtextra.AbsoluteConstraints(489, 112, 123, 36));

        btnAdd50k.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        btnAdd50k.setText("+50,000");
        btnAdd50k.setFocusable(false);
        btnAdd50k.addActionListener(this::btnAdd50kActionPerformed);
        panelPay.add(btnAdd50k, new org.netbeans.lib.awtextra.AbsoluteConstraints(358, 154, 123, 36));

        btnAdd100k.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        btnAdd100k.setText("+100,000");
        btnAdd100k.setFocusable(false);
        btnAdd100k.addActionListener(this::btnAdd100kActionPerformed);
        panelPay.add(btnAdd100k, new org.netbeans.lib.awtextra.AbsoluteConstraints(489, 154, 123, 36));

        btnAdd200k.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        btnAdd200k.setText("+200,000");
        btnAdd200k.setFocusable(false);
        btnAdd200k.addActionListener(this::btnAdd200kActionPerformed);
        panelPay.add(btnAdd200k, new org.netbeans.lib.awtextra.AbsoluteConstraints(358, 196, 123, 36));

        btnAdd500k.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        btnAdd500k.setText("+500,000");
        btnAdd500k.setFocusable(false);
        btnAdd500k.addActionListener(this::btnAdd500kActionPerformed);
        panelPay.add(btnAdd500k, new org.netbeans.lib.awtextra.AbsoluteConstraints(489, 196, 123, 36));

        lblChange.setFont(new java.awt.Font("Lao_SomVang", 0, 14)); // NOI18N
        lblChange.setText("ເງິນທ່ອນ (ກີບ):");
        panelPay.add(lblChange, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 248, 115, 28));

        txtCashChange.setEditable(false);
        txtCashChange.setFont(new java.awt.Font("Lao_SomVang", 1, 16)); // NOI18N
        txtCashChange.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCashChange.setText("0");
        panelPay.add(txtCashChange, new org.netbeans.lib.awtextra.AbsoluteConstraints(135, 244, 477, 34));

        mainPanel.add(panelPay, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 287, 628, 294));

        btnCancel.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        btnCancel.setText("ຍົກເລີກ");
        btnCancel.addActionListener(this::btnCancelActionPerformed);
        mainPanel.add(btnCancel, new org.netbeans.lib.awtextra.AbsoluteConstraints(164, 591, 120, 38));

        btnConfirmPrint.setFont(new java.awt.Font("Lao_SomVang", 0, 13)); // NOI18N
        btnConfirmPrint.setText("ບັນທຶກ ແລະ ພິມໃບບິນ");
        btnConfirmPrint.addActionListener(this::btnConfirmPrintActionPerformed);
        mainPanel.add(btnConfirmPrint, new org.netbeans.lib.awtextra.AbsoluteConstraints(292, 591, 178, 38));

        btnConfirm.setBackground(new java.awt.Color(51, 255, 204));
        btnConfirm.setFont(new java.awt.Font("Lao_SomVang", 1, 13)); // NOI18N
        btnConfirm.setForeground(new java.awt.Color(0, 51, 51));
        btnConfirm.setText("ຢືນຢັນ ແລະ ບັນທຶກ");
        btnConfirm.addActionListener(this::btnConfirmActionPerformed);
        mainPanel.add(btnConfirm, new org.netbeans.lib.awtextra.AbsoluteConstraints(478, 591, 166, 38));

        getContentPane().add(mainPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 660, 645));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txtCashReceivedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCashReceivedActionPerformed
        confirmPayment(false);
    }//GEN-LAST:event_txtCashReceivedActionPerformed

    private void btnNum7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNum7ActionPerformed
        appendDigits("7");
    }//GEN-LAST:event_btnNum7ActionPerformed

    private void btnNum8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNum8ActionPerformed
        appendDigits("8");
    }//GEN-LAST:event_btnNum8ActionPerformed

    private void btnNum9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNum9ActionPerformed
        appendDigits("9");
    }//GEN-LAST:event_btnNum9ActionPerformed

    private void btnNum4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNum4ActionPerformed
        appendDigits("4");
    }//GEN-LAST:event_btnNum4ActionPerformed

    private void btnNum5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNum5ActionPerformed
        appendDigits("5");
    }//GEN-LAST:event_btnNum5ActionPerformed

    private void btnNum6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNum6ActionPerformed
        appendDigits("6");
    }//GEN-LAST:event_btnNum6ActionPerformed

    private void btnNum1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNum1ActionPerformed
        appendDigits("1");
    }//GEN-LAST:event_btnNum1ActionPerformed

    private void btnNum2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNum2ActionPerformed
        appendDigits("2");
    }//GEN-LAST:event_btnNum2ActionPerformed

    private void btnNum3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNum3ActionPerformed
        appendDigits("3");
    }//GEN-LAST:event_btnNum3ActionPerformed

    private void btnNum0ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNum0ActionPerformed
        appendDigits("0");
    }//GEN-LAST:event_btnNum0ActionPerformed

    private void btnNum000ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNum000ActionPerformed
        appendDigits("000");
    }//GEN-LAST:event_btnNum000ActionPerformed

    private void btnBackspaceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackspaceActionPerformed
        backspaceCash();
    }//GEN-LAST:event_btnBackspaceActionPerformed

    private void btnExactActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExactActionPerformed
        txtCashReceived.setText(formatMoney(grandTotal));
        txtCashReceived.requestFocusInWindow();
    }//GEN-LAST:event_btnExactActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        txtCashReceived.setText("");
        txtCashReceived.requestFocusInWindow();
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnAdd10kActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd10kActionPerformed
        addQuickCash(10_000);
    }//GEN-LAST:event_btnAdd10kActionPerformed

    private void btnAdd20kActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd20kActionPerformed
        addQuickCash(20_000);
    }//GEN-LAST:event_btnAdd20kActionPerformed

    private void btnAdd50kActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd50kActionPerformed
        addQuickCash(50_000);
    }//GEN-LAST:event_btnAdd50kActionPerformed

    private void btnAdd100kActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd100kActionPerformed
        addQuickCash(100_000);
    }//GEN-LAST:event_btnAdd100kActionPerformed

    private void btnAdd200kActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd200kActionPerformed
        addQuickCash(200_000);
    }//GEN-LAST:event_btnAdd200kActionPerformed

    private void btnAdd500kActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd500kActionPerformed
        addQuickCash(500_000);
    }//GEN-LAST:event_btnAdd500kActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        confirmed = false;
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnConfirmPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmPrintActionPerformed
        confirmPayment(true);
    }//GEN-LAST:event_btnConfirmPrintActionPerformed

    private void btnConfirmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmActionPerformed
        confirmPayment(false);
    }//GEN-LAST:event_btnConfirmActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        ThemeConfig.config();

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(() -> {
            DialogPay dialog = new DialogPay(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd100k;
    private javax.swing.JButton btnAdd10k;
    private javax.swing.JButton btnAdd200k;
    private javax.swing.JButton btnAdd20k;
    private javax.swing.JButton btnAdd500k;
    private javax.swing.JButton btnAdd50k;
    private javax.swing.JButton btnBackspace;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnConfirm;
    private javax.swing.JButton btnConfirmPrint;
    private javax.swing.JButton btnExact;
    private javax.swing.JButton btnNum0;
    private javax.swing.JButton btnNum000;
    private javax.swing.JButton btnNum1;
    private javax.swing.JButton btnNum2;
    private javax.swing.JButton btnNum3;
    private javax.swing.JButton btnNum4;
    private javax.swing.JButton btnNum5;
    private javax.swing.JButton btnNum6;
    private javax.swing.JButton btnNum7;
    private javax.swing.JButton btnNum8;
    private javax.swing.JButton btnNum9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCash;
    private javax.swing.JLabel lblChange;
    private javax.swing.JLabel lblCustomerValue;
    private javax.swing.JLabel lblDateValue;
    private javax.swing.JLabel lblEmpValue;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTotalBath;
    private javax.swing.JLabel lblTotalDolar;
    private javax.swing.JLabel lblTotalKip;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel panelPay;
    private javax.swing.JPanel panelTotal;
    private javax.swing.JTable tblItems;
    private javax.swing.JTextField txtCashChange;
    private javax.swing.JTextField txtCashReceived;
    // End of variables declaration//GEN-END:variables
}
