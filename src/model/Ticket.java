package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ticket {
    private int id;
    private int userId;
    private int scheduleId;
    private int quantity;
    private int totalPrice;
    private LocalDateTime timeBooked;

    // Thông tin hiển thị
    private String nameTrain;
    private String fromStation;
    private String toStation;
    private String departureTime;
    private String travelDate;


    // Constructor đọc từ DB
    public Ticket(int id, int userId, int scheduleId, int quantity, int totalPrice,LocalDateTime timeBooked,String nameTrain,
                  String fromStation, String toStation, String travelDate, String departureTime) {
        this.id = id;
        this.userId = userId;
        this.scheduleId = scheduleId;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.timeBooked = LocalDateTime.now();
        this.fromStation = fromStation;
        this.toStation = toStation;
        this.travelDate = travelDate;
        this.departureTime = departureTime;
        this.timeBooked=timeBooked;
        this.nameTrain=nameTrain;
    }

    // Constructor tạo mới
    public Ticket(int userId, int scheduleId, int quantity, int totalPrice) {
        this(0, userId, scheduleId, quantity, totalPrice,LocalDateTime.now(), null, null, null, null, null);
    }


    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getScheduleId() { return scheduleId; }
    public int getQuantity() { return quantity; }
    public int getTotalPrice() { return totalPrice; }
    public LocalDateTime getTimeBooked() { return timeBooked; }
    public String getTimeBookedFormatted() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("HH:mm:ss dd-MM-yyyy");
        return timeBooked.format(formatter);
    }


    public String getFromStation() { return fromStation; }
    public String getToStation() { return toStation; }
    public String getDepartureTime() { return departureTime; }
    public String getTravelDate() { return travelDate; }
    public  String getNameTrain(){ return  nameTrain;}

    public void setFromStation(String fromStation) { this.fromStation = fromStation; }
    public void setToStation(String toStation) { this.toStation = toStation; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
    public void setTravelDate(String travelDate) { this.travelDate = travelDate; }
    public void  setId(int id){ this.id=id;}
    // Tính tổng tiền
    public static int calculateTotal(int quantity, int pricePerTicket) {
        return quantity * pricePerTicket;
    }
}
