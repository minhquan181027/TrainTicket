package view;

import model.User;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URL;
import java.util.Calendar;
import java.util.Date;
import javax.swing.table.TableCellRenderer;

public class UserView extends JFrame {
    private User currentUser;
    private DefaultTableModel model,modelHistory;
    private JComboBox<String> cbFrom, cbTo , cbBank;
    private JSpinner spDate, spQuantity;
    private JButton btnSearch, btnBook, btnCancel, btnLogout, btnConfirm, btnPrint , btnConfirmPayment, btnCancelPayment;
    private JTable table,tableHistory;
    private JTextField txtName, txtPhone, txtTicketQty , txtAccNumber ;
    private JPasswordField txtOTP, txtPassword;
    private JLabel lblInfo,lblTotal;
    private JPanel Payment;

    private String[] cities = {
            "Hà Nội", "Hải Phòng","Nghệ An", "Huế",
            "Đà Nẵng", "Nha Trang",
            "Sài Gòn", "Cần Thơ", "Cà Mau"
    };

    private final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private final Font TITLE_FONT = new Font("Arial", Font.BOLD, 14);
    private final Font NORMAL_FONT = new Font("Arial", Font.PLAIN, 12);

    public JTable getTable() { return table; }
    public JTable getTableHistory() {return tableHistory;}
    public JComboBox<String> getCbFrom() { return cbFrom; }
    public JComboBox<String> getCbTo() { return cbTo; }
    public JComboBox<String> getCbBank(){ return  cbBank; }
    public JSpinner getSpDate() { return spDate; }
    public JSpinner getSpQuantity() { return spQuantity; }
    public JButton getBtnBook() { return btnBook; }
    public JButton getBtnCancel() { return btnCancel; }
    public JButton getBtnLogout() { return btnLogout; }
    public JButton getBtnSearch() { return btnSearch; }
    public JButton getBtnConfirm() { return btnConfirm; }
    public JButton getBtnPrint() {return btnPrint;}
    public JButton getBtnConfirmPayment() {return btnConfirmPayment;}
    public JButton getBtnCancelPayment(){ return btnCancelPayment;}
    public JTextField getTxtName() { return txtName; }
    public JTextField getTxtPhone() {return txtPhone;}
    public JTextField getTxtAccNumber(){ return txtAccNumber; }
    public JPasswordField getTxtOTP(){ return  txtOTP; }
    public JPasswordField getTxtPassword(){ return txtPassword; }
    public DefaultTableModel getModel(){ return  model;}
    public  DefaultTableModel getModelHistory(){ return  modelHistory;}
    public JLabel getLblInfo() {return lblInfo;}
    public JLabel getLblTotal(){ return  lblTotal;}
    public String[] getCities(){ return  cities;}
    public JPanel getPayment(){ return  Payment;}

    public UserView(User user) {
        currentUser=user;
        setTitle("Hệ thống đặt vé tàu hỏa");
        setSize(1500, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));
        getContentPane().setBackground(Color.WHITE);

        URL url1 = UserView.class.getResource("train2.png");
        Image trainimg2 = Toolkit.getDefaultToolkit().createImage(url1);
        this.setIconImage(trainimg2);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                leftPanel(),
                rightPanel()
        );

        splitPane.setDividerLocation(700);
        splitPane.setResizeWeight(0.6);
        splitPane.setDividerSize(10);

        JPanel HomePanel= new JPanel(new BorderLayout());
        HomePanel.add(createTopMenu(), BorderLayout.NORTH);
        HomePanel.add(splitPane,BorderLayout.CENTER);

        Payment= PaymentPanel();
        Payment.setVisible(false);

        JLayeredPane layeredPane= new JLayeredPane();
        layeredPane.setLayout(null);

        layeredPane.add(HomePanel, JLayeredPane.DEFAULT_LAYER);
        layeredPane.add(Payment, JLayeredPane.PALETTE_LAYER);

        HomePanel.setBounds(0, 0, 1500, 670);

        this.add(layeredPane);
    }

    // ================= TOP MENU =================
    private JPanel createTopMenu() {
        JPanel topMenu = new JPanel(new BorderLayout());
        topMenu.setBorder(new EmptyBorder(8, 12, 10, 12));
        topMenu.setBackground(new Color(245, 245, 245));

        JLabel logo = new JLabel(" VÉ TÀU HỎA VIỆT NAM");
        logo.setFont(new Font("Arial", Font.BOLD, 16));
        logo.setForeground(PRIMARY_COLOR);

        JPanel menuPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        menuPanel.setOpaque(false);

        btnLogout = new JButton("Đăng xuất");
        styleButton(btnLogout);
        btnLogout.setPreferredSize(new Dimension(140,40));
        menuPanel.add(btnLogout);

        topMenu.add(logo, BorderLayout.WEST);
        topMenu.add(menuPanel, BorderLayout.EAST);

        return topMenu;
    }

    // ================= LEFT =================
    private JPanel leftPanel() {
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(new EmptyBorder(10, 10, 20, 10));
        left.setBackground(Color.WHITE);

        left.add(createSearchPanel());
        left.add(Box.createVerticalStrut(10));
        left.add(createTablePanel());
        left.add(Box.createVerticalStrut(10));
        return left;
    }
    //============== RIGHT ==============
    private JPanel rightPanel(){
        JPanel right= new JPanel(new BorderLayout(5,5));

        JPanel panel=new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10,10,20,10));
        panel.setBackground(Color.WHITE);
        panel.add(createConfirm());
        panel.add(Box.createVerticalStrut(10));
        panel.add(createHistory());

        JPanel buttons = new JPanel();
        buttons.setBackground(Color.WHITE);
        btnPrint = new JButton("Xuất vé"); styleButton(btnPrint);
        btnCancel = new JButton("Hủy vé"); styleButton(btnCancel);
        buttons.add(btnPrint); buttons.add(btnCancel);

        right.add(panel,BorderLayout.CENTER);
        right.add(buttons,BorderLayout.SOUTH);

        return right;
    }

    //==================CONFIRM=================
    private  JPanel createConfirm(){
        JPanel form= new JPanel(new GridLayout(5,1,2,2));
        form.setBackground(Color.WHITE);
        form.setBorder(createTitled("XÁC NHẬN THÔNG TIN"));
        form.setPreferredSize(new Dimension(300,260));

        lblInfo= new JLabel("Chưa chọn chuyến tàu");
        lblInfo.setForeground(Color.red);
        lblInfo.setFont(new Font("Arial",Font.BOLD,15));
        spQuantity= new JSpinner(new SpinnerNumberModel(1,1,10,1));
        spQuantity.setPreferredSize(new Dimension(110,150));
        lblTotal= new JLabel("Tổng tiền: 0đ");
        lblTotal.setFont(new Font("Arial",Font.BOLD,13));
        btnConfirm= new JButton("Xác nhận đặt vé");
        btnConfirm.setPreferredSize(new Dimension(160,40));
        styleButton(btnConfirm);
        btnConfirm.setEnabled(false);

        JPanel panel1= new JPanel(new BorderLayout(10,10));
        panel1.add(createField("Số lượng vé:", spQuantity),BorderLayout.WEST);
        panel1.add(lblTotal,BorderLayout.CENTER);
        JPanel panel2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        panel2.setBackground(Color.WHITE);
        panel2.add(btnConfirm);

        form.add(lblInfo);
        form.add( createField("Tên Khách Hàng:",currentUser.getName()));
        form.add(createField("Số Điện Thoại:",currentUser.getPhone()));
        form.add(panel1);
        form.add(panel2);
        return  form;
    }

    //============PAYMENT=============
    private JPanel PaymentPanel(){
        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(false);
        root.setBounds(500,120,500,400);

        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBorder(BorderFactory.createEmptyBorder(24, 32, 32, 32));
        card.setBackground(Color.WHITE);

        JLabel title = new JLabel("Thanh Toán", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(15, 23, 42));
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 12));
        form.setOpaque(false);

        cbBank = new JComboBox<>(new String[]{
                "BIDV", "Vietcombank", "Agribank", "Vietinbank", "MB", "Techcombank"});
        txtAccNumber= new JTextField();
        txtAccNumber.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword= new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtOTP= new JPasswordField();
        txtOTP.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        btnConfirmPayment = new JButton("Chuyển tiền");
        btnConfirmPayment.setBackground(new Color(16, 185, 129));
        btnConfirmPayment.setForeground(Color.WHITE);
        btnConfirmPayment.setFocusPainted(false);
        btnConfirmPayment.setFont(new Font("Segoe UI", Font.BOLD, 14));

        btnCancelPayment = new JButton("Quay lại đăng nhập");
        btnCancelPayment.setFocusPainted(false);
        btnCancelPayment.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel lblNameBank = new JLabel("Tên ngân hàng:");
        lblNameBank.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblAcc = new JLabel("Số tài khoản:");
        lblAcc.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblOTP = new JLabel("Mã OTP:");
        lblOTP.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        form.add(lblNameBank);
        form.add(cbBank);
        form.add(lblAcc);
        form.add(txtAccNumber);
        form.add(lblPass);
        form.add(txtPassword);
        form.add(lblOTP);
        form.add(txtOTP);
        form.add(btnConfirmPayment);
        form.add(btnCancelPayment);

        card.add(form, BorderLayout.CENTER);
        root.add(card, BorderLayout.CENTER);
        return root;

    }

    private JPanel createField(String label,String user) {
        JPanel p = new JPanel(new BorderLayout(2, 5));
        p.setBackground(Color.WHITE);
        JLabel label1= new JLabel(label);
        label1.setFont(new Font("Arial",Font.BOLD,15));
        JLabel label2= new JLabel(user);
        label2.setForeground(Color.BLUE);
        label2.setFont(new Font("Arial",Font.BOLD,15));

        p.add(label1, BorderLayout.NORTH);
        p.add(label2, BorderLayout.CENTER);
        return p;
    }
    //==================HISTORY==================
    private  JScrollPane createHistory(){
        String[] columns = {"Id","Idschedule","Tàu", "Ga đi", "Ga đến", "Ngày đi", "Giờ đi", "Số vé", "Tổng tiền", "Thời gian "};
        modelHistory = new DefaultTableModel(columns, 0);

        tableHistory = new JTable(modelHistory);
        tableHistory.setRowHeight(32);
        tableHistory.setFont(NORMAL_FONT);
        tableHistory.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableHistory.setShowGrid(false);
        tableHistory.setDefaultEditor(Object.class,null);

        tableHistory.getTableHeader().setFont(TITLE_FONT);
        tableHistory.getTableHeader().setBackground(PRIMARY_COLOR);
        tableHistory.getTableHeader().setForeground(Color.WHITE);
        tableHistory.setSelectionBackground(new Color(180, 130, 130));
        tableHistory.getColumnModel().getColumn(0).setMinWidth(0);
        tableHistory.getColumnModel().getColumn(0).setMaxWidth(0);
        tableHistory.getColumnModel().getColumn(1).setMinWidth(0);
        tableHistory.getColumnModel().getColumn(1).setMaxWidth(0);

        JScrollPane scroll = new JScrollPane(tableHistory);
        scroll.setBorder(createTitled("LỊCH SỬ GIAO DỊCH"));
        return scroll;
    }


    // ================= SEARCH =================
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 15, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(createTitled("TÌM CHUYẾN TÀU"));

        cbFrom = new JComboBox<>(cities);
        cbFrom.setSelectedItem("Đà Nẵng");

        cbTo = new JComboBox<>(cities);

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        Date today = cal.getTime();

        spDate = new JSpinner(new SpinnerDateModel(
                today, today, null, Calendar.DAY_OF_MONTH
        ));
        spDate.setEditor(new JSpinner.DateEditor(spDate, "dd/MM/yyyy"));

        spQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

        btnSearch = new JButton("Tìm chuyến tàu");
        styleButton(btnSearch);
        btnSearch.setPreferredSize(new Dimension(140, 45));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(btnSearch);

        panel.add(btnPanel);


        panel.add(createField("Ga đi:", cbFrom));
        panel.add(createField("Ga đến:", cbTo));


        panel.add(createField("Ngày đi:", spDate));
        panel.add(btnPanel);
        return panel;
    }

    // ================= TABLE =================
    private JScrollPane createTablePanel() {
        String[] columns = {"Id","Tàu", "Ga đi", "Ga đến", "Ngày đi", "Giờ đi", "Ghế trống", "Giá", "Đặt vé"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8;
            }
        };

        table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(NORMAL_FONT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(false);
        table.getTableHeader().setFont(TITLE_FONT);
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(0, 191, 255));
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.getColumn("Đặt vé").setCellRenderer(new ButtonRenderer());
        table.getColumn("Đặt vé").setCellEditor(new ButtonEditor());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(createTitled("KẾT QUẢ TÌM KIẾM"));
        return scroll;
    }

    // ================= HELPERS =================
    private TitledBorder createTitled(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                TITLE_FONT,
                PRIMARY_COLOR
        );
    }

    private void styleButton(JButton btn){
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        if(btn.getText().contains("Xác")) btn.setBackground(new Color(37,99,235));
        else if(btn.getText().contains("Tìm") || btn.getText().contains("Xuất")) btn.setBackground(new Color(59,130,246));
        else if(btn.getText().contains("Hủy")) btn.setBackground(new Color(239,68,68));
        else btn.setBackground(new Color(107,114,128));
    }
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(40, 40, 40));
        return label;
    }

    private JPanel createField(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBackground(Color.WHITE);
        JLabel labelL= new JLabel(label);
        labelL.setFont(new Font("Arial",Font.BOLD,13));
        p.add(labelL, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }


    // ================= TABLE BUTTON =================
    private class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setText("Đặt vé");
            setBackground(SUCCESS_COLOR);
            setForeground(Color.WHITE);
            setOpaque(true);
            setBorderPainted(false);
            setFocusPainted(false);
        }
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            int seats = Integer.parseInt(table.getValueAt(row, 6).toString());
            setEnabled(seats > 0);

            return this;
        }
    }

    private class ButtonEditor extends DefaultCellEditor {
        public ButtonEditor() {
            super(new JCheckBox());
            btnBook = new JButton("Đặt vé");
            btnBook.setBackground(SUCCESS_COLOR);
            btnBook.setForeground(Color.WHITE);
            btnBook.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            int seats = Integer.parseInt(table.getValueAt(row, 6).toString());
            btnBook.setEnabled(seats > 0);
            return btnBook;
        }
    }
}
