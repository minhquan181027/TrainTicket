package view;

import model.JDBC;
import model.User;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URL;
import java.util.Calendar;
import java.util.Date;

public class AdminView extends JFrame {

    private JComboBox<String> cbnameTrain,cbFrom, cbTo,cbDepartureTime;
    private JSpinner spDate;
    private JTextField txtPrice,txtTotalSeats;
    private JTable table,table2;
    private DefaultTableModel model,model2;
    private JButton btnCreate, btnEdit, btnCancel, btnLogout,btnHome,btnManager;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    public static  int availableSeats;
    private String[] cities = {
            "Hà Nội", "Hải Phòng", "Huế",
            "Đà Nẵng", "Nha Trang",
            "Sài Gòn", "Cần Thơ", "Cà Mau"
    };
    private  String[] trains={"SE1","SE2","SE3","SE19","SNT","SPT"};

    public JComboBox<String> getCbnameTrain() {return cbnameTrain;}
    public JComboBox<String> getCbFrom() { return cbFrom; }
    public JComboBox<String> getCbTo() { return cbTo; }
    public JComboBox<String> getCbDepartureTime() { return  cbDepartureTime;}
    public JSpinner getSpDate() { return spDate; }
    public JTextField getTxtPrice() { return txtPrice; }
    public JTextField getTxtTotalSeats() {return txtTotalSeats;}
    public JTable getTable() { return table; }
    public  JTable getTable2(){ return  table2;}
    public DefaultTableModel getModel() { return model; }
    public DefaultTableModel getModel2(){ return  model2;}
    public JButton getBtnCreate() { return btnCreate; }
    public JButton getBtnEdit() { return btnEdit; }
    public JButton getBtnCancel() { return btnCancel; }
    public JButton getBtnLogout() { return btnLogout; }
    public JButton getBtnHome(){ return  btnHome;}
    public  JButton getBtnManager(){ return  btnManager;}
    public String[] getCities() { return cities; }
    public CardLayout getCardLayout(){ return  cardLayout;}
    public JPanel getMainPanel(){ return  mainPanel;}

    public AdminView(User user) {
        setTitle("ĐẶT VÉ TÀU HỎA");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(new Color(243, 246, 246));
        //===== ICON  =====
        URL url1 = UserView.class.getResource("train2.png");
        Image trainimg2 = Toolkit.getDefaultToolkit().createImage(url1);
        this.setIconImage(trainimg2);

// CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.add(HomePanel(),"Home");
        mainPanel.add(MangerPanel(),"Manager");
        cardLayout.show(mainPanel,"Home");

        this.getContentPane().add(headerLayer(user), BorderLayout.NORTH);
        this.getContentPane().add(mainPanel, BorderLayout.CENTER);
    }

    //===============HEADER====================
    private JLayeredPane headerLayer(User user){
        JLayeredPane headerLayer = new JLayeredPane();
        headerLayer.setPreferredSize(new Dimension(2000, 200));

        URL url = UserView.class.getResource("train3.png");
        Image trainimg = Toolkit.getDefaultToolkit().createImage(url);

        URL url2 = UserView.class.getResource("user.png");
        ImageIcon icon = new ImageIcon(url2);
        Image img = icon.getImage().getScaledInstance(60, 35, Image.SCALE_SMOOTH);
        icon = new ImageIcon(img);
        Image bannerImg = trainimg.getScaledInstance(1200, 250, Image.SCALE_SMOOTH);
        JLabel bannerLabel = new JLabel(new ImageIcon(bannerImg));
        bannerLabel.setBounds(0, 0, 1180, 210);

        JLabel userInfo = new JLabel(
                "ADMIN - " + user.getName() + " | SĐT: " + user.getPhone(),
                icon,
                JLabel.LEFT
        );
        userInfo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        userInfo.setForeground(Color.WHITE);
        userInfo.setIconTextGap(8);
        userInfo.setBounds(15, 20, 600, 42);


        userInfo.setOpaque(true);
        userInfo.setBackground(new Color(0, 0, 0, 150));
        userInfo.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        JPanel menuPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 10));
        menuPanel.setOpaque(true);
        menuPanel.setBackground(new Color(0, 0, 0, 150));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(-5, 20, 1, 12));


        menuPanel.setBounds(615, 20, 500, 42);

        btnHome = new JButton("Trang Chủ");
        btnHome.setFont(new Font("Segoe UI", Font.BOLD, 17));
        btnHome.setForeground(Color.WHITE);
        btnHome.setBackground(new Color(100, 100, 100, 100));
        btnHome.setBorderPainted(false);

        btnManager = new JButton("Quản lý vé");
        btnManager.setForeground(Color.WHITE);
        btnManager.setFont(new Font("Segoe UI", Font.BOLD, 17));
        btnManager.setBackground(new Color(100, 100, 100, 100));
        btnManager.setBorderPainted(false);

        menuPanel.add(btnHome);
        menuPanel.add(btnManager);

        headerLayer.add(bannerLabel, Integer.valueOf(0));
        headerLayer.add(userInfo, Integer.valueOf(1));
        headerLayer.add(menuPanel, Integer.valueOf(1));
        return headerLayer;
    }

    //===============TRANG CHỦ==================
        private JPanel HomePanel(){
        JPanel root= new JPanel(new BorderLayout(12,12));
        root.setBackground(new Color(243,246,246));

        JPanel form = new JPanel(new GridLayout(8, 2, 8, 8));
        form.setOpaque(true);
        form.setBackground(Color.WHITE);
        TitledBorder border = BorderFactory.createTitledBorder("Tạo Lịch Tàu Mới"); border.setTitleColor(new Color(0, 102, 204));
        border.setTitleFont(new Font("Segoe UI", Font.BOLD, 15));
        form.setBorder(BorderFactory.createCompoundBorder( border, BorderFactory.createEmptyBorder(10, 10, 10, 10) ));

        cbnameTrain= new JComboBox<>(trains);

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
        cbDepartureTime = new JComboBox<>(new String[]{"07:00","09:30","13:30","16:00","19:30"});
        txtTotalSeats= new JTextField();
        txtPrice = new JTextField();
        form.add(createLabel("Tên tàu:"));form.add(cbnameTrain);
        form.add(createLabel("Ga đi:")); form.add(cbFrom);
        form.add(createLabel("Ga đến:")); form.add(cbTo);
        form.add(createLabel("Ngày đi:")); form.add(spDate);
        form.add(createLabel("Giờ khởi hành:"));form.add(cbDepartureTime);
        form.add(createLabel("Số ghế:"));form.add(txtTotalSeats);
        form.add(createLabel("Giá vé (VND):")); form.add(txtPrice);
        root.add(form, BorderLayout.WEST);

        // ===== BẢNG =====
        model = new DefaultTableModel(
                new String[]{"ID","Tàu","Ga đi","Ga đến","Ngày đi","Giờ đi","Giá vé","Số ghế","Số ghế trống"},
                0 );

        table = new JTable(model);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);

        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI",Font.PLAIN,13));
        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,14));
        table.getTableHeader().setForeground(new Color(80, 120, 200));

        table.setDefaultEditor(Object.class,null);
        JScrollPane scroll = new JScrollPane(table);
        TitledBorder border2 = BorderFactory.createTitledBorder("Danh Sách Tàu Hiện Tại"); border2.setTitleColor(new Color(0, 102, 204));
        border2.setTitleFont(new Font("Segoe UI", Font.BOLD, 15));
        scroll.setBorder(border2);
        root.add(scroll,BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setBackground(Color.WHITE);
        btnCreate = new JButton("Tạo chuyến"); styleButton(btnCreate);
        btnEdit = new JButton("Chỉnh sửa vé"); styleButton(btnEdit);
        btnCancel = new JButton("Hủy vé"); styleButton(btnCancel);
        btnLogout = new JButton("Thoát / Đăng xuất"); styleButton(btnLogout);
        buttons.add(btnCreate); buttons.add(btnEdit); buttons.add(btnCancel); buttons.add(btnLogout);
        root.add(buttons,BorderLayout.SOUTH);

        return  root;
    }

    //===========Manager Panel=====================
    private JPanel MangerPanel(){
        JPanel root= new JPanel(new BorderLayout());

        model2 = new DefaultTableModel(
                new String[]{"ID vé","ID user","Tàu","Ga đi","Ga đến","Ngày đi","Giờ đi","Số vé","Tổng tiền","Thời gian đặt"},
                0 );

        table2 = new JTable(model2);
        table2.setRowHeight(24);
        table2.setFont(new Font("Segoe UI",Font.PLAIN,13));
        table2.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,14));
        table2.getTableHeader().setForeground(new Color(80, 120, 200));

        table2.setDefaultEditor(Object.class,null);
        JScrollPane scroll = new JScrollPane(table2);
        TitledBorder border2 = BorderFactory.createTitledBorder("Danh Sách Vé Tàu"); border2.setTitleColor(new Color(0, 102, 204));
        border2.setTitleFont(new Font("Segoe UI", Font.BOLD, 15));
        scroll.setBorder(border2);
        root.add(scroll,BorderLayout.CENTER);

        return root;
    }


    private void styleButton(JButton btn){
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        if(btn.getText().contains("Tạo")) btn.setBackground(new Color(37,99,235));
        else if(btn.getText().contains("Chỉnh sửa")) btn.setBackground(new Color(59,130,246));
        else if(btn.getText().contains("Hủy")) btn.setBackground(new Color(239,68,68));
        else btn.setBackground(new Color(107,114,128));
    }
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(40, 40, 40));
        return label;
    }
}
