package org.example.baitap.Controller.admin;

import org.example.baitap.Entities.PhieuDatSanEntity;
import org.example.baitap.Entities.HoaDonEntity;
import org.example.baitap.Reponsitory.HoaDonRepo;
import org.example.baitap.Reponsitory.PhieuDatSanRepo;
import org.example.baitap.service.PhieuDatSanService;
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
@RequestMapping("/admin/bookings")
public class AdminBookingController {

    @Autowired
    private PhieuDatSanService phieuDatSanService;

    @Autowired
    private PhieuDatSanRepo phieuDatSanRepo;

    @Autowired
    private HoaDonService hoaDonService;
    @Autowired
    private HoaDonRepo hoaDonRepo;
    // ==========================================
    // 1. MÀN HÌNH DANH SÁCH & TÌM KIẾM TRUYỀN THỐNG
    // ==========================================
    @GetMapping
    public String listBookings(Model model, @RequestParam(value = "keyword", required = false) String keyword) {
        model.addAttribute("username", "Admin_Demo");
        model.addAttribute("currentPage", "bookings");

        // Đọc toàn bộ danh sách phiếu từ MySQL qua Repo gộp
        List<PhieuDatSanEntity> danhSachGoc = (List<PhieuDatSanEntity>) phieuDatSanRepo.findAll();
        List<PhieuDatSanEntity> danhSachHienThi = new ArrayList<>();

        // Sử dụng vòng lặp for cơ bản để lọc tìm kiếm theo mong muốn của bạn
        if (keyword != null && !keyword.trim().isEmpty()) {
            String bieuThucLoc = keyword.toLowerCase().trim();
            for (int i = 0; i < danhSachGoc.size(); i++) {
                PhieuDatSanEntity phieu = danhSachGoc.get(i);
                if (phieu.getMaPhieuDat().toLowerCase().contains(bieuThucLoc) ||
                        phieu.getMaNguoiDung().toLowerCase().contains(bieuThucLoc) ||
                        phieu.getMaSan().toLowerCase().contains(bieuThucLoc)) {
                    danhSachHienThi.add(phieu);
                }
            }
            model.addAttribute("keyword", keyword);
        } else {
            danhSachHienThi = danhSachGoc;
        }

        model.addAttribute("danhSachPhieuDat", danhSachHienThi);
        return "admin/bookings";
    }

    // ==========================================
    // 2. CẬP NHẬT TRẠNG THÁI PHIẾU (DUYỆT SÂN)
    // ==========================================
    @PostMapping("/update-status")
    public String updateStatus(@RequestParam("maPhieuDat") String maPhieuDat,
                               @RequestParam("trangThai") String trangThai,
                               RedirectAttributes ra) {
        PhieuDatSanEntity phieu = phieuDatSanService.getPhieuDat(maPhieuDat);
        if (phieu != null) {
            phieu.setTrangThai(trangThai);
            phieuDatSanRepo.save(phieu);
            ra.addFlashAttribute("successMsg", "Cập nhật trạng thái phiếu thành công!");
        } else {
            ra.addFlashAttribute("errorMsg", "Không tìm thấy mã phiếu tương ứng!");
        }
        return "redirect:/admin/bookings";
    }

    // ==========================================
    // 3. XÓA PHIẾU ĐẶT SÂN
    // ==========================================
    @GetMapping("/delete/{maPhieuDat}")
    public String deleteBooking(@PathVariable String maPhieuDat, RedirectAttributes ra) {
        boolean check = phieuDatSanService.deletePhieuDat(maPhieuDat);
        if (check) {
            ra.addFlashAttribute("successMsg", "Đã gỡ bỏ phiếu đặt sân thành công!");
        } else {
            ra.addFlashAttribute("errorMsg", "Không tìm thấy phiếu đặt sân cần xóa.");
        }
        return "redirect:/admin/bookings";
    }

    // ==========================================
    // 4. API TRẢ VỀ JSON HÓA ĐƠN LIÊN KẾT (DÙNG AJAX)
    // ==========================================
    @GetMapping("/invoice-details/{maPhieuDat}")
    @ResponseBody
    public HoaDonEntity getInvoiceDetails(@PathVariable String maPhieuDat) {
        if (maPhieuDat == null || maPhieuDat.trim().isEmpty()) {
            return null;
        }

        String maTimKiem = maPhieuDat.trim().toLowerCase();

        // ĐÃ SỬA: Gọi trực tiếp qua repo được tiêm ở đầu class thay vì gọi bắc cầu qua service
        List<HoaDonEntity> danhSachHoaDonTong = (List<HoaDonEntity>) hoaDonRepo.findAll();

        if (danhSachHoaDonTong == null) {
            return null;
        }

        // Sử dụng vòng lặp truyền thống để đối chiếu
        for (int i = 0; i < danhSachHoaDonTong.size(); i++) {
            HoaDonEntity hoaDon = danhSachHoaDonTong.get(i);

            if (hoaDon.getMaPhieuDat() != null) {
                String maPhieuTrongDB = hoaDon.getMaPhieuDat().trim().toLowerCase();
                if (maPhieuTrongDB.equals(maTimKiem)) {
                    return hoaDon;
                }
            }
        }

        return null;
    }
}