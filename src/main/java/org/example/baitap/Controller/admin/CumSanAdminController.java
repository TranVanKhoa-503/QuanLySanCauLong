package org.example.baitap.Controller.admin;

import org.example.baitap.Entities.CumSanEntity;
import org.example.baitap.Entities.SanEntity;
import org.example.baitap.service.CumSanService;
import org.example.baitap.service.SanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/admin/courts")
public class CumSanAdminController {

    @Autowired
    private CumSanService cumSanService;

    @Autowired
    private SanService sanService;

    // ==========================================
    // TRANG 1: DANH SÁCH CỤM SÂN
    // ==========================================
    @GetMapping
    public String mainCourtsDashboard(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("username", "Admin_Demo");
        model.addAttribute("currentPage", "courts");

        // Lấy toàn bộ cụm sân ban đầu
        List<CumSanEntity> danhSachCum = cumSanService.getCumSan(100);

        // Nếu có từ khóa tìm kiếm, lọc thủ công bằng vòng lặp truyền thống
        if (keyword != null && !keyword.trim().isEmpty()) {
            List<CumSanEntity> ketQuaLoc = new java.util.ArrayList<>();
            String bieuThucLoc = keyword.toLowerCase().trim();

            for (int i = 0; i < danhSachCum.size(); i++) {
                CumSanEntity cum = danhSachCum.get(i);
                if (cum.getTenCumSan().toLowerCase().contains(bieuThucLoc) ||
                        cum.getDiaChi().toLowerCase().contains(bieuThucLoc) ||
                        cum.getMaCumSan().toLowerCase().contains(bieuThucLoc)) {
                    ketQuaLoc.add(cum);
                }
            }
            danhSachCum = ketQuaLoc;
            model.addAttribute("keyword", keyword); // Đổ ngược lại ô input để người dùng thấy cụm từ đang tìm
        }

        model.addAttribute("danhSachCumSan", danhSachCum);
        model.addAttribute("newCumSan", new CumSanEntity());

        return "admin/courts";
    }

    // ==========================================
    // TRANG 2: CHI TIẾT CỤM SÂN & CRUD SÂN CON
    // ==========================================
    @GetMapping("/detail/{maCumSan}")
    public String viewCourtDetail(@PathVariable String maCumSan, Model model) {
        model.addAttribute("username", "Admin_Demo");
        model.addAttribute("currentPage", "courts");

        // 1. Lấy thông tin cụm sân hiện tại (Giả định CumSanService có hàm getInfo hoặc findById)
        // Nếu không có findById, bạn có thể dùng vòng lặp tìm trong danh sách giống như SanService
        CumSanEntity cumSan = null;
        for (var c : cumSanService.getCumSan(100)) {
            if (c.getMaCumSan().equals(maCumSan)) {
                cumSan = c;
                break;
            }
        }
        model.addAttribute("cumSan", cumSan);

        // 2. Lấy danh sách sân con thuộc cụm này bằng hàm có sẵn của bạn
        List<SanEntity> danhSachSan = sanService.getAllSanTheoCum(maCumSan);
        model.addAttribute("danhSachSan", danhSachSan);

        // 3. Khởi tạo đối tượng trống bọc Form thêm sân con mới
        SanEntity newSan = new SanEntity();
        newSan.setMaCumSan(maCumSan); // Gán sẵn mã cụm cha vào đối tượng
        model.addAttribute("newSan", newSan);

        return "admin/court_detail"; // Trỏ vào file templates/admin/court_detail.html mới
    }

    // ==========================================
    // HÀNH ĐỘNG CRUD SÂN CON (CHUYỂN HƯỚNG QUAY LẠI TRANG DETAIL)
    // ==========================================
    @PostMapping("/san/add")
    public String adminAddSan(@ModelAttribute("newSan") SanEntity san) {
        if (san.getMaSan() == null || san.getMaSan().trim().isEmpty()) {
            san.setMaSan("SAN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        sanService.addNewSan(san);
        return "redirect:/admin/courts/detail/" + san.getMaCumSan(); // Thêm xong quay lại trang chi tiết
    }

    @PostMapping("/san/edit")
    public String adminEditSan(@ModelAttribute("san") SanEntity san) {
        sanService.editSan(san);
        return "redirect:/admin/courts/detail/" + san.getMaCumSan(); // Sửa xong quay lại trang chi tiết
    }

    @GetMapping("/san/delete/{maSan}/{maCumSan}")
    public String adminDeleteSan(@PathVariable String maSan, @PathVariable String maCumSan) {
        sanService.deleteSan(maSan);
        return "redirect:/admin/courts/detail/" + maCumSan; // Xóa xong quay lại trang chi tiết
    }

    // ==========================================
    // CÁC HÀM XỬ LÝ CỤM SÂN (GIỮ NGUYÊN)
    // ==========================================
    @PostMapping("/add")
    public String adminAddCumSan(@ModelAttribute("newCumSan") CumSanEntity cumSan) {
        // 1. Tự động phát sinh khóa chính ngẫu nhiên nếu để trống mã
        if (cumSan.getMaCumSan() == null || cumSan.getMaCumSan().trim().isEmpty()) {
            cumSan.setMaCumSan("CS-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }

        // ĐÃ SỬA: Ép chuỗi "ACTIVE" viết hoa để đồng bộ với cơ sở dữ liệu hiện tại
        cumSan.setTrangThai("ACTIVE");

        // Gán các giá trị mặc định an toàn đề phòng Form Front-end để trống
        if (cumSan.getMoTa() == null || cumSan.getMoTa().trim().isEmpty()) {
            cumSan.setMoTa("Cụm sân cầu lông tiêu chuẩn chất lượng cao");
        }
        if (cumSan.getsDT() == null || cumSan.getsDT().trim().isEmpty()) {
            cumSan.setsDT("0281111111");
        }
        if (cumSan.getGioMoCua() == null) {
            cumSan.setGioMoCua(java.time.LocalTime.parse("06:00:00"));
        }
        if (cumSan.getGioDongCua() == null) {
            cumSan.setGioDongCua(java.time.LocalTime.parse("22:00:00"));
        }

        cumSanService.createCumSan(cumSan);
        return "redirect:/admin/courts";
    }

    @PostMapping("/edit")
    public String adminEditCumSan(@ModelAttribute("cumSan") CumSanEntity cumSan) {
        cumSanService.editCumSan(cumSan);
        return "redirect:/admin/courts";
    }

    @GetMapping("/delete/{maCumSan}")
    public String adminDeleteCumSan(@PathVariable String maCumSan) {
        cumSanService.deleteCumSan(maCumSan);
        return "redirect:/admin/courts";
    }
}