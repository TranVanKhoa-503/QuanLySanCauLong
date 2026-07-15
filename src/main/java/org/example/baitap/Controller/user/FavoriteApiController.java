package org.example.baitap.Controller.user;

import jakarta.servlet.http.HttpSession;
import org.example.baitap.Entities.FavoriteEntity;
import org.example.baitap.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteApiController {

    @Autowired
    private FavoriteService favoriteService;

    // Chỉ giữ lại MỘT hàm duy nhất, tối ưu logic check session sạch sẽ
    @PostMapping("/toggle")
    public ResponseEntity<?> toggleFavorite(@RequestParam("maCumSan") String maCumSan, HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        // 1. Kiểm tra trạng thái session đăng nhập của người dùng
        String username = (String) session.getAttribute("username");
        if (username == null) {
            response.put("success", false);
            response.put("message", "Vui lòng đăng nhập trước!");
            return ResponseEntity.status(401).body(response);
        }

        // 2. Sử dụng vòng lặp cơ bản để tìm kiếm bản ghi yêu thích hiện tại
        var userFavs = favoriteService.getUserFavorites(username);
        FavoriteEntity existingFav = null;

        for (int i = 0; i < userFavs.size(); i++) {
            if (userFavs.get(i).getMaCumSan().equals(maCumSan)) {
                existingFav = userFavs.get(i);
                break; // Tìm thấy rồi thì ngắt vòng lặp ngay để tối ưu hiệu năng
            }
        }

        // 3. Xử lý nghiệp vụ Thêm hoặc Xóa khỏi cơ sở dữ liệu
        if (existingFav != null) {
            // Đã thích từ trước -> Tiến hành hủy bỏ trạng thái yêu thích
            favoriteService.deleteFavFromUser(existingFav.getMaFav());
            response.put("isFav", false); // Tín hiệu để Front-end tắt màu đỏ
        } else {
            // Chưa từng thích -> Tiến hành khởi tạo bản ghi mới
            FavoriteEntity newFav = new FavoriteEntity();
            newFav.setMaFav("FAV_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            newFav.setMaNguoiDung(username);
            newFav.setMaCumSan(maCumSan);

            favoriteService.addFavForUser(newFav);
            response.put("isFav", true); // Tín hiệu để Front-end bật màu đỏ
        }

        response.put("success", true);
        return ResponseEntity.ok(response);
    }
}