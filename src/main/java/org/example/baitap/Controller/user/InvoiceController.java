//package org.example.baitap.Controller.user;
//
//import jakarta.servlet.http.HttpSession;
//import org.example.baitap.Entities.HoaDonEntity;
//import org.example.baitap.dto.InvoiceBookingDTO;
//import org.example.baitap.dto.InvoiceSubmitRequest;
//import org.example.baitap.service.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.time.LocalDateTime;
//import java.util.Map;
//import java.util.UUID;
//
//@Controller
//public class InvoiceController {
//
//    @Autowired private HoaDonService       hoaDonService;
//    @Autowired private PhieuDatSanService  phieuDatSanService;
//    @Autowired private SanService          sanService;
//    @Autowired private CumSanService       cumSanService;
//    @Autowired private KhuyenMaiService    khuyenMaiService;
//    @Autowired private UserService         userService;        // ← thay AccountService
//    @Autowired private FileUploadService   fileUploadService;
//
//    // =========================================================================
//    // GET /get-hoa-don/{maPhieuDat}
//    // Hiển thị trang hóa đơn — được gọi sau khi đặt sân thành công
//    // =========================================================================
//    @GetMapping("/get-hoa-don/{maPhieuDat}")
//    public String getHoaDon(@PathVariable String maPhieuDat,
//                            HttpSession session,
//                            Model model) {
//
//        // 1. Lấy username từ session
//        String username = (String) session.getAttribute("username");
//
//        // 2. Thông tin phiếu đặt
//        var phieuDat = phieuDatSanService.getPhieuDat(maPhieuDat);
//        if (phieuDat == null) {
//            model.addAttribute("error", "Không tìm thấy phiếu đặt: " + maPhieuDat);
//            return "error";
//        }
//
//        // 3. Thông tin sân và cụm sân
//        var san     = sanService.getSanInfo(phieuDat.getMaSan());
//        var cumSan  = (san != null) ? cumSanService.getCumSanInfo(san.getMaCumSan()) : null;
//
//        // 4. Thông tin người dùng
//        // userInfo() trả về Optional<UserEntity> — dùng orElse(null) để lấy entity
//        var user = (username != null)
//                ? userService.userInfo(username).orElse(null)
//                : null;
//
//        // 5. Danh sách voucher của user (chỉ lấy còn hạn)
//        var promoList = (username != null)
//                ? khuyenMaiService.getKhuyenMaiCuaUser(username)
//                : java.util.Collections.emptyList();
//
//        // 6. Hóa đơn nếu đã tồn tại (trường hợp xem lại)
//        var hoaDon = hoaDonService.getHoaDon(maPhieuDat);
//
//        // 7. QR — dùng VietQR hoặc placeholder
//        String qrUrl = buildQrUrl(phieuDat.getTongTien(), maPhieuDat);
//
//        // 8. Build InvoiceBookingInfo để view dùng
//        InvoiceBookingDTO bookingDTO = buildBookingDTO(phieuDat, san, cumSan);
//
//        model.addAttribute("maPhieuDat",  maPhieuDat);
//        model.addAttribute("hoaDon",      hoaDon);
//        model.addAttribute("booking",     bookingDTO);
//        model.addAttribute("user",        user);
//        model.addAttribute("bankList",    hoaDonService.getBankList());
//        model.addAttribute("promoList",   promoList);
//        model.addAttribute("qrImageUrl",  qrUrl);
//        model.addAttribute("username",    username);
//
//        return "invoice/invoice";   // templates/invoice/invoice.html
//    }
//
//    // =========================================================================
//    // POST /api/hoa-don
//    // Tạo hóa đơn từ JS fetch (sau khi upload bill xong)
//    // Body JSON: { maPhieuDat, maKhuyenMai, tongTien, billThanhToan }
//    // =========================================================================
//    @PostMapping("/api/hoa-don")
//    @ResponseBody
//    public ResponseEntity<?> submitInvoice(
//            @RequestBody InvoiceSubmitRequest req,
//            HttpSession session) {
//
//        String username = (String) session.getAttribute("username");
//
//        // Validate
//        if (req.getMaPhieuDat() == null || req.getMaPhieuDat().isBlank()) {
//            return ResponseEntity.badRequest()
//                    .body(Map.of("error", "Thiếu maPhieuDat"));
//        }
//        if (req.getBillThanhToan() == null || req.getBillThanhToan().isBlank()) {
//            return ResponseEntity.badRequest()
//                    .body(Map.of("error", "Chưa có bill thanh toán"));
//        }
//        // Kiểm tra đã tạo hóa đơn chưa
//        if (hoaDonService.getHoaDon(req.getMaPhieuDat()) != null) {
//            return ResponseEntity.ok(Map.of(
//                    "success", true,
//                    "message", "Hóa đơn đã tồn tại"
//            ));
//        }
//
//        // Tạo entity
//        HoaDonEntity hd = new HoaDonEntity();
//        hd.setMaHoaDon("HD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
//        hd.setMaPhieuDat(req.getMaPhieuDat());
//        hd.setMaKhuyenMai(req.getMaKhuyenMai());   // null-safe
//        hd.setTongTien(req.getTongTien());
//        hd.setBillThanhToan(req.getBillThanhToan());
//        hd.setNgayLap(LocalDateTime.now());
////        hd.setMaNguoiDung(username);
//
//        boolean ok = hoaDonService.addHoaDon(hd);
//        if (!ok) {
//            return ResponseEntity.internalServerError()
//                    .body(Map.of("error", "Lưu hóa đơn thất bại"));
//        }
//
//        return ResponseEntity.ok(Map.of(
//                "success",   true,
//                "maHoaDon",  hd.getMaHoaDon()
//        ));
//    }
//
//    // =========================================================================
//    // POST /api/upload/bill
//    // Upload ảnh bill từ JS fetch — trả về URL đã lưu
//    // =========================================================================
//    @PostMapping("/api/upload/bill")
//    @ResponseBody
//    public ResponseEntity<?> uploadBill(
//            @RequestParam("file") MultipartFile file) {
//
//        if (file.isEmpty()) {
//            return ResponseEntity.badRequest()
//                    .body(Map.of("error", "File trống"));
//        }
//
//        // Kiểm tra định dạng
//        String contentType = file.getContentType();
//        if (contentType == null || !contentType.startsWith("image/")) {
//            return ResponseEntity.badRequest()
//                    .body(Map.of("error", "Chỉ chấp nhận ảnh JPG/PNG"));
//        }
//
//        // Kiểm tra kích thước (5 MB)
//        if (file.getSize() > 5 * 1024 * 1024) {
//            return ResponseEntity.badRequest()
//                    .body(Map.of("error", "Ảnh tối đa 5MB"));
//        }
//
//        try {
//            String url = fileUploadService.uploadBill(file);
//            return ResponseEntity.ok(Map.of("url", url));
//        } catch (Exception e) {
//            return ResponseEntity.internalServerError()
//                    .body(Map.of("error", "Upload thất bại: " + e.getMessage()));
//        }
//    }
//
//    // ─── Helpers ─────────────────────────────────────────────────────────────
//
//    /**
//     * Tạo URL QR VietQR động theo số tiền.
//     * Format: https://img.vietqr.io/image/{bank}-{account}-compact.jpg?amount={amount}&addInfo={info}
//     * Nếu chưa cấu hình thì trả về placeholder.
//     */
//    private String buildQrUrl(double amount, String maPhieuDat) {
//        // Thay BankID và AccountNo theo tài khoản thực của bạn
//        String bankId   = "MB";            // mã ngân hàng VietQR
//        String accountNo = "0383222791";   // số tài khoản
//        String info = "Dat san " + maPhieuDat;
//
//        return String.format(
//                "https://img.vietqr.io/image/%s-%s-compact.jpg?amount=%d&addInfo=%s",
//                bankId, accountNo, (long) amount,
//                java.net.URLEncoder.encode(info, java.nio.charset.StandardCharsets.UTF_8)
//        );
//    }
//
//    /**
//     * Gom thông tin phiếu đặt + sân + cụm sân vào một DTO để Thymeleaf dùng.
//     */
//    private InvoiceBookingDTO buildBookingDTO(
//            org.example.baitap.Entities.PhieuDatSanEntity phieuDat,
//            org.example.baitap.Entities.SanEntity san,
//            org.example.baitap.Entities.CumSanEntity cumSan) {
//
//        InvoiceBookingDTO dto = new InvoiceBookingDTO();
//        dto.setMaPhieuDat(phieuDat.getMaPhieuDat());
//        dto.setBatDau(phieuDat.getBatDau());
//        dto.setKetThuc(phieuDat.getKetThuc());
//        dto.setTongTien(phieuDat.getTongTien());
//        dto.setTrangThai(phieuDat.getTrangThai());
//        dto.setTenSan(san    != null ? san.getTenSan()        : "---");
//        dto.setTenCumSan(cumSan != null ? cumSan.getTenCumSan()  : "---");
//        dto.setDiaChi(cumSan != null ? cumSan.getDiaChi()     : "---");
//        return dto;
//    }
//}
package org.example.baitap.Controller.user;

import jakarta.servlet.http.HttpSession;
import org.example.baitap.Entities.HoaDonEntity;
import org.example.baitap.dto.InvoiceBookingDTO;
import org.example.baitap.dto.InvoiceSubmitRequest;
import org.example.baitap.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Controller
public class InvoiceController {

    @Autowired private HoaDonService       hoaDonService;
    @Autowired private PhieuDatSanService  phieuDatSanService;
    @Autowired private SanService          sanService;
    @Autowired private CumSanService       cumSanService;
    @Autowired private KhuyenMaiService    khuyenMaiService;
    @Autowired private UserService         userService;        // ← thay AccountService
    @Autowired private FileUploadService   fileUploadService;

    // =========================================================================
    // GET /get-hoa-don/{maPhieuDat}
    // Hiển thị trang hóa đơn — được gọi sau khi đặt sân thành công
    // =========================================================================
    @GetMapping("/get-hoa-don/{maPhieuDat}")
    public String getHoaDon(@PathVariable String maPhieuDat,
                            HttpSession session,
                            Model model) {

        // 1. Lấy username từ session
        String username = (String) session.getAttribute("username");

        // 2. Thông tin phiếu đặt
        var phieuDat = phieuDatSanService.getPhieuDat(maPhieuDat);
        if (phieuDat == null) {
            model.addAttribute("error", "Không tìm thấy phiếu đặt: " + maPhieuDat);
            return "error";
        }

        // 3. Thông tin sân và cụm sân
        var san     = sanService.getSanInfo(phieuDat.getMaSan());
        var cumSan  = (san != null) ? cumSanService.getCumSanInfo(san.getMaCumSan()) : null;

        // 4. Thông tin người dùng
        // userInfo() trả về Optional<UserEntity> — dùng orElse(null) để lấy entity
        var user = (username != null)
                ? userService.userInfo(username).orElse(null)
                : null;

        // 5. Danh sách voucher của user (chỉ lấy còn hạn)
        var promoList = (username != null)
                ? khuyenMaiService.getKhuyenMaiCuaUser(username)
                : java.util.Collections.emptyList();

        // 6. Hóa đơn nếu đã tồn tại (trường hợp xem lại)
        var hoaDon = hoaDonService.getHoaDon(maPhieuDat);

        // 7. QR — dùng VietQR hoặc placeholder
        String qrUrl = buildQrUrl(phieuDat.getTongTien(), maPhieuDat);

        // 8. Build InvoiceBookingInfo để view dùng
        InvoiceBookingDTO bookingDTO = buildBookingDTO(phieuDat, san, cumSan);

        model.addAttribute("maPhieuDat",  maPhieuDat);
        model.addAttribute("hoaDon",      hoaDon);
        model.addAttribute("booking",     bookingDTO);
        model.addAttribute("user",        user);
        model.addAttribute("bankList",    hoaDonService.getBankList());
        model.addAttribute("promoList",   promoList);
        model.addAttribute("qrImageUrl",  qrUrl);
        model.addAttribute("username",    username);

        return "invoice/invoice";   // templates/invoice/invoice.html
    }

    // =========================================================================
    // POST /api/hoa-don
    // Tạo hóa đơn từ JS fetch (sau khi upload bill xong)
    // Body JSON: { maPhieuDat, maKhuyenMai, tongTien, billThanhToan }
    // =========================================================================
    @PostMapping("/api/hoa-don")
    @ResponseBody
    public ResponseEntity<?> submitInvoice(
            @RequestBody InvoiceSubmitRequest req,
            HttpSession session) {

        String username = (String) session.getAttribute("username");

        // Validate
        if (req.getMaPhieuDat() == null || req.getMaPhieuDat().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Thiếu maPhieuDat"));
        }
        if (req.getBillThanhToan() == null || req.getBillThanhToan().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Chưa có bill thanh toán"));
        }
        // Kiểm tra đã tạo hóa đơn chưa
        if (hoaDonService.getHoaDon(req.getMaPhieuDat()) != null) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Hóa đơn đã tồn tại"
            ));
        }

        // Tạo entity
        HoaDonEntity hd = new HoaDonEntity();
        hd.setMaHoaDon("HD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        hd.setMaPhieuDat(req.getMaPhieuDat());
        hd.setMaKhuyenMai(req.getMaKhuyenMai());   // null-safe
        hd.setTongTien(req.getTongTien());
        hd.setBillThanhToan(req.getBillThanhToan());
        hd.setNgayLap(LocalDateTime.now());


        boolean ok = hoaDonService.addHoaDon(hd);
        if (!ok) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Lưu hóa đơn thất bại"));
        }

        return ResponseEntity.ok(Map.of(
                "success",   true,
                "maHoaDon",  hd.getMaHoaDon()
        ));
    }

    // =========================================================================
    // POST /api/upload/bill
    // Upload ảnh bill từ JS fetch — trả về URL đã lưu
    // =========================================================================
    @PostMapping("/api/upload/bill")
    @ResponseBody
    public ResponseEntity<?> uploadBill(
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "File trống"));
        }

        // Kiểm tra định dạng
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Chỉ chấp nhận ảnh JPG/PNG"));
        }

        // Kiểm tra kích thước (5 MB)
        if (file.getSize() > 5 * 1024 * 1024) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Ảnh tối đa 5MB"));
        }

        try {
            String url = fileUploadService.uploadBill(file);
            return ResponseEntity.ok(Map.of("url", url));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Upload thất bại: " + e.getMessage()));
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    /**
     * Tạo URL QR VietQR động theo số tiền.
     * Format: https://img.vietqr.io/image/{bank}-{account}-compact.jpg?amount={amount}&addInfo={info}
     * Nếu chưa cấu hình thì trả về placeholder.
     */
    private String buildQrUrl(double amount, String maPhieuDat) {
        // Thay BankID và AccountNo theo tài khoản thực của bạn
        String bankId   = "MB";            // mã ngân hàng VietQR
        String accountNo = "0383222791";   // số tài khoản
        String info = "Dat san " + maPhieuDat;

        return String.format(
                "https://img.vietqr.io/image/%s-%s-compact.jpg?amount=%d&addInfo=%s",
                bankId, accountNo, (long) amount,
                java.net.URLEncoder.encode(info, java.nio.charset.StandardCharsets.UTF_8)
        );
    }

    /**
     * Gom thông tin phiếu đặt + sân + cụm sân vào một DTO để Thymeleaf dùng.
     */
    private InvoiceBookingDTO buildBookingDTO(
            org.example.baitap.Entities.PhieuDatSanEntity phieuDat,
            org.example.baitap.Entities.SanEntity san,
            org.example.baitap.Entities.CumSanEntity cumSan) {

        InvoiceBookingDTO dto = new InvoiceBookingDTO();
        dto.setMaPhieuDat(phieuDat.getMaPhieuDat());
        dto.setBatDau(phieuDat.getBatDau());
        dto.setKetThuc(phieuDat.getKetThuc());
        dto.setTongTien(phieuDat.getTongTien());
        dto.setTrangThai(phieuDat.getTrangThai());
        dto.setTenSan(san    != null ? san.getTenSan()        : "---");
        dto.setTenCumSan(cumSan != null ? cumSan.getTenCumSan()  : "---");
        dto.setDiaChi(cumSan != null ? cumSan.getDiaChi()     : "---");
        return dto;
    }
}
