package org.example.baitap.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DTO dùng trong Thymeleaf: ${booking.tenCumSan}, ${booking.batDau}, v.v.
 * Khớp với các th:text trong invoice.html gốc.
 */
public class InvoiceBookingDTO {

    private String        maPhieuDat;
    private String        tenCumSan;
    private String        tenSan;
    private String        diaChi;
    private LocalDateTime batDau;
    private LocalDateTime ketThuc;
    private double        tongTien;
    private String        trangThai;

    // ─── Getters & Setters ───────────────────────────────────────────────────
    public String        getMaPhieuDat()             { return maPhieuDat; }
    public void          setMaPhieuDat(String v)     { this.maPhieuDat = v; }

    public String        getTenCumSan()              { return tenCumSan; }
    public void          setTenCumSan(String v)      { this.tenCumSan = v; }

    public String        getTenSan()                 { return tenSan; }
    public void          setTenSan(String v)         { this.tenSan = v; }

    public String        getDiaChi()                 { return diaChi; }
    public void          setDiaChi(String v)         { this.diaChi = v; }

    public LocalDateTime getBatDau()                 { return batDau; }
    public void          setBatDau(LocalDateTime v)  { this.batDau = v; }

    public LocalDateTime getKetThuc()                { return ketThuc; }
    public void          setKetThuc(LocalDateTime v) { this.ketThuc = v; }

    public double        getTongTien()               { return tongTien; }
    public void          setTongTien(double v)       { this.tongTien = v; }

    public String        getTrangThai()              { return trangThai; }
    public void          setTrangThai(String v)      { this.trangThai = v; }

    // ─── Computed helpers (Thymeleaf có thể gọi getter) ─────────────────────

    /** "07:00 – 09:00" */
    public String getThoiGian() {
        if (batDau == null || ketThuc == null) return "---";
        DateTimeFormatter hm = DateTimeFormatter.ofPattern("HH:mm");
        return batDau.format(hm) + " – " + ketThuc.format(hm);
    }

    /** "01/06/2026" */
    public String getNgayChoi() {
        if (batDau == null) return "---";
        return batDau.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    /** Tổng số giờ đặt */
    public double getTongGio() {
        if (batDau == null || ketThuc == null) return 0;
        return java.time.Duration.between(batDau, ketThuc).toMinutes() / 60.0;
    }
}
