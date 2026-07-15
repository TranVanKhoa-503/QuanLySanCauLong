package org.example.baitap.Controller.user;

import jakarta.servlet.http.HttpSession;
import org.example.baitap.service.PhieuDatSanService;
import org.example.baitap.service.SanService;
import org.example.baitap.service.CumSanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/web/lich-su-dat-san")
public class LichSuDatSanWebController {

    @Autowired
    private PhieuDatSanService phieuDatSanService;

    @Autowired
    private SanService sanService;

    @Autowired
    private CumSanService cumSanService;

    // ==========================================
    // 1. XEM DANH SÁCH LỊCH SỬ ĐẶT SÂN CỦA USER
    // GET /web/lich-su-dat-san
    // ==========================================
    @GetMapping
    public String xemLichSuDatSan(
            @RequestParam(value = "trangThai", required = false) String trangThai,
            HttpSession session,
            Model model
    ) {
        // Kiểm tra đăng nhập
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/web/auth/login";
        }

        // Lấy toàn bộ phiếu đặt sân theo user
        var danhSachPhieu = phieuDatSanService.getPhieuDatSanTheoUser(username);

        // Xây dựng danh sách đầy đủ thông tin để hiển thị
        List<Map<String, Object>> lichSuList = new ArrayList<>();

        if (danhSachPhieu != null) {
            for (var phieu : danhSachPhieu) {
                // Lọc theo trạng thái nếu có filter
                if (trangThai != null && !trangThai.trim().isEmpty()
                        && !trangThai.equals("TAT_CA")) {
                    if (!trangThai.equals(phieu.getTrangThai())) {
                        continue;
                    }
                }

                Map<String, Object> item = new HashMap<>();
                item.put("maPhieuDat", phieu.getMaPhieuDat());
                item.put("batDau", phieu.getBatDau());
                item.put("ketThuc", phieu.getKetThuc());
                item.put("tongTien", phieu.getTongTien());
                item.put("trangThai", phieu.getTrangThai());


                // Lấy thông tin sân
                var sanInfo = sanService.getSanInfo(phieu.getMaSan());
                item.put("maSan", phieu.getMaSan());
                item.put("tenSan", sanInfo != null ? sanInfo.getTenSan() : "---");

                // Lấy thông tin cụm sân
                if (sanInfo != null) {
                    var cumSanInfo = cumSanService.getCumSanInfo(sanInfo.getMaCumSan());
                    item.put("tenCumSan", cumSanInfo != null ? cumSanInfo.getTenCumSan() : "SmashZone");
                    item.put("diaChi", cumSanInfo != null ? cumSanInfo.getDiaChi() : "---");
                } else {
                    item.put("tenCumSan", "SmashZone");
                    item.put("diaChi", "---");
                }

                lichSuList.add(item);
            }
        }

        model.addAttribute("username", username);
        model.addAttribute("lichSuList", lichSuList);
        model.addAttribute("tongSoPhieu", lichSuList.size());
        model.addAttribute("trangThaiFilter", trangThai != null ? trangThai : "TAT_CA");

        return "lich-su-dat-san"; // templates/lich-su-dat-san.html
    }

    // ==========================================
    // 2. XEM CHI TIẾT MỘT PHIẾU ĐẶT SÂN
    // GET /web/lich-su-dat-san/chi-tiet/{maPhieuDat}
    // ==========================================
    @GetMapping("/chi-tiet/{maPhieuDat}")
    public String chiTietPhieuDat(
            @PathVariable String maPhieuDat,
            HttpSession session,
            Model model
    ) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/web/auth/login";
        }

        var phieu = phieuDatSanService.getPhieuDat(maPhieuDat);

        if (phieu == null) {
            model.addAttribute("errorMessage", "Không tìm thấy phiếu đặt sân!");
            return "bao-loi";
        }

        // Bổ sung thông tin sân và cụm sân vào model
        var sanInfo = sanService.getSanInfo(phieu.getMaSan());
        String tenSan = sanInfo != null ? sanInfo.getTenSan() : "---";
        String tenCumSan = "SmashZone";
        String diaChi = "---";

        if (sanInfo != null) {
            var cumSanInfo = cumSanService.getCumSanInfo(sanInfo.getMaCumSan());
            if (cumSanInfo != null) {
                tenCumSan = cumSanInfo.getTenCumSan();
                diaChi = cumSanInfo.getDiaChi();
            }
        }

        model.addAttribute("username", username);
        model.addAttribute("phieu", phieu);
        model.addAttribute("tenSan", tenSan);
        model.addAttribute("tenCumSan", tenCumSan);
        model.addAttribute("diaChi", diaChi);

        return "chi-tiet-phieu-dat"; // templates/chi-tiet-phieu-dat.html
    }

    // ==========================================
    // 3. HỦY PHIẾU ĐẶT SÂN
    // POST /web/lich-su-dat-san/huy/{maPhieuDat}
    // ==========================================
    @PostMapping("/huy/{maPhieuDat}")
    public String huyPhieuDat(
            @PathVariable String maPhieuDat,
            HttpSession session,
            Model model
    ) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/web/auth/login";
        }

        try {
            phieuDatSanService.deletePhieuDat(maPhieuDat);
            return "redirect:/web/lich-su-dat-san?success=huy-thanh-cong";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Hủy phiếu đặt sân thất bại: " + e.getMessage());
            return "bao-loi";
        }
    }
}