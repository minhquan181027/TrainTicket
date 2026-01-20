package view;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class LoginView extends JFrame {


    private JTextField txtLoginPhone;
    private JPasswordField txtLoginPassword;
    private JButton btnLogin, btnGoRegister;
    private JComboBox isUser;
    private String[] role={"ADMIN","USER"};
    private JLabel lblLoginMessage;


    private JTextField txtRegName, txtRegPhone;
    private JPasswordField txtRegPass, txtRegRePass;
    private JButton btnRegister, btnBackLogin;
    private CardLayout cardLayout;
    private JPanel mainPanel;


    public JComboBox getIsUser() {return isUser;}
    public String[] getRole() {return role;}
    public JTextField getTxtLoginPhone() {
        return txtLoginPhone;
    }
    public JPasswordField getTxtLoginPassword() {
        return txtLoginPassword;
    }
    public JButton getBtnLogin() {
        return btnLogin;
    }
    public JButton getBtnGoRegister() {
        return btnGoRegister;
    }
    public JLabel getLblLoginMessage() {
        return lblLoginMessage;
    }
    public JTextField getTxtRegName() {
        return txtRegName;
    }
    public JTextField getTxtRegPhone() {
        return txtRegPhone;
    }
    public JPasswordField getTxtRegPass() {
        return txtRegPass;
    }
    public JPasswordField getTxtRegRePass() {
        return txtRegRePass;
    }
    public JButton getBtnRegister() {
        return btnRegister;
    }
    public JButton getBtnBackLogin() {
        return btnBackLogin;
    }
    public CardLayout getCardLayout() {
        return cardLayout;
    }
    public JPanel getMainPanel() {
        return mainPanel;
    }

    public LoginView() {
        setTitle("Đăng nhập hệ thống");
        setSize(720, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ===== SET ICON  =====
        URL url = LoginView.class.getResource("train2.png");
        Image img = Toolkit.getDefaultToolkit().createImage(url);
        this.setIconImage(img);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(243, 244, 246));

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setOpaque(false);

        mainPanel.add(loginPanel(), "LOGIN");
        mainPanel.add(registerPanel(), "REGISTER");
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(mainPanel);

        this.getContentPane().add(wrapper, BorderLayout.CENTER);
        cardLayout.show(mainPanel, "LOGIN");
    }

    // ================= LOGIN =================
    private JPanel loginPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(false);

        JPanel card = new JPanel(new BorderLayout(0,16));
        card.setBorder(BorderFactory.createEmptyBorder(24, 32, 32, 32));
        card.setBackground(Color.WHITE);

        JLabel title = new JLabel("Đăng nhập", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(15, 23, 42));
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 14));
        form.setOpaque(false);

        txtLoginPhone = new JTextField();
        txtLoginPhone.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtLoginPassword = new JPasswordField();
        txtLoginPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        isUser = new JComboBox<>(role);
        isUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        isUser.setSelectedItem("USER");

        btnLogin = new JButton("Đăng nhập");
        btnLogin.setBackground(new Color(37, 99, 235));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));

        btnGoRegister = new JButton("Tạo tài khoản mới");
        btnGoRegister.setFocusPainted(false);
        btnGoRegister.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel lblPhone = new JLabel("Số điện thoại:");
        lblPhone.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblRole= new JLabel("Vai trò:");
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        form.add(lblPhone);
        form.add(txtLoginPhone);
        form.add(lblPass);
        form.add(txtLoginPassword);
        form.add(lblRole);
        form.add(isUser);
        form.add(btnLogin);
        form.add(btnGoRegister);

        card.add(form, BorderLayout.CENTER);

        lblLoginMessage = new JLabel("", JLabel.CENTER);
        lblLoginMessage.setForeground(new Color(220, 38, 38));
        lblLoginMessage.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(lblLoginMessage, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);

        return root;
    }

    // ================= REGISTER =================
    private JPanel registerPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(false);

        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBorder(BorderFactory.createEmptyBorder(24, 32, 32, 32));
        card.setBackground(Color.WHITE);

        JLabel title = new JLabel("Đăng ký tài khoản", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(15, 23, 42));
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 12));
        form.setOpaque(false);

        txtRegName = new JTextField();
        txtRegName.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtRegPhone = new JTextField();
        txtRegPhone.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtRegPass = new JPasswordField();
        txtRegPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtRegRePass = new JPasswordField();
        txtRegRePass.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        btnRegister = new JButton("Tạo tài khoản");
        btnRegister.setBackground(new Color(16, 185, 129));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFocusPainted(false);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 14));

        btnBackLogin = new JButton("Quay lại đăng nhập");
        btnBackLogin.setFocusPainted(false);
        btnBackLogin.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel lblName = new JLabel("Tên người đăng ký:");
        lblName.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblPhone = new JLabel("Số điện thoại:");
        lblPhone.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel lblRePass = new JLabel("Nhập lại mật khẩu:");
        lblRePass.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        form.add(lblName);
        form.add(txtRegName);
        form.add(lblPhone);
        form.add(txtRegPhone);
        form.add(lblPass);
        form.add(txtRegPass);
        form.add(lblRePass);
        form.add(txtRegRePass);
        form.add(btnRegister);
        form.add(btnBackLogin);

        card.add(form, BorderLayout.CENTER);

        root.add(card, BorderLayout.CENTER);

        return root;
    }

}
