package controller;

import model.User;
import model.UserDAO;
import view.AdminView;
import view.LoginView;
import view.UserView;
import javax.swing.*;

public class LoginController {

    private LoginView view;

    public LoginController(LoginView view) {
        this.view = view;
        init();
    }

    private void init() {
        view.getBtnLogin().addActionListener(e -> login());
        view.getBtnGoRegister().addActionListener(e ->
                view.getCardLayout().show(view.getMainPanel(), "REGISTER"));
        view.getBtnBackLogin().addActionListener(e ->
                view.getCardLayout().show(view.getMainPanel(), "LOGIN"));
        view.getBtnRegister().addActionListener(e -> register());
    }

    // ================= LOGIN =================
    private void login() {
        try {
            String phone = view.getTxtLoginPhone().getText().trim();
            String pass = new String(view.getTxtLoginPassword().getPassword());

            if (phone.isEmpty() || pass.isEmpty()) {
                throw new Exception("Không được để trống!");
            }

            User user = UserDAO.findByPhoneAndPassword(phone, pass);

            if (user == null) {
                view.getLblLoginMessage().setText("Sai số điện thoại hoặc mật khẩu");
                return;
            }
            String selectedRole = view.getIsUser().getSelectedItem().toString();
            boolean dbIsAdmin = user.isAdmin();
            if (dbIsAdmin && "USER".equals(selectedRole)) {
                view.getLblLoginMessage().setText("Tài khoản này là ADMIN, không thể đăng nhập với vai trò USER");
                return;
            }
            if (!dbIsAdmin && "ADMIN".equals(selectedRole)) {
                view.getLblLoginMessage().setText("Tài khoản USER không có quyền ADMIN");
                return;
            }
            if (dbIsAdmin) {
                view.dispose();
                AdminView av = new AdminView(user);
                new AdminController(av, user);
                av.setVisible(true);
                JOptionPane.showMessageDialog(null, "Đăng nhập thành công!");
            } else {
                view.dispose();
                UserView tv = new UserView(user);
                new UserController(tv, user);
                tv.setVisible(true);
                JOptionPane.showMessageDialog(null, "Đăng nhập thành công!");
            }


        } catch (Exception e) {
            view.getLblLoginMessage().setText(e.getMessage());
            e.printStackTrace();
        }
    }


    // ================= REGISTER =================
    private void register() {
        try {
            String name = view.getTxtRegName().getText().trim();
            String phone = view.getTxtRegPhone().getText().trim();
            String pass = new String(view.getTxtRegPass().getPassword());
            String rePass = new String(view.getTxtRegRePass().getPassword());

            if (name.isEmpty() || phone.isEmpty() || pass.isEmpty() || rePass.isEmpty()) {
                throw new Exception("Nhập đầy đủ thông tin!");
            }

            if (!pass.equals(rePass)) {
                throw new Exception("Mật khẩu nhập lại không khớp!");
            }

            if (UserDAO.phoneExists(phone)) {
                throw new Exception("Số điện thoại đã tồn tại!");
            }


            User newUser = new User(name, phone, pass);
            UserDAO.insert(newUser);

            JOptionPane.showMessageDialog(view,
                    "Đăng ký thành công! Quay lại đăng nhập.");

            // Quay về LOGIN
            view.getCardLayout().show(view.getMainPanel(), "LOGIN");

            // Xóa form đăng ký
            view.getTxtRegName().setText("");
            view.getTxtRegPhone().setText("");
            view.getTxtRegPass().setText("");
            view.getTxtRegRePass().setText("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage());
            ex.printStackTrace();
        }
    }
}
