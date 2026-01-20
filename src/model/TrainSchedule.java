package model;

public class TrainSchedule {
    private int id;
    private String nameTrain;
    private String fromStation;
    private String toStation;
    private String travelDate; // yyyy-MM-dd
    private String departureTime; // HH:mm
    private int price;
    private int totalSeats;
    private int availableSeats;

    public TrainSchedule(int id,String nameTrain, String fromStation, String toStation, String travelDate,
                         String departureTime, int price, int totalSeats, int availableSeats) {
        this.id = id;
        this.fromStation = fromStation;
        this.toStation = toStation;
        this.travelDate = travelDate;
        this.departureTime = departureTime;
        this.price = price;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.nameTrain=nameTrain;

    }
    public TrainSchedule(int id,String nameTrain, String fromStation, String toStation, String travelDate,
                         String departureTime, int price,  int availableSeats) {
        this.id = id;
        this.fromStation = fromStation;
        this.toStation = toStation;
        this.travelDate = travelDate;
        this.departureTime = departureTime;
        this.price = price;
        this.availableSeats = availableSeats;
        this.nameTrain=nameTrain;

    }
    // Constructor tạo mới
    public TrainSchedule(  String nameTrain, String fromStation, String toStation, String travelDate,
                         String departureTime, int price, int totalSeats, int availableSeats) {
        this(0,nameTrain, fromStation, toStation, travelDate, departureTime, price, totalSeats, totalSeats);
    }

    // GETTER & SETTER
    public int getId() { return id; }
    public  String getNameTrain(){ return  nameTrain;}
    public String getFromStation() { return fromStation; }
    public String getToStation() { return toStation; }
    public String getTravelDate() { return travelDate; }
    public String getDepartureTime() { return departureTime; }
    public int getPrice() { return price; }
    public int getTotalSeats() { return totalSeats; }
    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int seats) { this.availableSeats = seats; }


    public void setId(int id) { this.id=id;}

}
