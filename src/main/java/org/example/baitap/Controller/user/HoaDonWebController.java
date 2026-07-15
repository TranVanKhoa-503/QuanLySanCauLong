package org.example.baitap.Controller.user;

import jakarta.servlet.http.HttpSession;
import org.example.baitap.Entities.HoaDonEntity;
import org.example.baitap.dto.CreateHoaDonRequest;
import org.example.baitap.service.HoaDonService;
import org.example.baitap.service.KhuyenMaiService;
import org.example.baitap.service.PhieuDatSanService;
import org.example.baitap.service.SanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/web/hoa-don") // Định tuyến gốc cho toàn bộ chức năng hóa đơn
public class HoaDonWebController {

    @Autowired
    private HoaDonService hoaDonService;
    @Autowired
    private PhieuDatSanService phieuDatSanService;
    @Autowired
    private SanService sanService;
    @Autowired
    private KhuyenMaiService khuyenMaiService;

    // ==========================================
    // 1. TẠO HÓA ĐƠN TRUYỀN THỐNG (FORM POST)
    // ==========================================
    @PostMapping("/tao-hoa-don")
    public String addHoaDon(@ModelAttribute("hoadon") HoaDonEntity hoadon, Model model) {
        try {
            hoaDonService.addHoaDon(hoadon);
            return "redirect:/web/hoa-don/get-hoa-don/" + hoadon.getMaPhieuDat();
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Tạo hóa đơn thất bại: " + e.getMessage());
            return "bao-loi";
        }
    }

    // ==========================================
    // 2. XEM CHI TIẾT HÓA ĐƠN ĐỂ CHUYỂN KHOẢN (Đã sửa map dữ liệu an toàn)
    // ==========================================
    @GetMapping("/get-hoa-don/{maPhieuDat}")
    public String getHoaDon(@PathVariable String maPhieuDat, HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/web/auth/login";
        }

        var phieuDat = phieuDatSanService.getPhieuDat(maPhieuDat);

        // Đóng gói thông tin text của sân vào Map phụ trợ như ta cấu trúc ở bước trước
        Map<String, Object> bookingMap = new HashMap<>();
        if (phieuDat != null) {
            bookingMap.put("maPhieuDat", phieuDat.getMaPhieuDat());
            bookingMap.put("batDau", phieuDat.getBatDau());
            bookingMap.put("ketThuc", phieuDat.getKetThuc());
            bookingMap.put("tongTien", phieuDat.getTongTien());

            var sanInfo = sanService.getSanInfo(phieuDat.getMaSan());
            bookingMap.put("tenSan", sanInfo != null ? sanInfo.getTenSan() : "---");
            bookingMap.put("tenCumSan", "SmashZone"); // Điền tên cụm mặc định hoặc từ service của bạn
            bookingMap.put("diaChi", "Địa chỉ cụm sân");
        }

        var hoaDon = hoaDonService.getHoaDon(maPhieuDat);
        var promoList = khuyenMaiService.getKhuyenMaiCuaUser(username);

        model.addAttribute("booking",    bookingMap); // Map bọc an toàn khớp với booking['tongTien']
        model.addAttribute("maPhieuDat", maPhieuDat);
        model.addAttribute("hoaDon",     hoaDon);
        model.addAttribute("bankList",   hoaDonService.getBankList());
        model.addAttribute("promoList",  promoList);
        model.addAttribute("qrImageUrl", "/images/qr-placeholder.png");
        model.addAttribute("username",   username);

        return "invoice"; // Trỏ thẳng vào src/main/resources/templates/invoice.html ngoài rìa
    }

    // ==========================================
    // 3. API XỬ LÝ THANH TOÁN (Hàm AJAX fetch gọi ngầm)
    // ==========================================
    @PostMapping("/hoa-don")
    @ResponseBody // BẮT BUỘC: Thêm chú thích này để trả ra JSON thay vì đi tìm file HTML
    public ResponseEntity<?> createHoaDon(@RequestBody CreateHoaDonRequest request) {
        if (request.getMaPhieuDat() == null || request.getMaPhieuDat().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Mã phiếu đặt sân không được để trống!");
        }
        if (request.getBillThanhToan() == null || request.getBillThanhToan().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Vui lòng cung cấp hình ảnh minh chứng biên lai!");
        }

        boolean ketQua = hoaDonService.codeThanhToanHoaDon(request);

        if (ketQua == true) {
            return ResponseEntity.ok().build(); // Trả về mã 200 OK thành công
        } else {
            return ResponseEntity.badRequest().body("Xử lý tạo hóa đơn thất bại!");
        }
    }

    // ==========================================
    // 4. TRANG CHI TIẾT VÉ ĐÃ THANH TOÁN (Khớp chuẩn URL /web/hoa-don/booking/detail/...)
    // ==========================================
    @GetMapping("/booking/detail/{maPhieuDat}")
    public String chiTietVeDaThanhToan(@PathVariable String maPhieuDat, HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/web/auth/login";
        }

        var phieuDat = phieuDatSanService.getPhieuDat(maPhieuDat);
        model.addAttribute("booking", phieuDat);
        model.addAttribute("username", username);

        return "booking/detail"; // Trỏ thẳng vào file templates/booking/detail.html bạn vừa tạo
    }
}