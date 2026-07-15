package org.example.baitap.Controller.admin;

import org.example.baitap.Entities.SanEntity;
import org.example.baitap.service.SanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/web/san") // Đổi sang /web/san
public class SanWebController {

    @Autowired
    private SanService sanService;

    // ==========================================
    // 1. NHÓM CHỨC NĂNG HIỂN THỊ DỮ LIỆU (READ)
    // ==========================================

    @GetMapping("/get-san/{maCumSan}")
    public String getSanTheoCum(@PathVariable String maCumSan, Model model) {
        model.addAttribute("danhSachSan", sanService.getSanTheoCum(maCumSan));
        return "danh-sach-san"; // Trả về file danh-sach-san.html
    }

    @GetMapping("/get-so-luong-san")
    public String getSoLuongSan(Model model) {
        model.addAttribute("soLuongSan", sanService.getSoLuongSan());
        return "thong-ke-san"; // Trả về file thong-ke-san.html
    }

    @GetMapping("/san-info/{maSan}")
    public String getSanInfo(@PathVariable String maSan, Model model) {
        model.addAttribute("san", sanService.getSanInfo(maSan));
        return "booking_schedule"; // Trả về file chi-tiet-san.html
    }

    @GetMapping("/get-all-san/{maCumSan}")
    public String getAllSanTheoCumSan(@PathVariable String maCumSan, Model model) {
        model.addAttribute("danhSachSan", sanService.getAllSanTheoCum(maCumSan));
        return "danh-sach-san";
    }

    // ==========================================
    // 2. NHÓM CHỨC NĂNG THÊM MỚI (CREATE)
    // ==========================================

    // Bước 2.1: Cần 1 hàm GET để hiển thị cái Form HTML trống ra cho người dùng nhập
    @GetMapping("/add-san")
    public String showAddSanForm(Model model) {
        model.addAttribute("newSan", new SanEntity()); // Đẩy 1 object rỗng xuống form
        return "form-them-san"; // Trả về giao diện form
    }

    // Bước 2.2: Hàm POST hứng dữ liệu khi bấm nút Submit form
    @PostMapping("/add-san")
    public String addNewSan(@ModelAttribute("newSan") SanEntity newSan, Model model) {
        var result = sanService.addNewSan(newSan);

        if (result) {
            // Nếu thành công, điều hướng (redirect) về lại trang danh sách sân
            return "redirect:/web/san/get-all-san/CUM_DEFAULT"; // Thay CUM_DEFAULT bằng logic của bạn
        }

        // Nếu thất bại, giữ người dùng ở lại form và báo lỗi
        model.addAttribute("errorMessage", "Thêm sân thất bại!");
        return "form-them-san";
    }

    // ==========================================
    // 3. NHÓM CHỨC NĂNG CẬP NHẬT (UPDATE)
    // ==========================================

    // Hiển thị form kèm dữ liệu cũ của sân cần sửa
    @GetMapping("/edit-san/{maSan}")
    public String showEditSanForm(@PathVariable String maSan, Model model) {
        SanEntity sanCu = (SanEntity) sanService.getSanInfo(maSan);
        model.addAttribute("san", sanCu);
        return "form-sua-san";
    }

    // Lưu ý: Form HTML chỉ hỗ trợ GET và POST, nên đổi @PutMapping thành @PostMapping
    @PostMapping("/edit-san")
    public String editSan(@ModelAttribute("san") SanEntity san, Model model) {
        var result = sanService.editSan(san);

        if (result) {
            return "redirect:/web/san/san-info/" + san.getMaSan(); // Trở về trang chi tiết sân đó
        }

        model.addAttribute("errorMessage", "Cập nhật sân thất bại!");
        return "form-sua-san";
    }

    // ==========================================
    // 4. NHÓM CHỨC NĂNG XÓA (DELETE)
    // ==========================================

    // Đổi @DeleteMapping sang @GetMapping hoặc @PostMapping để gọi dễ dàng từ nút bấm hoặc thẻ <a> trong Thymeleaf
    @GetMapping("/delete-san/{maSan}")
    public String deleteSan(@PathVariable String maSan, Model model) {
        var result = sanService.deleteSan(maSan);

        if (result) {
            // Xóa thành công thì đá về trang danh sách
            return "redirect:/web/san/get-so-luong-san";
        }

        // Nếu xóa lỗi (ví dụ: sân đang có người đặt) thì báo lỗi
        model.addAttribute("errorMessage", "Không thể xóa sân này!");
        return "bao-loi"; // Tạo 1 file HTML hiển thị lỗi chung
    }
}