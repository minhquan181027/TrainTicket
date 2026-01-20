package model;

public class BankAccount {
    private String accountNumber;
    private String bankName;
    private int userId;
    private String accountHolderName;
    private String password;
    private String  otpCode;
    private float balance;

    public BankAccount(String accountNumber, String bankName, int userId,
                       String password, String otpCode, float balance) {
        this.accountNumber = accountNumber;
        this.bankName = bankName;
        this.userId = userId;
        this.password = password;
        this.otpCode = otpCode;
        this.balance = balance;
    }
    public BankAccount(String accountNumber, String bankName, int userId,
                       String password, String otpCode) {
        this.accountNumber = accountNumber;
        this.bankName = bankName;
        this.userId = userId;
        this.password = password;
        this.otpCode = otpCode;
    }
    public  String getAccountNumber(){ return  accountNumber;}
    public  String getBankName(){ return  bankName;}
    public  String getPassword(){ return  password;}
    public  String getOtpCode(){ return  otpCode;}

}
