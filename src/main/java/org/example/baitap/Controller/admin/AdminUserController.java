

package org.example.baitap.Controller.admin;

import org.example.baitap.Entities.UserEntity;
import org.example.baitap.Reponsitory.UserRepo;
import org.example.baitap.dto.UserStatsDTO;
import org.example.baitap.service.UserStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserRepo userRepo;

    // ===== LIST (trang duy nhất, chứa tất cả modal) =====
    @GetMapping
    public String listUsers(Model model,
                            @RequestParam(required = false) String search,
                            @RequestParam(required = false) String role) {
        Iterable<UserEntity> users;

        if (search != null && !search.isBlank()) {
            users = userRepo.findByUsernameContainingIgnoreCaseOrFullNameContainingIgnoreCase(search, search);
        } else if (role != null && !role.isBlank()) {
            users = userRepo.findByRole(role);
        } else {
            users = userRepo.findAll();
        }

        model.addAttribute("users", users);
        model.addAttribute("search", search);
        model.addAttribute("roleFilter", role);
        model.addAttribute("currentPage", "users");
        model.addAttribute("username", "Admin"); // TODO: thay bằng session
        model.addAttribute("totalUsers", userRepo.count());

        // ĐÃ SỬA: Trỏ chính xác vào thư mục "users" và file "user.html" theo cấu trúc của bạn
        return "users/user";
    }

    // ===== CREATE – SUBMIT =====
    @PostMapping("/create")
    public String createUser(@ModelAttribute UserEntity user,
                             RedirectAttributes ra) {
        if (userRepo.existsById(user.getUsername())) {
            ra.addFlashAttribute("errorMsg", "Username '" + user.getUsername() + "' đã tồn tại!");
            return "redirect:/admin/users";
        }
        userRepo.save(user);
        ra.addFlashAttribute("successMsg", "Tạo người dùng thành công!");
        return "redirect:/admin/users";
    }

    // ===== EDIT – SUBMIT =====
    @PostMapping("/{username}/edit")
    public String updateUser(@PathVariable String username,
                             @ModelAttribute UserEntity updatedUser,
                             RedirectAttributes ra) {
        Optional<UserEntity> existing = userRepo.findById(username);
        if (existing.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "Không tìm thấy người dùng!");
            return "redirect:/admin/users";
        }

        UserEntity user = existing.get();
        user.setFullName(updatedUser.getFullName());
        user.setEmail(updatedUser.getEmail());
        user.setPhoneNumber(updatedUser.getPhoneNumber());
        user.setRole(updatedUser.getRole());
        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
            user.setPassword(updatedUser.getPassword());
        }

        userRepo.save(user);
        ra.addFlashAttribute("successMsg", "Cập nhật thành công!");
        return "redirect:/admin/users";
    }

    // ===== DELETE =====
    @PostMapping("/{username}/delete")
    public String deleteUser(@PathVariable String username, RedirectAttributes ra) {
        if (!userRepo.existsById(username)) {
            ra.addFlashAttribute("errorMsg", "Không tìm thấy người dùng!");
            return "redirect:/admin/users";
        }
        userRepo.deleteById(username);
        ra.addFlashAttribute("successMsg", "Đã xóa người dùng @" + username);
        return "redirect:/admin/users";
    }
    // Thêm vào AdminUserController.java

    @Autowired
    private UserStatsService userStatsService;

    // ===== THỐNG KÊ USER =====
    // ===== THỐNG KÊ USER =====
// ===== THỐNG KÊ USER =====
    @GetMapping("/thong-ke-he-thong") // Đổi hẳn thành tên này để không bao giờ trùng
    public String userStats(Model model) {
        try {
            UserStatsDTO stats = userStatsService.getStats("Admin");
            model.addAttribute("stats", stats);
        } catch (Exception e) {
            model.addAttribute("errorMsg", "Có lỗi xảy ra khi tải thống kê!");
            return "redirect:/admin/users";
        }
        model.addAttribute("currentPage", "user_stats");
        model.addAttribute("username", "Admin");
        return "admin/thongke";
    }
//    @GetMapping("/thong-ke-he-thong")
//    @ResponseBody
//    public String userStats() {
//        return "OK";
//    }
}