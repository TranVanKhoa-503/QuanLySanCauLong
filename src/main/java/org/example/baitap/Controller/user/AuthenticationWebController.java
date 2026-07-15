package org.example.baitap.Controller.user;

import jakarta.servlet.http.HttpSession;
import org.example.baitap.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/web/auth")
public class AuthenticationWebController {

    @Autowired
    private UserService userService;

    // ==========================================
    // 1. ĐĂNG NHẬP (LOGIN)
    // ==========================================

    // Hiển thị giao diện form Đăng nhập
    @GetMapping("/login")
    public String showLoginForm() {
        System.out.print("Hello11111111111111111111111111111111111111111 ");

        return "auth/login"; // Trỏ đến file templates/auth/login.html
    }

    // Xử lý dữ liệu khi người dùng nhấn nút Đăng nhập trên Web
    @PostMapping("/login")
    public String handleLogin(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            HttpSession session, // Dùng Session để lưu trạng thái đăng nhập trên Trình duyệt
            Model model
    ) {
        // Gọi lại đúng logic check login từ UserService của bạn
        if (userService.login(username, password)) {

            // Đăng nhập thành công -> Lưu username vào Session của Trình duyệt
            session.setAttribute("username", username);

            // Chuyển hướng thẳng về trang chủ sau khi đăng nhập thành công
            return "redirect:/web/home";
        }

        // Nếu thất bại, gửi thông báo lỗi và giữ người dùng ở lại trang Login để nhập lại
        model.addAttribute("errorMessage", "Tài khoản hoặc mật khẩu không chính xác!");
        model.addAttribute("oldUsername", username); // Giữ lại username họ đã gõ cho tiện
        return "auth/login";
    }

    // ==========================================
    // 2. ĐĂNG KÝ (REGISTER)
    // ==========================================

    // Hiển thị giao diện form Đăng ký
    @GetMapping("/register")
    public String showRegisterForm() {
        return "auth/register"; // Trỏ đến file templates/auth/register.html
    }

    // Xử lý dữ liệu khi người dùng nhấn nút Đăng ký trên Web
//    @PostMapping("/register")
//    public String handleRegister(
//            @RequestParam("userName") String username,
//            @RequestParam("password") String password,
//            @RequestParam("email") String email,
//            @RequestParam("fullName") String fullName,       // Bổ sung để hứng name="fullName"
//            @RequestParam("phoneNumber") String phoneNumber, // Bổ sung để hứng name="phoneNumber"
//            @RequestParam("role") String role,// Bạn có thể bổ sung thêm các trường tùy ý
//            Model model
//    ) {
//
//        // Đóng gói dữ liệu thành Map giống cấu trúc @RequestBody cũ của bạn để UserService xử lý
//        Map<String, String> newUserMap = new HashMap<>();
//        newUserMap.put("username", username);
//        newUserMap.put("password", password);
//        newUserMap.put("email", email);
//        newUserMap.put("fullName", fullName);
//        newUserMap.put("phoneNumber", phoneNumber);
//        newUserMap.put("role", role);
//        if (userService.register(newUserMap)) {
//            // Đăng ký thành công -> Chuyển hướng sang trang Đăng nhập kèm thông báo
//            return "redirect:/web/auth/login?success=true";
//        }
//
//        // Nếu trùng username hoặc lỗi, báo lỗi về giao diện
//        model.addAttribute("errorMessage", "Đăng ký thất bại! Tài khoản có thể đã tồn tại.");
//        model.addAttribute("oldUsername", username);
//        model.addAttribute("oldEmail", email);
//        return "auth/register";
//    }
    @PostMapping("/register")
    public String handleRegister(
            @RequestParam("userName") String username,
            @RequestParam("password") String password,
            @RequestParam("email") String email,
            @RequestParam("fullName") String fullName,
            @RequestParam("phoneNumber") String phoneNumber,
            @RequestParam("role") String role,
            Model model
    ) {

        // 1. Đóng gói dữ liệu để UserService xử lý
        Map<String, String> newUserMap = new HashMap<>();
        newUserMap.put("username", username);
        newUserMap.put("password", password);
        newUserMap.put("email", email);
        newUserMap.put("fullName", fullName);
        newUserMap.put("phoneNumber", phoneNumber);
        newUserMap.put("role", role);

        // 2. Kiểm tra logic đăng ký
        if (userService.register(newUserMap)) {
            // Đăng ký thành công -> Chuyển hướng sang trang Đăng nhập kèm thông báo thành công
            return "redirect:/web/auth/login?success=true";
        }

        // 3. Nếu THẤT BẠI (Trùng username/email hoặc lỗi hệ thống):

        // Đổi "errorMessage" thành "error" để khớp với th:if="${error}" trong HTML của bạn
        model.addAttribute("error", "Đăng ký thất bại! Tài khoản hoặc Email có thể đã tồn tại.");

        // Gom dữ liệu cũ vào một Map tên là "form" để khớp với các biến dạng ${form?.userName} trong HTML
        Map<String, String> oldForm = new HashMap<>();
        oldForm.put("userName", username);
        oldForm.put("fullName", fullName);
        oldForm.put("email", email);
        oldForm.put("phoneNumber", phoneNumber);

        model.addAttribute("form", oldForm);

        // Trả về lại trang đăng ký kèm thông tin lỗi và dữ liệu đã nhập
        return "auth/register";
    }
//    @PostMapping("/register")
//    public String handleRegister(
//            @RequestParam("userName") String username,       // Sửa thành "userName" cho khớp 100% với HTML
//            @RequestParam("password") String password,       // Khớp với name="password"
//            @RequestParam("email") String email,             // Khớp với name="email"
//            @RequestParam("fullName") String fullName,       // Bổ sung để hứng name="fullName"
//            @RequestParam("phoneNumber") String phoneNumber, // Bổ sung để hứng name="phoneNumber"
//            @RequestParam("role") String role,               // Bổ sung để hứng name="role"
//            Model model
//    ) {
//
//        // Đóng gói dữ liệu thành Map giống cấu trúc cũ của bạn để UserService xử lý
//        Map<String, String> newUserMap = new HashMap<>();
//        newUserMap.put("username", username); // Giữ nguyên key "username" viết thường nếu Service yêu cầu
//        newUserMap.put("password", password);
//        newUserMap.put("email", email);
//        newUserMap.put("fullName", fullName);
//        newUserMap.put("phoneNumber", phoneNumber);
//        newUserMap.put("role", role);
//
//        if (userService.register(newUserMap)) {
//            // Đăng ký thành công -> Chuyển hướng sang trang Đăng nhập kèm thông báo
//            return "redirect:/web/auth/login?success=true";
//        }
//
//        // Nếu trùng dữ liệu hoặc lỗi, báo lỗi về giao diện
//        // Sửa chữ "errorMessage" thành "error" cho khớp với thẻ th:if="${error}" trong HTML của bạn
//        model.addAttribute("error", "Đăng ký thất bại! Tài khoản hoặc email có thể đã tồn tại.");
//
//        // Đóng gói lại object 'form' để đổ ngược lại dữ liệu vào các ô input (th:value="${form?.userName}")
//        Map<String, String> oldForm = new HashMap<>();
//        oldForm.put("userName", username);
//        oldForm.put("fullName", fullName);
//        oldForm.put("email", email);
//        oldForm.put("phoneNumber", phoneNumber);
//        model.addAttribute("form", oldForm);
//
//        return "auth/register";
//    }

    // ==========================================
    // 3. ĐĂNG XUẤT (LOGOUT)
    // ==========================================
    @GetMapping("/logout")
    public String handleLogout(HttpSession session) {
        // Xóa sạch dữ liệu trong Session khi người dùng bấm Đăng xuất
        session.invalidate();
        return "redirect:/web/auth/login";
    }
}