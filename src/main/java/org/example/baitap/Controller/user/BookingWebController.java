//package org.example.baitap.Controller.user;
//
//import org.example.baitap.Entities.CumSanEntity;
//import org.example.baitap.service.CumSanService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
///**
// * Controller render trang chọn slot đặt sân (booking_schedule.html)
// *
// * URL: /booking?maCumSan=CUM_Q1_01
// *
// * Được gọi từ:
// *   - homescreen.html  → khi user bấm "Đặt sân" vào 1 cụm sân
// *   - danh-sach-cum-san.html → nút "Đặt sân" trong từng card
// *
// * Template cần: model có attribute "cumSan" (CumSanEntity)
// *   th:text="${cumSan?.tenCumSan}"
// *   th:text="${cumSan?.diaChi}"
// *   ...
// */
//@Controller
//public class BookingWebController {
//
//    @Autowired
//    private CumSanService cumSanService;
//
//    @GetMapping("/booking")
//    public String bookingPage(
//            @RequestParam(required = false) String maCumSan,
//            Model model
//    ) {
//        if (maCumSan == null || maCumSan.isBlank()) {
//            // Không có maCumSan → về trang chủ
//            return "redirect:/web/home";
//        }
//
//        CumSanEntity cumSan = cumSanService.getCumSanInfo(maCumSan);
//
//        if (cumSan == null) {
//            // Cụm sân không tồn tại → về trang chủ
//            return "redirect:/web/home";
//        }
//
//        // Đẩy object cumSan xuống template
//        // Template dùng: th:text="${cumSan?.tenCumSan}", ${cumSan?.diaChi}, ...
//        // JS trong template đọc: /*[[${cumSan?.maCumSan}]]*/
//        model.addAttribute("cumSan", cumSan);
//
//        return "booking_schedule"; // → resources/templates/booking_schedule.html
//    }
//}
package org.example.baitap.Controller.user;

import jakarta.servlet.http.HttpSession;
import org.example.baitap.Entities.CumSanEntity;
import org.example.baitap.dto.CreatePhieuDatRequest;
import org.example.baitap.service.CumSanService;
import org.example.baitap.service.PhieuDatSanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
public class BookingWebController {

    @Autowired private CumSanService      cumSanService;
    @Autowired private PhieuDatSanService phieuDatSanService;

    // =========================================================================
    // GET /booking?maCumSan=CUM_Q1_01
    // Hiển thị trang chọn slot đặt sân
    // =========================================================================
    @GetMapping("/booking")
    public String bookingPage(
            @RequestParam(required = false) String maCumSan,
            Model model) {

        if (maCumSan == null || maCumSan.isBlank()) {
            return "redirect:/web/home";
        }

        CumSanEntity cumSan = cumSanService.getCumSanInfo(maCumSan);
        if (cumSan == null) {
            return "redirect:/web/home";
        }

        model.addAttribute("cumSan", cumSan);
        return "booking_schedule";
    }

    // =========================================================================
    // POST /booking/confirm
    // Nhận dữ liệu từ modal xác nhận → tạo phiếu đặt → redirect sang hóa đơn
    // =========================================================================
    @PostMapping("/booking/confirm")
    public String confirmBooking(
            @RequestParam String maSan,
            @RequestParam String maCumSan,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime batDau,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime ketThuc,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // 1. Kiểm tra đăng nhập
        String username = (String) session.getAttribute("username");
        if (username == null || username.isBlank()) {
            return "redirect:/login";
        }

        // 2. Tạo request gửi xuống service
        CreatePhieuDatRequest req = new CreatePhieuDatRequest();
        req.setMaNguoiDung(username);
        req.setMaSan(maSan);
        req.setBatDau(batDau);
        req.setKetThuc(ketThuc);

        // 3. Gọi service tạo phiếu → nhận về maPhieuDat
        String maPhieuDat = phieuDatSanService.createPhieuDat(req);

        // 4. Thất bại → quay lại trang đặt sân với thông báo lỗi
        if (maPhieuDat == null) {
            redirectAttributes.addFlashAttribute("error",
                    "Đặt sân thất bại! Khung giờ này có thể đã được đặt, vui lòng chọn lại.");
            return "redirect:/booking?maCumSan=" + maCumSan;
        }

        // 5. Thành công → sang trang hóa đơn
        return "redirect:/get-hoa-don/" + maPhieuDat;
    }

}
