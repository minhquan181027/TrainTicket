package controller;

import model.*;
import view.AdminView;

import javax.swing.*;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class AdminController {

    private AdminView view;
    private User currentUser;
    private SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private static final DateTimeFormatter SQL_DATETIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    public AdminController(AdminView view, User user){
        this.view = view;
        this.currentUser = user;
        init();
    }

    private void init(){
       loadScheduleFromDB();
        // Combo Ga đi – Ga đến
        view.getCbFrom().addActionListener(e -> autoFix());
        view.getCbTo().addActionListener(e -> autoFix());

        // Nút chức năng
        view.getBtnHome().addActionListener(e -> view.getCardLayout().show(view.getMainPanel(),"Home"));
        view.getBtnManager().addActionListener(e -> view.getCardLayout().show(view.getMainPanel(),"Manager"));
        view.getBtnCreate().addActionListener(e -> creteSchedule());
        view.getBtnEdit().addActionListener(e -> editSchedule());
        view.getBtnCancel().addActionListener(e -> cancelTicket());
        view.getBtnLogout().addActionListener(e -> logout());
    }

    private void autoFix() {
        Object from = view.getCbFrom().getSelectedItem();
        Object to =view.getCbTo().getSelectedItem();
        if (from.equals(to)) {
            JOptionPane.showMessageDialog(null, "Ga đi không được trùng ga đến!");
            for (String city : view.getCities()) {
                if (!city.equals(from)) {
                    view.getCbFrom().setSelectedItem(city);
                    break;
                }
            }
        }
    }

    private void loadScheduleFromDB() {
        try {
            //Load danh sách tàu
            for (TrainSchedule schedule : TrainScheduleDAO.getAll()) {
                view.getModel().addRow(new Object[]{schedule.getId(),schedule.getNameTrain(),
                        schedule.getFromStation(), schedule.getToStation(), schedule.getTravelDate(),
                        schedule.getDepartureTime(), schedule.getPrice(), schedule.getTotalSeats(), schedule.getAvailableSeats()});
            }
            //Load danh sách vé
            for (Ticket ticket : TicketDAO.getAllUser()){
                view.getModel2().addRow(new Object[]{ticket.getId(),ticket.getUserId()
                ,ticket.getNameTrain(),ticket.getFromStation(),ticket.getToStation(),
                ticket.getTravelDate(),ticket.getDepartureTime(),ticket.getQuantity(),
                ticket.getTotalPrice(),ticket.getTimeBookedFormatted()});
            }
        }catch(Exception e){
                       JOptionPane.showMessageDialog(view,"Không thể tải vé từ database!");
                        e.printStackTrace();
                    }
  }

    // ===== ĐẶT VÉ =====
    private void creteSchedule() {
        try {
            String name=view.getCbnameTrain().getSelectedItem().toString();
            String from = view.getCbFrom().getSelectedItem().toString();
            String to = view.getCbTo().getSelectedItem().toString();

            // DATE cho SQL Server
            Date d = (Date) view.getSpDate().getValue();
            String date = sqlDateFormat.format(d);

            String dptTime = view.getCbDepartureTime().getSelectedItem().toString();

            int price=Integer.parseInt(view.getTxtPrice().getText());

            if(price<=0){
                JOptionPane.showMessageDialog(view,"Giá vé không thể âm!");
                return;
            }
            int totalseat=Integer.parseInt(view.getTxtTotalSeats().getText());
            if(totalseat<=0){
                JOptionPane.showMessageDialog(view,"Số ghế không thể âm!");
                return;
            }
            AdminView.availableSeats=totalseat;

            TrainSchedule schedule= new TrainSchedule(
                    name,from,to,date,dptTime,price,totalseat,AdminView.availableSeats
            );
            for(TrainSchedule schedule1: TrainScheduleDAO.getAll() ){
                if(schedule1.getNameTrain().equals(name) &&
                        schedule1.getDepartureTime().equals(dptTime) &&
                        schedule1.getTravelDate().equals(date)){
                         JOptionPane.showMessageDialog(view,"Đã tồn tại chuyến tàu ở khung thời điểm này!");
                         return;
                }
            }
            int id=TrainScheduleDAO.insert(schedule);


            view.getModel().addRow(new Object[]{
                     id,name,from, to, date, dptTime,price , totalseat, AdminView.availableSeats
            });

            JOptionPane.showMessageDialog(view, "Tạo chuyến thành công!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Lỗi cú pháp!");
            e.printStackTrace();
        }
    }


    // ===== CHỈNH SỬA VÉ =====
    private void editSchedule() {
        int row = view.getTable().getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Chọn chuyến để chỉnh sửa!");
            return;
        }

        try {
            int scheduleId = Integer.parseInt(
                    view.getModel().getValueAt(row, 0).toString()
            );
            String name=view.getCbnameTrain().getSelectedItem().toString();
            String from = view.getCbFrom().getSelectedItem().toString();
            String to = view.getCbTo().getSelectedItem().toString();

            Date d = (Date) view.getSpDate().getValue();
            String date = sqlDateFormat.format(d);

            String dptTime = view.getCbDepartureTime().getSelectedItem().toString();
            int price=Integer.parseInt(view.getTxtPrice().getText());
            int totalseat = Integer.parseInt(view.getTxtTotalSeats().getText());

            int oldTotalSeats = Integer.parseInt(
                    view.getModel().getValueAt(row, 7).toString());
            int oldAvailableSeats = Integer.parseInt(
                    view.getModel().getValueAt(row, 8).toString());
            int diff = totalseat - oldTotalSeats;
            AdminView.availableSeats = oldAvailableSeats + diff;

            if (AdminView.availableSeats < 0) {
                JOptionPane.showMessageDialog(view,
                        "Không thể giảm ghế vì đã có vé được bán!");
                return;
            }

            TrainSchedule schedule= new TrainSchedule(
                   scheduleId,name,from,to,date,dptTime,price,totalseat,AdminView.availableSeats
           );

            TrainScheduleDAO.editSchedule(schedule);

            // Update JTable
            view.getModel().setValueAt(name, row, 1);
            view.getModel().setValueAt(from, row, 2);
            view.getModel().setValueAt(to, row, 3);
            view.getModel().setValueAt(date, row, 4);
            view.getModel().setValueAt(dptTime, row, 5);
            view.getModel().setValueAt(price, row, 6);
            view.getModel().setValueAt(totalseat, row, 7);
            view.getModel().setValueAt(AdminView.availableSeats,row,8);



            JOptionPane.showMessageDialog(view, "Chỉnh sửa vé thành công!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Lỗi khi chỉnh sửa vé!");
            e.printStackTrace();
        }
    }


    // ===== HỦY VÉ =====
    private void cancelTicket() {


        int row = view.getTable().getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Chọn vé để hủy!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Bạn chắc chắn muốn hủy vé này?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );


        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Object value = view.getTable().getValueAt(row, 0);
            int schduleId = Integer.parseInt(value.toString());
            if(!TrainScheduleDAO.cancelScheduleSafe(schduleId)){
                JOptionPane.showMessageDialog(view,"Vé đã có người đặt!");
                return;
            }

            view.getModel().removeRow(row);

            JOptionPane.showMessageDialog(view, "Đã hủy vé!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Lỗi khi hủy vé!");
            e.printStackTrace();
        }
    }

    // ===== ĐĂNG XUẤT =====
    private void logout () {

        view.dispose();
        view.getModel().setRowCount(0);

        view.LoginView loginView = new view.LoginView();
        new LoginController(loginView);
        loginView.setVisible(true);
    }
}
