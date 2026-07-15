package org.example.baitap.dto;

public class BankAccountDTO {
    private String tenNganHang;
    private String soTaiKhoan;
    private String chuTaiKhoan;

    public BankAccountDTO() {}

    public BankAccountDTO(String tenNganHang, String soTaiKhoan, String chuTaiKhoan) {
        this.tenNganHang = tenNganHang;
        this.soTaiKhoan  = soTaiKhoan;
        this.chuTaiKhoan = chuTaiKhoan;
    }

    public String getTenNganHang()              { return tenNganHang; }
    public void   setTenNganHang(String v)      { this.tenNganHang = v; }

    public String getSoTaiKhoan()               { return soTaiKhoan; }
    public void   setSoTaiKhoan(String v)       { this.soTaiKhoan = v; }

    public String getChuTaiKhoan()              { return chuTaiKhoan; }
    public void   setChuTaiKhoan(String v)      { this.chuTaiKhoan = v; }
}
