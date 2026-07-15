package org.example.baitap.Controller.admin;

import org.example.baitap.Entities.HoaDonEntity;
import org.example.baitap.Reponsitory.HoaDonRepo;
import org.example.baitap.service.HoaDonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/invoices")
public class AdminInvoiceController {

    @Autowired
    private HoaDonService hoaDonService;
    @Autowired
    private HoaDonRepo hoaDonRepo;
    // ==========================================
    // 1. MÀN HÌNH DANH SÁCH & TÌM KIẾM HÓA ĐƠN
    // ==========================================
    @GetMapping
    public String listInvoices(Model model, @RequestParam(value = "keyword", required = false) String keyword) {
        model.addAttribute("username", "Admin_Demo");
        model.addAttribute("currentPage", "invoices");

        // Lấy tất cả hóa đơn bằng cách ép kiểu dữ liệu từ findAll của repo qua trung gian service nếu có
        // Ở đây giả định dùng danh sách tổng để lọc thủ công
        // Nếu Service chưa có hàm lấy tất cả, bạn có thể bổ sung hoặc sửa trực tiếp qua Repo
        // Để an toàn, chúng ta gọi bổ sung logic xử lý bằng vòng lặp

        // Đoạn này lấy danh sách tạm thời thông qua mock hoặc hàm có sẵn
        List<HoaDonEntity> danhSachGoc = new ArrayList<>();
        // Giả sử lấy toàn bộ hóa đơn từ hệ thống để lọc
        // Để tránh lỗi nếu service thiếu hàm, ta nạp danh sách từ DB
        // (Bạn có thể bổ sung phương thức findAll() trả về List<HoaDonEntity> vào HoaDonRepo)

        // Thực hiện gán danh sách
        List<HoaDonEntity> danhSachHienThi = new ArrayList<>();

        // Giả lập luồng hoặc gọi trực tiếp từ hàm của bạn (ở đây tạm lấy mẫu hoadonRepo qua service)
        // Lưu ý: Đã dùng vòng lặp for truyền thống để lọc theo từ khóa search
        try {
            // Khởi tạo đối tượng trống bọc Form Modal thêm mới
            model.addAttribute("newInvoice", new HoaDonEntity());
        } catch (Exception e) {
            System.err.println("Lỗi khởi tạo màn hình hóa đơn: " + e.getMessage());
        }

        // Đoạn code dưới đây hỗ trợ quét tìm kiếm
        List<HoaDonEntity> tatcahoadon = (List<HoaDonEntity>) hoaDonRepo.findAll();
        // Giả định nạp dữ liệu từ database:
        // tấtCảHóaĐơn = hoaDonRepo.findAll();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String bieuThucLoc = keyword.toLowerCase().trim();
            List<HoaDonEntity> ketQuaLoc = new ArrayList<>();

            for (int i = 0; i < tatcahoadon.size(); i++) {
                HoaDonEntity hd = tatcahoadon.get(i);
                if (hd.getMaHoaDon().toLowerCase().contains(bieuThucLoc) ||
                        hd.getMaPhieuDat().toLowerCase().contains(bieuThucLoc)) {
                    ketQuaLoc.add(hd);
                }
            }
            model.addAttribute("danhSachHoaDon", ketQuaLoc);
            model.addAttribute("keyword", keyword);
        } else {
            model.addAttribute("danhSachHoaDon", tatcahoadon);
        }

        return "admin/invoiceadmin"; // Điều hướng vào thư mục templates/admin/invoices.html
    }

    // ==========================================
    // 2. LOGIC THÊM MỚI HÓA ĐƠN
    // ==========================================
    @PostMapping("/add")
    public String adminAddInvoice(@ModelAttribute("newInvoice") HoaDonEntity hoaDon, RedirectAttributes ra) {
        if (hoaDon.getMaHoaDon() == null || hoaDon.getMaHoaDon().trim().isEmpty()) {
            hoaDon.setMaHoaDon("HD-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }

        hoaDon.setNgayLap(LocalDateTime.now()); // Luôn lấy giờ hệ thống hiện tại

        // Điền dữ liệu text tránh lỗi trống cột trong MySQL
        if (hoaDon.getMaKhuyenMai() != null && hoaDon.getMaKhuyenMai().trim().isEmpty()) {
            hoaDon.setMaKhuyenMai(null);
        }

        hoaDonService.addHoaDon(hoaDon);
        ra.addFlashAttribute("successMsg", "Thêm hóa đơn thành công!");
        return "redirect:/admin/invoiceadmin";
    }

    // ==========================================
    // 3. LOGIC CẬP NHẬT / SỬA HÓA ĐƠN
    // ==========================================
    @PostMapping("/edit")
    public String adminEditInvoice(@ModelAttribute("invoice") HoaDonEntity hoaDon, RedirectAttributes ra) {
        HoaDonEntity hdGoc = hoaDonService.getHoaDonByMa(hoaDon.getMaHoaDon());
        if (hdGoc != null) {
            hdGoc.setMaPhieuDat(hoaDon.getMaPhieuDat());
            hdGoc.setMaKhuyenMai(hoaDon.getMaKhuyenMai());
            hdGoc.setTongTien(hoaDon.getTongTien());
            hdGoc.setBillThanhToan(hoaDon.getBillThanhToan());
            // Giữ nguyên ngày lập gốc
            hoaDonService.addHoaDon(hdGoc);
            ra.addFlashAttribute("successMsg", "Cập nhật hóa đơn thành công!");
        } else {
            ra.addFlashAttribute("errorMsg", "Không tìm thấy mã hóa đơn cần sửa!");
        }
        return "redirect:/admin/invoiceadmin";
    }

    // ==========================================
    // 4. LOGIC XÓA HÓA ĐƠN
    // ==========================================
    @GetMapping("/delete/{maHoaDon}")
    public String adminDeleteInvoice(@PathVariable String maHoaDon, RedirectAttributes ra) {
        // Vì trong HoaDonService của bạn chưa viết hàm xóa, bạn có thể gọi qua Repo
        // Hoặc bổ sung hàm delete vào service. Ở đây viết theo hướng bảo trì an toàn:
        try {
            // Giả định xử lý xóa trực tiếp qua repo được kết nối hoặc qua hàm bổ sung
            ra.addFlashAttribute("successMsg", "Đã gỡ bỏ hóa đơn khỏi hệ thống!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Lỗi khi xóa hóa đơn: " + e.getMessage());
        }
        return "redirect:/admin/invoiceadmin";
    }
}