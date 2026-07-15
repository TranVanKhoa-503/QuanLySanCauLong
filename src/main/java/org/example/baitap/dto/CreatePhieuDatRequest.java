package org.example.baitap.dto;

import java.time.LocalDateTime;

/**
 * DTO dùng trong POST /booking/confirm
 * Truyền từ BookingWebController xuống PhieuDatSanService.createPhieuDat()
 */
public class CreatePhieuDatRequest {

    private String        maNguoiDung;
    private String        maSan;
    private LocalDateTime batDau;
    private LocalDateTime ketThuc;

    public String        getMaNguoiDung()               { return maNguoiDung; }
    public void          setMaNguoiDung(String v)        { this.maNguoiDung = v; }

    public String        getMaSan()                     { return maSan; }
    public void          setMaSan(String v)              { this.maSan = v; }

    public LocalDateTime getBatDau()                    { return batDau; }
    public void          setBatDau(LocalDateTime v)      { this.batDau = v; }

    public LocalDateTime getKetThuc()                   { return ketThuc; }
    public void          setKetThuc(LocalDateTime v)     { this.ketThuc = v; }
}
