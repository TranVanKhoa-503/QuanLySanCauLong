// dto/CumSanStatDTO.java
package org.example.baitap.dto;

public class CumSanStatDTO {
    private String maCumSan;
    private String tenCumSan;
    private String diaChi;
    private long soLanDat;
    private long soSanDaDat;

    public CumSanStatDTO() {}
    public CumSanStatDTO(String maCumSan, String tenCumSan, String diaChi, long soLanDat, long soSanDaDat) {
        this.maCumSan = maCumSan;
        this.tenCumSan = tenCumSan;
        this.diaChi = diaChi;
        this.soLanDat = soLanDat;
        this.soSanDaDat = soSanDaDat;
    }

    public String getMaCumSan() { return maCumSan; }
    public void setMaCumSan(String maCumSan) { this.maCumSan = maCumSan; }
    public String getTenCumSan() { return tenCumSan; }
    public void setTenCumSan(String tenCumSan) { this.tenCumSan = tenCumSan; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public long getSoLanDat() { return soLanDat; }
    public void setSoLanDat(long soLanDat) { this.soLanDat = soLanDat; }
    public long getSoSanDaDat() { return soSanDaDat; }
    public void setSoSanDaDat(long soSanDaDat) { this.soSanDaDat = soSanDaDat; }
}