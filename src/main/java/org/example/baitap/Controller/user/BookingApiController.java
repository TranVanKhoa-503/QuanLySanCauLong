package org.example.baitap.Controller.user;

import org.example.baitap.Entities.PhieuDatSanEntity;
import org.example.baitap.Entities.SanEntity;
import org.example.baitap.dto.CreatePhieuDatRequest;
import org.example.baitap.service.PhieuDatSanService;
import org.example.baitap.service.SanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST API Controller - trả về JSON cho JavaScript trong trang booking_schedule.html
 *
 * Các endpoint này được JS fetch() gọi trực tiếp:
 *   GET  /api/san/cum-san/{maCumSan}        → lấy danh sách sân của 1 cụm
 *   GET  /api/phieu-dat/ngay?ngay=2026-06-07 → lấy phiếu đã đặt trong ngày
 *   POST /api/phieu-dat                      → tạo phiếu đặt mới, trả về JSON
 */
@RestController // @RestController = @Controller + @ResponseBody → mọi method đều trả JSON
@RequestMapping("/api")
public class BookingApiController {

    @Autowired
    private SanService sanService;

    @Autowired
    private PhieuDatSanService phieuDatSanService;

    // ─────────────────────────────────────────────────────────────
    // 1. LẤY DANH SÁCH SÂN THEO CỤM (chỉ sân đang ACTIVE)
    //    JS gọi: fetch(`/api/san/cum-san/${maCumSan}`)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/san/cum-san/{maCumSan}")
    public List<SanEntity> getSanTheoCum(@PathVariable String maCumSan) {
        // getSanTheoCum() trong SanService chỉ trả sân có trangThai = true
        return sanService.getSanTheoCum(maCumSan);
    }

    // ─────────────────────────────────────────────────────────────
    // 2. LẤY PHIẾU ĐÃ ĐẶT TRONG NGÀY
    //    JS gọi: fetch(`/api/phieu-dat/ngay?ngay=2026-06-07`)
    //    Trang booking dùng để tô màu slot "Đã đặt" / "Chờ xác nhận"
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/phieu-dat/ngay")
    public List<PhieuDatSanEntity> getPhieuDatTheoNgay(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay
    ) {
        return phieuDatSanService.getPhieuDatTheoNgay(ngay);
    }

    // ─────────────────────────────────────────────────────────────
    // 3. TẠO PHIẾU ĐẶT SÂN (nhận JSON từ JS, trả JSON về)
    //    JS gọi: fetch('/api/phieu-dat', { method:'POST', body: JSON.stringify({...}) })
    //    Sau khi thành công JS redirect: /invoice?maPhieuDat=...&maCumSan=...
    //
    //    Body JSON cần gửi lên:
    //    {
    //      "maSan": "SAN_01",
    //      "maNguoiDung": "user123",
    //      "batDau": "2026-06-07T08:00:00",
    //      "ketThuc": "2026-06-07T10:00:00"
    //    }
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/phieu-dat")
    public ResponseEntity<?> createPhieuDat(@RequestBody CreatePhieuDatRequest request) {
        try {
            // Nhận String thay vì Entity
            String maPhieuDat = phieuDatSanService.createPhieuDat(request);

            if (maPhieuDat == null) {
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "Khung giờ đã được đặt, vui lòng chọn lại"));
            }

            // Lấy lại entity để trả tongTien, trangThai
            PhieuDatSanEntity saved = phieuDatSanService.getPhieuDat(maPhieuDat);

            return ResponseEntity.ok(Map.of(
                    "maPhieuDat", saved.getMaPhieuDat(),
                    "tongTien",   saved.getTongTien(),
                    "trangThai",  saved.getTrangThai()
            ));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}