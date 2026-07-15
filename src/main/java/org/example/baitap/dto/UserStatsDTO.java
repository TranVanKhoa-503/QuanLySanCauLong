// dto/UserStatsDTO.java
package org.example.baitap.dto;

import org.example.baitap.Entities.PhieuDatSanEntity;

import java.util.List;

public class UserStatsDTO {
    private String username;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String role;

    // Thống kê
    private long tongPhieuDat;
    private long phieuDangChoXuLy;   // trangThai = "PENDING"
    private long phieuHoanThanh;     // trangThai = "DONE"
    private long phieuHuy;           // trangThai = "CANCELLED"
    private double tongChiTieu;      // tổng tongTien của hóa đơn
    private long tongHoaDon;

    // CumSan đã đặt (tên, số lần)
    private java.util.List<CumSanStatDTO> cumSanDaDat;
    private List<PhieuDatSanEntity> phieuGanNhat;
    public UserStatsDTO() {}

    // Getters & Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public long getTongPhieuDat() { return tongPhieuDat; }
    public void setTongPhieuDat(long tongPhieuDat) { this.tongPhieuDat = tongPhieuDat; }
    public long getPhieuDangChoXuLy() { return phieuDangChoXuLy; }
    public void setPhieuDangChoXuLy(long phieuDangChoXuLy) { this.phieuDangChoXuLy = phieuDangChoXuLy; }
    public long getPhieuHoanThanh() { return phieuHoanThanh; }
    public void setPhieuHoanThanh(long phieuHoanThanh) { this.phieuHoanThanh = phieuHoanThanh; }
    public long getPhieuHuy() { return phieuHuy; }
    public void setPhieuHuy(long phieuHuy) { this.phieuHuy = phieuHuy; }
    public double getTongChiTieu() { return tongChiTieu; }
    public void setTongChiTieu(double tongChiTieu) { this.tongChiTieu = tongChiTieu; }
    public long getTongHoaDon() { return tongHoaDon; }
    public void setTongHoaDon(long tongHoaDon) { this.tongHoaDon = tongHoaDon; }
    public java.util.List<CumSanStatDTO> getCumSanDaDat() { return cumSanDaDat; }
    public void setCumSanDaDat(java.util.List<CumSanStatDTO> cumSanDaDat) { this.cumSanDaDat = cumSanDaDat; }
    public List<PhieuDatSanEntity> getPhieuGanNhat() { return phieuGanNhat; }
    public void setPhieuGanNhat(List<PhieuDatSanEntity> phieuGanNhat) { this.phieuGanNhat = phieuGanNhat; }

}