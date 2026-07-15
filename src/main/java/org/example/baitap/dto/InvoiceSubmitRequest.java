package org.example.baitap.dto;

/**
 * Body JSON gửi lên từ submitInvoice() trong invoice.html:
 * {
 *   "maPhieuDat":    "PDat-001",
 *   "maKhuyenMai":   "KM-001",    // null nếu không chọn voucher
 *   "tongTien":      135000.0,    // sau khi trừ khuyến mãi
 *   "billThanhToan": "https://…"  // URL đã upload
 * }
 */
public class InvoiceSubmitRequest {

    private String maPhieuDat;
    private String maKhuyenMai;   // nullable
    private double tongTien;
    private String billThanhToan;

    public String getMaPhieuDat()               { return maPhieuDat; }
    public void   setMaPhieuDat(String v)        { this.maPhieuDat = v; }

    public String getMaKhuyenMai()              { return maKhuyenMai; }
    public void   setMaKhuyenMai(String v)       { this.maKhuyenMai = v; }

    public double getTongTien()                 { return tongTien; }
    public void   setTongTien(double v)          { this.tongTien = v; }

    public String getBillThanhToan()            { return billThanhToan; }
    public void   setBillThanhToan(String v)     { this.billThanhToan = v; }
}
