package org.example.baitap.Controller.user;

import jakarta.servlet.http.HttpSession;
import org.example.baitap.Entities.FavoriteEntity;
import org.example.baitap.service.CumSanService;
import org.example.baitap.service.FavoriteService;
import org.example.baitap.service.SanService; // Hoặc CumSanService tùy dự án của bạn
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/web/yeu-thich")
public class FavoriteWebController {

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private SanService sanService; // Dùng để bổ sung chi tiết tên sân, địa chỉ, giá cả
    @Autowired
    private CumSanService cumSanService;
    // ==========================================
    // 1. XEM DANH SÁCH YÊU THÍCH (Khớp chuẩn Session)
    // ==========================================
    @GetMapping
    public String getUserFavorites(HttpSession session, Model model) {
        // Lấy username người dùng hiện tại từ Session để bảo mật
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/web/auth/login";
        }

        // Lấy danh sách thực thể yêu thích thô từ DB
        List<FavoriteEntity> rawFavs = favoriteService.getUserFavorites(username);

        // Tạo cấu trúc danh sách map tổng hợp để đẩy sang hiển thị đầy đủ thông tin Card
        List<Map<String, Object>> favList = new ArrayList<>();
        Map<String, String> courtImages = new HashMap<>();

        for (int i = 0; i < rawFavs.size(); i++) {
            FavoriteEntity fav = rawFavs.get(i);

            // Bước A: Lấy thông tin giá tiền từ bảng SanEntity thông qua maCumSan (hoặc maSan của bạn)
            var sanInfo = sanService.getSanInfo(fav.getMaCumSan());

            // Bước B: Lấy thông tin địa chỉ từ bảng cụm sân
            // Nếu trong sanInfo của bạn có chứa mã cụm sân (ví dụ: sanInfo.getMaCumSan()), hãy truyền biến đó vào.
            // Ở đây ta dùng tạm fav.getMaCumSan() theo cấu trúc cũ của bạn:
            var cumSanInfo = cumSanService.getCumSanInfo(fav.getMaCumSan());

            Map<String, Object> courtMap = new HashMap<>();
            courtMap.put("maCumSan", fav.getMaCumSan());

            // Lấy tên cụm sân: Ưu tiên lấy từ bảng cụm sân, nếu null thì lấy tên từ bảng sân
            if (cumSanInfo != null) {
                courtMap.put("tenCumSan", cumSanInfo.getTenCumSan());
                courtMap.put("diaChi", cumSanInfo.getDiaChi()); // ĐÃ KHỚP: Lấy địa chỉ chuẩn từ Cụm sân
            } else {
                courtMap.put("tenCumSan", sanInfo != null ? sanInfo.getTenSan() : "Cụm Sân SmashZone");
                courtMap.put("diaChi", "Hệ thống sân cầu lông SmashZone"); // Phương án dự phòng nếu cụm sân bị null
            }

            courtMap.put("moTa", "Sân thảm chất lượng cao, hệ thống chiếu sáng đạt chuẩn thi đấu quốc tế.");
            courtMap.put("gioMoCua", "06:00:00");
            courtMap.put("gioDongCua", "22:00:00");

            // ĐÃ KHỚP: Lấy giá tiền chuẩn từ SanEntity theo đúng cấu trúc của bạn
            double giaTheoGio = 60000.0;

// Kiểm tra đối tượng sanInfo có tồn tại không bằng cấu trúc cơ bản
            if (sanInfo != null) {
                giaTheoGio = sanInfo.getGia(); // Lấy trực tiếp giá double mà không cần so sánh != null
            }

// Đổ giá trị an toàn vào Map
            courtMap.put("giaTheoGio", giaTheoGio);

            favList.add(courtMap);
            courtImages.put(fav.getMaCumSan(), "/images/court-default.jpg");
        }
        model.addAttribute("favList", favList); // Khớp chuẩn biến ${favList} ngoài HTML
        model.addAttribute("courtImages", courtImages);
        model.addAttribute("username", username);

        return "danh-sach-yeu-thich"; // Tìm file templates/danh-sach-yeu-thich.html
    }
}