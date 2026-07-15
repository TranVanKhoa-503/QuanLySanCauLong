package org.example.baitap.Controller.admin; // Lưu ý: Tên package nên viết thường theo chuẩn Java

import org.example.baitap.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/web/user") // Đổi sang /web/... để phân biệt với API của Flutter
public class UserWebController {

    @Autowired
    private UserService userService;

    // 1. Lấy số lượng user
    @GetMapping("/get-so-luong-user")
    public String getSoLuongUser(Model model) {
        // Lấy dữ liệu từ service
        Object soLuong = userService.getSoLuongUser();

        // Đẩy dữ liệu sang Thymeleaf với tên biến là "soLuongUser"
        model.addAttribute("soLuongUser", soLuong);

        // Trả về file thong-ke-user.html trong thư mục templates
        return "thong-ke-user";
    }

    // 2. Xem thông tin chi tiết của 1 user
    @GetMapping("/get-user-info/{username}")
    public String getUserInfo(@PathVariable String username, Model model) {
        // Lấy thông tin user
        Object info = userService.userInfo(username);

        // Đẩy dữ liệu sang giao diện
        model.addAttribute("thongTinUser", info);

        // Trả về file chi-tiet-user.html
        return "chi-tiet-user";
    }

    // 3. Lấy danh sách tất cả user
    @GetMapping("/get-all-user")
    public String getAllUser(Model model) {
        // Lấy danh sách
        Object danhSach = userService.getAllUser();

        // Đẩy danh sách sang giao diện để dùng vòng lặp in ra bảng
        model.addAttribute("danhSachUser", danhSach);

        // Trả về file danh-sach-user.html
        return "danh-sach-user";
    }
}