package org.example.baitap.api;

import jakarta.servlet.http.HttpSession;
import org.example.baitap.service.PhieuDatSanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/phieu-dat-san")
public class PhieuDatSanController {

    @Autowired
    private PhieuDatSanService phieuDatSanService;

    // GET /phieu-dat-san/lich-su/{username}
    // Lấy toàn bộ lịch sử đặt sân của một user
    @GetMapping("/lich-su/{username}")
    public ResponseEntity<?> getLichSuDatSan(@PathVariable String username) {
        var result = phieuDatSanService.getPhieuDatSanTheoUser(username);
        return ResponseEntity.ok(result);
    }

    // GET /phieu-dat-san/chi-tiet/{maPhieuDat}
    // Xem chi tiết một phiếu đặt sân
    @GetMapping("/chi-tiet/{maPhieuDat}")
    public ResponseEntity<?> getChiTietPhieuDat(@PathVariable String maPhieuDat) {
        var result = phieuDatSanService.getPhieuDat(maPhieuDat);
        if (result != null) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.notFound().build();
    }

    // DELETE /phieu-dat-san/huy/{maPhieuDat}
    // Hủy phiếu đặt sân
    @DeleteMapping("/huy/{maPhieuDat}")
    public ResponseEntity<?> huyPhieuDat(@PathVariable String maPhieuDat) {
        try {
            phieuDatSanService.deletePhieuDat(maPhieuDat);
            return ResponseEntity.ok("Hủy phiếu đặt sân thành công!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Hủy thất bại: " + e.getMessage());
        }
    }
}