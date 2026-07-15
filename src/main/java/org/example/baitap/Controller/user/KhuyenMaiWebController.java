package org.example.baitap.Controller.user;

import org.example.baitap.dto.request.NhanKhuyenMaiRequest;
import org.example.baitap.service.KhuyenMaiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/web/khuyen-mai") // Thêm /web/ để phân biệt
public class KhuyenMaiWebController {

    @Autowired
    private KhuyenMaiService khuyenMaiService;

    // ==========================================
    // 1. XEM VÍ KHUYẾN MÃI (Mã đã lưu)
    // ==========================================
    @GetMapping("/get-khuyen-mai/{username}")
    public String getKhuyenMaiTheoUser(@PathVariable String username, Model model) {

        // Đẩy danh sách khuyến mãi của user này lên giao diện
        model.addAttribute("danhSachKhuyenMai", khuyenMaiService.getKhuyenMaiCuaUser(username));
        model.addAttribute("username", username);

        return "vi-khuyen-mai"; // Trả về trang vi-khuyen-mai.html
    }

    // ==========================================
    // 2. TÌM KIẾM MÃ CHƯA CÓ (Săn Voucher)
    // ==========================================
    @GetMapping("/chua-co/{username}")
    public String getKhuyenMaiChuaCo(@PathVariable String username, Model model) {

        // Đẩy danh sách mã có thể nhận lên giao diện
        model.addAttribute("danhSachChuaCo", khuyenMaiService.getKhuyenMaiChuaCo(username));
        model.addAttribute("username", username);

        // Tạo 1 object rỗng để hứng dữ liệu khi khách hàng bấm nút "Nhận mã"
        model.addAttribute("nhanRequest", new NhanKhuyenMaiRequest());

        return "san-khuyen-mai"; // Trả về trang san-khuyen-mai.html
    }

    // ==========================================
    // 3. XỬ LÝ NHẬN KHUYẾN MÃI
    // ==========================================
    // Đổi @RequestBody thành @ModelAttribute để đọc dữ liệu từ Form HTML
    @PostMapping("/nhan")
    public String nhanKhuyenMai(@ModelAttribute("nhanRequest") NhanKhuyenMaiRequest request, Model model) {
        try {
            // Gọi Service xử lý logic cộng mã vào ví
            khuyenMaiService.nhanKhuyenMai(
                    request.getUsername(),
                    request.getMaKhuyenMai()
            );

            // Nếu nhận thành công, tự động chuyển hướng về trang Ví Khuyến Mãi của họ
            return "redirect:/web/khuyen-mai/get-khuyen-mai/" + request.getUsername();

        } catch (Exception e) {
            // Nếu lỗi (ví dụ: voucher hết lượt, đã hết hạn), hiển thị thông báo lỗi
            model.addAttribute("errorMessage", "Nhận khuyến mãi thất bại: " + e.getMessage());
            return "bao-loi";
        }
    }
}