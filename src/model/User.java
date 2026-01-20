package model;

public class User {
    private int id;
    private String name;
    private String phone;
    private String password;
    private boolean isAdmin;

    // Constructor khi lấy từ DB
    public User(int id, String name, String phone, String password, boolean isAdmin) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.password = password;
        this.isAdmin = isAdmin;
    }

    // Constructor khi đăng ký user bình thường
    public User(String name, String phone, String password) {
        this(0, name, phone, password, false);
    }

    // GETTER
    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public boolean isAdmin() { return isAdmin; }
}
