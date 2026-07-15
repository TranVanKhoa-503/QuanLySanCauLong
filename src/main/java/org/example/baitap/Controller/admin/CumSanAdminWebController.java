package org.example.baitap.Controller.admin;

import org.example.baitap.Entities.CumSanEntity;
import org.example.baitap.dto.TopCumSanDTO;
import org.example.baitap.service.CumSanService;
import org.example.baitap.service.ThongKeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/web/admin/cumsan") // Thêm /web/ để phân biệt với API Flutter
public class CumSanAdminWebController {

    @Autowired
    private CumSanService cumSanService;

    @Autowired
    private ThongKeService thongKeService;

    // ==========================================
    // 1. NHÓM XEM DỮ LIỆU (READ)
    // ==========================================

    // Lấy danh sách cụm sân (với số lượng truyền vào)
    @GetMapping("/{amount}")
    public String getCumSan(@PathVariable int amount, Model model) {

        model.addAttribute("danhSachCumSan", cumSanService.getCumSan(amount));
        model.addAttribute("soLuongHienThi", amount);

        return "cumsan/danh-sach-cum-san"; // Trả về trang danh-sach-cum-san.html
    }

    // Xem chi tiết một cụm sân cụ thể
    @GetMapping("/cum-san-info/{maCumSan}")
    public String getCumSanInfo(@PathVariable String maCumSan, Model model) {

        model.addAttribute("cumSan", cumSanService.getCumSanInfo(maCumSan));

        return "chi-tiet-cum-san"; // Trả về trang chi-tiet-cum-san.html
    }

    // Xem thống kê Top 10 cụm sân đặt nhiều nhất
    @GetMapping("/top-10-cum-san")
    public String getTop10CumSan(Model model) {

        List<TopCumSanDTO> top10 = thongKeService.getTop10CumSanDatNhieuNhat();
        model.addAttribute("danhSachTop10", top10);

        return "thong-ke-top-cum-san"; // Trả về trang thong-ke-top-cum-san.html
    }

    // ==========================================
    // 2. NHÓM THÊM MỚI (CREATE)
    // ==========================================

    // Bước 1: Trả về giao diện Form trống
    @GetMapping("/create-cum-san")
    public String showCreateForm(Model model) {
        model.addAttribute("cumSan", new CumSanEntity());
        return "form-them-cum-san";
    }

    // Bước 2: Hứng dữ liệu từ Form và lưu vào DB
    @PostMapping("/create-cum-san")
    public String createCumSan(@ModelAttribute("cumSan") CumSanEntity cumsan, Model model) {
        try {
            cumSanService.createCumSan(cumsan);
            // Thêm thành công thì chuyển hướng về trang xem danh sách (ví dụ lấy 20 cụm)
            return "redirect:/web/admin/cumsan/20";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Lỗi khi tạo cụm sân: " + e.getMessage());
            return "form-them-cum-san";
        }
    }

    // ==========================================
    // 3. NHÓM CẬP NHẬT (UPDATE)
    // ==========================================

    // Bước 1: Trả về Form đã được điền sẵn dữ liệu cũ của cụm sân
    @GetMapping("/edit-cum-san/{maCumSan}")
    public String showEditForm(@PathVariable String maCumSan, Model model) {
        // Lấy thông tin cụm sân cũ lên để đưa vào Form
        model.addAttribute("cumSan", cumSanService.getCumSanInfo(maCumSan));
        return "form-sua-cum-san";
    }

    // Bước 2: Nhận dữ liệu sửa từ Form
    @PostMapping("/edit-cum-san")
    public String editCumSan(@ModelAttribute("cumSan") CumSanEntity cumSan, Model model) {
        try {
            cumSanService.editCumSan(cumSan);
            // Sửa xong thì điều hướng về trang chi tiết của cụm sân đó để xem thành quả
            return "redirect:/web/admin/cumsan/cum-san-info/" + cumSan.getMaCumSan();
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Lỗi khi cập nhật cụm sân: " + e.getMessage());
            return "form-sua-cum-san";
        }
    }

    // ==========================================
    // 4. NHÓM XÓA (DELETE)
    // ==========================================

    // Giữ nguyên GET thay vì DELETE để có thể bấm thẻ <a> xóa trực tiếp trên web
    @GetMapping("/delete-cum-san/{maCumSan}")
    public String deleteCumSan(@PathVariable String maCumSan, Model model) {

        var result = cumSanService.deleteCumSan(maCumSan);

        if (result) {
            // Xóa thành công thì đá về trang danh sách
            return "redirect:/web/admin/cumsan/20";
        }

        // Xóa thất bại (có thể do đang có sân con hoặc có phiếu đặt)
        model.addAttribute("errorMessage", "Không thể xóa cụm sân này! Vui lòng kiểm tra lại dữ liệu liên kết.");
        return "bao-loi";
    }
}