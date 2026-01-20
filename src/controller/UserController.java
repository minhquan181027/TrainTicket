package controller;

import model.*;
import view.AdminView;
import view.LoginView;
import view.UserView;
import com.itextpdf.text.Document;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import javax.swing.*;
import java.io.FileOutputStream;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.Date;
import java.util.List;

public class UserController {

    private UserView view;
    private User currentUser;
    private AdminView adminView;
    private TrainSchedule currentSchedule;
    public UserController(UserView view, User user) {
        this.view = view;
        this.currentUser = user;
        init();
    }

    private void init() {
        loadUserTickets();
        view.getCbFrom().addActionListener(e -> autoFix());
        view.getCbTo().addActionListener(e -> autoFix());

        view.getBtnSearch().addActionListener(e -> searchSchedules());
        view.getBtnBook().addActionListener(e -> bookTicket());
        view.getSpQuantity().addChangeListener(e -> updateTotal(currentSchedule.getPrice()));

        view.getBtnConfirm().addActionListener(e -> confirmTicket());
        view.getBtnConfirmPayment().addActionListener(e -> confirmPayment());
        view.getBtnCancelPayment().addActionListener(e -> cancelPayment());
        view.getBtnCancel().addActionListener(e -> cancelTicket());
        view.getBtnPrint().addActionListener(e -> exportTickets());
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
    // ================= LOAD VÉ ĐÃ ĐẶT =================
    private void loadUserTickets() {
        try {
            DefaultTableModel model = view.getModelHistory();
            model.setRowCount(0);

            List<Ticket> tickets = TicketDAO.getAllByUser(currentUser.getId());

            for (Ticket t : tickets) {
                model.addRow(new Object[]{
                        t.getId(),
                        t.getScheduleId(),
                        t.getNameTrain(),
                        t.getFromStation(),
                        t.getToStation(),
                        t.getTravelDate(),
                        t.getDepartureTime(),
                        t.getQuantity(),
                        String.format("%,d", t.getTotalPrice()),
                        t.getTimeBookedFormatted()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Lỗi tải vé: " + e.getMessage());
        }
    }

    // ================= TÌM CHUYẾN =================
    private void searchSchedules() {
        try {
            DefaultTableModel model = view.getModel();
            model.setRowCount(0);

            String from = view.getCbFrom().getSelectedItem().toString();
            String to = view.getCbTo().getSelectedItem().toString();
            Date date = new Date(((java.util.Date) view.getSpDate().getValue()).getTime());

            List<TrainSchedule> list =
                    TrainScheduleDAO.searchSchedules(from, to, date.toString());
              if (list.isEmpty()){
                  JOptionPane.showMessageDialog(view,"Không tìm thấy chuyến tàu!");
              }
            for (TrainSchedule s : list) {
                model.addRow(new Object[]{
                        s.getId(),              // 🔑 scheduleId (ẩn)
                        s.getNameTrain(),
                        s.getFromStation(),
                        s.getToStation(),
                        s.getTravelDate(),
                        s.getDepartureTime(),
                        s.getAvailableSeats(),
                        s.getPrice()
                });
            }

            // Ẩn cột ID
            view.getTable().getColumnModel().getColumn(0).setMinWidth(0);
            view.getTable().getColumnModel().getColumn(0).setMaxWidth(0);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Lỗi tìm chuyến: " + e.getMessage());
        }
    }


    // ================= ĐẶT VÉ =================
    private void bookTicket() {
        int selectedRow = view.getTable().getSelectedRow();

        try {
            int id =(int) view.getModel().getValueAt(selectedRow, 0);
            String name  = view.getModel().getValueAt(selectedRow, 1).toString();
            String from  = view.getModel().getValueAt(selectedRow, 2).toString();
            String to    = view.getModel().getValueAt(selectedRow, 3).toString();
            String date  =  view.getModel().getValueAt(selectedRow, 4).toString();
            String time  = view.getModel().getValueAt(selectedRow, 5).toString();
            int avaSeats= (int) view.getModel().getValueAt(selectedRow,6);
            int price= (int) view.getModel().getValueAt(selectedRow,7);

            TrainSchedule schedule = new TrainSchedule(id,name,from,to,date,time,price,avaSeats);

            setSchedule(schedule);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view,
                    "Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    // ================ XÁC NHẬN ================
    private void  confirmTicket(){
        try {
            int quantity = (int) view.getSpQuantity().getValue();
            if (quantity>currentSchedule.getAvailableSeats()) {
                JOptionPane.showMessageDialog(
                        view,
                        "Số ghế trống không đủ. Vui lòng chọn số vé nhỏ hơn.",
                        "Đặt vé thất bại",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            view.getPayment().setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Lỗi khi đặt vé!");
            e.printStackTrace();
        }

    }

    //============Xác nhận thanh toán=================
    private void  confirmPayment(){
        try {
             String bankName=view.getCbBank().getSelectedItem().toString();
             String accNumber=view.getTxtAccNumber().getText().trim();
             String password= new String(view.getTxtPassword().getPassword());
             String otp= new String(view.getTxtOTP().getPassword());

             if(bankName.isEmpty() || accNumber.isEmpty() || password.isEmpty() || otp.isEmpty()){
                 JOptionPane.showMessageDialog(view,"Vui lòng nhập đầy đủ thông tin!");
                 return;
             }
            int quantity=(int) view.getSpQuantity().getValue();
            int total=quantity*currentSchedule.getPrice();

             BankAccount bankAcc= new BankAccount(accNumber,bankName,currentUser.getId(),password,otp);

             List<BankAccount> bankAccounts= BankAccountDAO.findByUserId(currentUser.getId());
             boolean found=false;
             for(BankAccount acc : bankAccounts){
                 if(bankAcc.getBankName().equals(acc.getBankName())
                 && bankAcc.getAccountNumber().equals(acc.getAccountNumber())
                 && bankAcc.getPassword().equals(acc.getPassword())
                 && bankAcc.getOtpCode().equals(acc.getOtpCode())){
                     found=true;
                     if(!BankAccountDAO.updateBalance(acc.getAccountNumber(),acc.getBankName(),total)){
                         JOptionPane.showMessageDialog(view,"Số dư không đủ!");
                         return;
                     }
                     Ticket ticket= BookingService.bookTicket(currentUser.getId(),currentSchedule.getId(),quantity);

                     view.getModelHistory().addRow(new Object[]{
                             ticket.getId(),currentSchedule.getId(),currentSchedule.getNameTrain(),currentSchedule.getFromStation(),
                             currentSchedule.getToStation(),currentSchedule.getTravelDate(),currentSchedule.getDepartureTime(),
                             quantity ,total, ticket.getTimeBooked()
                     });
                     view.getPayment().setVisible(false);
                     JOptionPane.showMessageDialog(view, "Đặt vé thành công!");
                 }
             }
             if(!found){
                 JOptionPane.showMessageDialog(view,"Tài khoản không hợp lệ!");
             }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Lỗi khi đặt vé!");
            e.printStackTrace();
        }

    }

    //================== Hủy thanh toán ===================
    private void cancelPayment(){
        view.getPayment().setVisible(false);
    }

    // ================= HỦY VÉ =================
    private void cancelTicket() {
        int row = view.getTableHistory().getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(view, "Chọn vé để hủy!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Bạn chắc chắn muốn hủy vé này?Không thể hoàn tiền!",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int ticketId = (int) view.getModelHistory().getValueAt(row, 0);
            int scheduleId= (int) view.getModelHistory().getValueAt(row,1);
            int quantity= (int) view.getModelHistory().getValueAt(row,7);
            if (TicketDAO.delete(ticketId) ) {
                TrainScheduleDAO.increaseAvbSeats(scheduleId,quantity);
                loadUserTickets();
                JOptionPane.showMessageDialog(view, "Hủy vé thành công");
            } else {
                JOptionPane.showMessageDialog(view, "Không hủy được vé");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Lỗi hủy vé: " + e.getMessage());
        }
    }

    private void exportTickets() {
        try {
            int row = view.getTableHistory().getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(view, "Chọn vé để xuất!");
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File("ve_tau.pdf"));
            if (chooser.showSaveDialog(view) != JFileChooser.APPROVE_OPTION) return;

            Document document = new Document(PageSize.A4, 40, 40, 30, 30);
            PdfWriter writer = PdfWriter.getInstance(
                    document,
                    new FileOutputStream(chooser.getSelectedFile())
            );
            document.open();

            Font titleFont = getFont(22, Font.BOLD);
            Font headerFont = getFont(13, Font.BOLD);
            Font normalFont = getFont(12, Font.NORMAL);
            Font stampFont = getFont(40, Font.BOLD);

            // ===== TIÊU ĐỀ =====
            Paragraph title = new Paragraph("VÉ TÀU HỎA", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // ===== BẢNG =====
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 7});

            addRow(table, "Mã vé", view.getTableHistory().getValueAt(row, 0), headerFont, normalFont);
            addRow(table, "Tên tàu", view.getTableHistory().getValueAt(row, 2), headerFont, normalFont);
            addRow(table, "Ga đi", view.getTableHistory().getValueAt(row, 3), headerFont, normalFont);
            addRow(table, "Ga đến", view.getTableHistory().getValueAt(row, 4), headerFont, normalFont);
            addRow(table, "Ngày đi", view.getTableHistory().getValueAt(row, 5), headerFont, normalFont);
            addRow(table, "Giờ khởi hành", view.getTableHistory().getValueAt(row, 6), headerFont, normalFont);
            addRow(table, "Số vé", view.getTableHistory().getValueAt(row, 7), headerFont, normalFont);
            addRow(table, "Tổng tiền", view.getTableHistory().getValueAt(row, 8) + " VND", headerFont, normalFont);
            addRow(table, "Thời gian đặt", String.valueOf(view.getTableHistory().getValueAt(row, 9)), headerFont, normalFont);

            document.add(table);

            // ===== MÃ QR =====
            String qrData =
                    "Ma ve: " + view.getTableHistory().getValueAt(row, 0) +
                            "\nTau: " + view.getTableHistory().getValueAt(row, 1) +
                            "\nGa di: " + view.getTableHistory().getValueAt(row, 2) +
                            "\nGa den: " + view.getTableHistory().getValueAt(row, 3);

            BarcodeQRCode qr = new BarcodeQRCode(qrData, 150, 150, null);
            Image qrImg = qr.getImage();
            qrImg.setAlignment(Image.ALIGN_CENTER);
            qrImg.setSpacingBefore(20);
            document.add(qrImg);

            // ===== DẤU ĐÃ THANH TOÁN =====
            PdfContentByte canvas = writer.getDirectContent();
            Phrase stamp = new Phrase("ĐÃ THANH TOÁN", stampFont);
            ColumnText.showTextAligned(
                    canvas,
                    Element.ALIGN_CENTER,
                    stamp,
                    300, 500,
                    45
            );

            Paragraph footer = new Paragraph(
                    "\nCảm ơn quý khách!\nChúc quý khách thượng lộ bình an.",
                    normalFont
            );
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(20);
            document.add(footer);

            document.close();
            JOptionPane.showMessageDialog(view, "Xuất vé PDF thành công!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Lỗi khi xuất vé PDF!");
            e.printStackTrace();
        }
    }


    private void logout() {
        view.dispose();
        LoginView lv = new LoginView();
        new LoginController(lv);
        lv.setVisible(true);
    }
    public void setSchedule(TrainSchedule s) {
        currentSchedule=s;
        view.getLblInfo().setText(
                "Chuyến: Tàu " + s.getNameTrain()
                        + " - " + s.getFromStation()
                        + " → " + s.getToStation()
                        + " - Ngày: " + s.getTravelDate()
                        + " - Giờ khởi hành: " + s.getDepartureTime()
        );
        updateTotal(s.getPrice());
        view.getBtnConfirm().setEnabled(true);
    }

    private void updateTotal(int price) {
        int qty = (int) view.getSpQuantity().getValue();
        view.getLblTotal().setText("Tổng tiền: " + price + " x " + qty + " = " + (price * qty)+" VND");
    }

    private Font getFont(float size, int style) throws Exception {
        BaseFont baseFont = BaseFont.createFont(
                "C:/Windows/Fonts/arial.ttf",   // Windows
                BaseFont.IDENTITY_H,
                BaseFont.EMBEDDED
        );
        return new Font(baseFont, size, style);
    }

    private void addRow(PdfPTable table, String label, Object value,
                        Font labelFont, Font valueFont) {

        PdfPCell cell1 = new PdfPCell(new Phrase(label, labelFont));
        cell1.setPadding(8);
        cell1.setBackgroundColor(BaseColor.LIGHT_GRAY);
        table.addCell(cell1);

        PdfPCell cell2 = new PdfPCell(new Phrase(String.valueOf(value), valueFont));
        cell2.setPadding(8);
        table.addCell(cell2);
    }


}
