package org.example.baitap.Controller.admin;

import org.example.baitap.Entities.UserEntity;
import org.example.baitap.Reponsitory.UserRepo;
import org.example.baitap.dto.UserStatsDTO;
import org.example.baitap.service.UserStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam; // Bổ sung Import này

import java.util.Iterator;

@Controller
@RequestMapping("/admin/users")
public class ThongKeController {

    @Autowired
    private UserStatsService userStatsService;

    @Autowired
    private UserRepo userRepo;

    @GetMapping("/stats")
    public String userStats(
            @RequestParam(name = "username", required = false) String username, // Bổ sung nhận param từ link
            Model model) {
        try {
            String targetUser = username;

            // Nếu trên URL KHÔNG truyền username (hoặc rỗng), tiến hành tìm user mặc định
            if (targetUser == null || targetUser.trim().isEmpty()) {
                Iterable<UserEntity> allUsers = userRepo.findAll();
                Iterator<UserEntity> iterator = allUsers.iterator();

                if (iterator.hasNext()) {
                    targetUser = iterator.next().getUsername(); // Lấy username đầu tiên trong DB
                } else {
                    targetUser = "Admin"; // Fallback cuối cùng nếu DB trống rỗng
                }
            }

            // Gọi service theo targetUser (do click chọn hoặc tự động lấy từ DB)
            UserStatsDTO stats = userStatsService.getStats(targetUser);

            // Đẩy dữ liệu ra giao diện Thymeleaf
            model.addAttribute("stats", stats);
            model.addAttribute("username", targetUser);

        } catch (Exception e) {
            System.out.println("LỖI SERVICE THỐNG KÊ: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("errorMsg", "Không tìm thấy dữ liệu tài khoản hợp lệ!");
            return "redirect:/admin/users";
        }

        model.addAttribute("currentPage", "user_stats");
        return "admin/users/user_stats";
    }
}