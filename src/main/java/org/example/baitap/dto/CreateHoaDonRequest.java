package org.example.baitap.dto;

/**
 * DTO nhận từ frontend (POST /api/hoa-don) và từ Flutter app.
 *
 * JSON mẫu từ Flutter:
 * {
 *   "maHoaDon":      "HD-XXXX",         // optional — server tự sinh nếu thiếu
 *   "maPhieuDat":    "PDat-001",
 *   "maKhuyenMai":   "KM-001",          // nullable
 *   "tongTien":      150000,
 *   "ngayLap":       "2026-06-06T10:00:00",  // optional — server dùng now()
 *   "billThanhToan": "https://…/bill.jpg"
 * }
 */
public class CreateHoaDonRequest {

    private String maHoaDon;       // server tự sinh nếu null/blank
    private String maPhieuDat;
    private String maKhuyenMai;    // nullable
    private double tongTien;
    private String ngayLap;        // ISO string — server ưu tiên dùng LocalDateTime.now()
    private String billThanhToan;

    // ─── Getters & Setters ───────────────────────────────────────────────────
    public String getMaHoaDon()                      { return maHoaDon; }
    public void   setMaHoaDon(String v)              { this.maHoaDon = v; }

    public String getMaPhieuDat()                    { return maPhieuDat; }
    public void   setMaPhieuDat(String v)            { this.maPhieuDat = v; }

    public String getMaKhuyenMai()                   { return maKhuyenMai; }
    public void   setMaKhuyenMai(String v)           { this.maKhuyenMai = v; }

    public double getTongTien()                      { return tongTien; }
    public void   setTongTien(double v)              { this.tongTien = v; }

    public String getNgayLap()                       { return ngayLap; }
    public void   setNgayLap(String v)               { this.ngayLap = v; }

    public String getBillThanhToan()                 { return billThanhToan; }
    public void   setBillThanhToan(String v)         { this.billThanhToan = v; }
}
