package test;

import view.LoginView;
import controller.LoginController;

import javax.swing.*;
import com.formdev.flatlaf.FlatIntelliJLaf;

public class Main {
    public static void main(String[] args) {
        try {
            FlatIntelliJLaf.setup();
            UIManager.put(
                    "defaultFont",
                    new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14)
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> {
            LoginView view = new LoginView();
            new LoginController(view);
            view.setVisible(true);
        });
    }
}