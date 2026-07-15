package org.example.baitap.Controller.user;

import jakarta.servlet.http.HttpSession;
import org.example.baitap.Entities.PhieuDatSanEntity;
import org.example.baitap.Entities.SanEntity;
import org.example.baitap.dto.CreatePhieuDatRequest;
import org.example.baitap.service.PhieuDatSanService;
import org.example.baitap.service.SanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/web/phieu-dat-san")
public class PhieuDatSanWebController {

    @Autowired
    private PhieuDatSanService phieuDatSanService;
    @Autowired
    private SanService sanService;
    // ==========================================
    // 1. TÌM KIẾM THEO NGÀY (chỉ render HTML)
    // ==========================================
    // LƯU Ý: REST API /api/phieu-dat/ngay đã được tách sang BookingApiController
    // để JS fetch() gọi đúng URL /api/phieu-dat/ngay (không bị prefix /web/phieu-dat-san)
    @GetMapping("/theo-ngay")
    public String getTheoNgay(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay,
            Model model
    ) {
        // Đẩy danh sách và ngày vừa chọn xuống giao diện
        model.addAttribute("danhSachPhieuDat", phieuDatSanService.getPhieuDatTheoNgay(ngay));
        model.addAttribute("ngayChon", ngay);

        return "danh-sach-phieu-dat"; // Render file danh-sach-phieu-dat.html
    }

    // ==========================================
    // 2. XEM LỊCH SỬ CỦA USER
    // ==========================================
    @GetMapping("/get-theo-user/{username}")
    public String getPhieuDatForUser(@PathVariable String username, Model model) {

        model.addAttribute("danhSachPhieuDat", phieuDatSanService.getPhieuDatSanTheoUser(username));
        model.addAttribute("username", username);

        return "booking_history"; // Render file lich-su-dat-san.html
    }

    // ==========================================
    // 3. TẠO PHIẾU ĐẶT SÂN
    // ==========================================

//    // 3.1 Cần bổ sung hàm GET để hiển thị Form HTML cho khách hàng nhập liệu
//    @GetMapping("/create")
//    public String showCreateForm(Model model) {
//        model.addAttribute("request", new CreatePhieuDatRequest());
//        return "form_dat_san"; // Render file form-dat-san.html
//    }

    // 3.2 Đổi @RequestBody thành @ModelAttribute để hứng dữ liệu từ Form HTML
//    @PostMapping("/create")
//    public String createPhieuDat(@ModelAttribute("request") CreatePhieuDatRequest request, Model model) {
//        try {
//            phieuDatSanService.createPhieuDat(request);
//
//            // Nếu đặt thành công, chuyển hướng tự động về trang lịch sử của User đó
//            PhieuDatSanEntity phieu = phieuDatSanService.createPhieuDat(request);
//            return "redirect:/invoice?maPhieuDat=" + phieu.getMaPhieuDat() + "&maSan=" + request.getMaSan();
//        } catch (Exception e) {
//            // Nếu có lỗi (ví dụ: bị trùng giờ), báo lỗi và giữ người dùng ở lại trang Form
//            model.addAttribute("errorMessage", e.getMessage());
//            model.addAttribute("request", request); // Giữ lại các thông tin họ đã gõ
//            return "form_dat_san";
//        }
//    }
    @GetMapping("/create")
    public String showConfirm(
            @RequestParam String maSan,
            @RequestParam String batDau,
            @RequestParam String ketThuc,
            Model model) {

        CreatePhieuDatRequest request = new CreatePhieuDatRequest();
        request.setMaSan(maSan);
        request.setBatDau(LocalDateTime.parse(batDau));
        request.setKetThuc(LocalDateTime.parse(ketThuc));

        // Tính tổng giờ và tiền
        SanEntity san = sanService.getSanInfo(maSan);
        long phut = java.time.Duration.between(request.getBatDau(), request.getKetThuc()).toMinutes();
        double tongGio = phut / 60.0;
        double tongTien = tongGio * (san != null ? san.getGia() : 0);

        model.addAttribute("request", request);
        model.addAttribute("sanInfo", san);
        model.addAttribute("tongGio", tongGio);
        model.addAttribute("tongTien", tongTien);

        return "form_dat_san";
    }
//    @PostMapping("/create")
//    public String createPhieuDat(
//            @RequestParam String maSan,
//            @RequestParam String batDau,
//            @RequestParam String ketThuc,
//            Model model) {
//        try {
//            CreatePhieuDatRequest request = new CreatePhieuDatRequest();
//            request.setMaSan(maSan);
//            request.setBatDau(LocalDateTime.parse(batDau));
//            request.setKetThuc(LocalDateTime.parse(ketThuc));
//
//            // Xóa dòng này:
//            // PhieuDatSanEntity phieu = phieuDatSanService.createPhieuDat(request);
//
//            // Thay bằng:
//            String maPhieuDat = phieuDatSanService.createPhieuDat(request);
//
//            return "redirect:/invoice?maPhieuDat=" + maPhieuDat + "&maSan=" + maSan;
//        } catch (Exception e) {
//            return "redirect:/web/phieu-dat-san/create?maSan=" + maSan
//                    + "&batDau=" + batDau + "&ketThuc=" + ketThuc
//                    + "&error=" + e.getMessage();
//        }
//    }
@PostMapping("/create")
public String createPhieuDat(
        @RequestParam String maSan,
        @RequestParam String batDau,
        @RequestParam String ketThuc,
        HttpSession session, // Bổ sung tham số HttpSession ở đây
        Model model) {
    try {
        // 1. Lấy username từ phiên đăng nhập hiện tại
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/web/auth/login";
        }

        CreatePhieuDatRequest request = new CreatePhieuDatRequest();
        request.setMaSan(maSan);
        request.setBatDau(LocalDateTime.parse(batDau));
        request.setKetThuc(LocalDateTime.parse(ketThuc));

        // NẠP THÊM DÒNG NÀY: Để không bị lỗi trống maNguoiDung dưới DB
        request.setMaNguoiDung(username);

        String maPhieuDat = phieuDatSanService.createPhieuDat(request);

        // Kiểm tra nếu tạo thất bại (do trùng lịch hoặc lỗi DB)
        if (maPhieuDat == null) {
            return "redirect:/web/phieu-dat-san/create?maSan=" + maSan
                    + "&batDau=" + batDau + "&ketThuc=" + ketThuc
                    + "&error=Loi: Khung gio nay da co nguoi dat hoac trung lich!";
        }

        // Chuyển hướng sang trang hóa đơn theo đúng cấu trúc URL của bạn
        return "redirect:/get-hoa-don/" + maPhieuDat;

    } catch (Exception e) {
        return "redirect:/web/phieu-dat-san/create?maSan=" + maSan
                + "&batDau=" + batDau + "&ketThuc=" + ketThuc
                + "&error=" + e.getMessage();
    }
}
    // ==========================================
    // 4. HỦY / XÓA PHIẾU ĐẶT SÂN
    // ==========================================

    // Đổi @DeleteMapping thành @GetMapping để có thể gắn thẳng vào thẻ <a> trên giao diện
    @GetMapping("/delete-phieu-dat/{maPhieuDat}")
    public String deletePhieuDat(@PathVariable String maPhieuDat, Model model) {
        try {
            phieuDatSanService.deletePhieuDat(maPhieuDat);

            // Sau khi xóa xong, bạn có thể redirect về một trang thông báo chung
            return "redirect:/web/san/get-so-luong-san"; // Sửa lại URL redirect theo ý bạn
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Lỗi khi xóa phiếu đặt: " + e.getMessage());
            return "bao-loi";
        }
    }
}