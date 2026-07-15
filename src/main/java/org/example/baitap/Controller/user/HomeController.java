//package org.example.baitap.Controller.user;
//
//import org.example.baitap.service.CumSanService;
//import org.example.baitap.service.FavoriteService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import java.time.LocalDate;
//import java.time.format.DateTimeFormatter;
//
//@Controller
//@RequestMapping("/web/home")
//public class HomeController {
//
//    @Autowired
//    private CumSanService cumSanService;
//
//    @Autowired
//    private FavoriteService favoriteService;
//
//    @GetMapping
//    public String showHomeScreen(Model model) {
//        // Giả lập lấy username từ Session (hoặc Spring Security)
//        String username = "Hieu Leu";
//
//        // Tạo chuỗi ngày tháng giống getTodayLabel() trong Flutter
//        String dateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy"));
//
//        // Lấy danh sách sân và danh sách yêu thích
//        var danhSachCumSan = cumSanService.getCumSan(10);
//        var danhSachYeuThich = favoriteService.getUserFavorites(username);
//
//        // Đẩy dữ liệu sang Thymeleaf
//        model.addAttribute("userName", username);
//        model.addAttribute("dateLabel", dateLabel);
//        model.addAttribute("danhSachCumSan", danhSachCumSan);
//        model.addAttribute("hasFavorite", !danhSachYeuThich.isEmpty());
//        // model.addAttribute("filter", new FilterModel()); // Nếu có xử lý filter
//        System.out.println("Số lượng sân: " + danhSachCumSan.size());
//        return "homescreen";
//    }
//}

package org.example.baitap.Controller.user;

import jakarta.servlet.http.HttpSession;
import org.example.baitap.service.CumSanService;
import org.example.baitap.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;

@Controller
@RequestMapping("/web/home")
public class HomeController {

    @Autowired
    private CumSanService cumSanService;

    @Autowired
    private FavoriteService favoriteService;


@GetMapping
public String showHomeScreen(
        @RequestParam(value = "keyword", required = false) String keyword,
        HttpSession session,
        Model model
) {
    // 1. Kiểm tra phiên đăng nhập
    String username = (String) session.getAttribute("username");
    if (username == null) {
        return "redirect:/web/auth/login";
    }

    // 2. Format nhãn ngày tháng tiếng Việt
    String dateLabel = LocalDate.now().format(
            DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", new Locale("vi", "VN"))
    );

    // 3. Logic lọc danh sách sân dựa theo từ khóa tìm kiếm
    var danhSachCumSan = (keyword != null && !keyword.trim().isEmpty())
            ? cumSanService.searchCumSan(keyword.trim())
            : cumSanService.getCumSan(Integer.MAX_VALUE);

    var danhSachYeuThich = favoriteService.getUserFavorites(username);

    // ĐỔI TỪ HashSet<Long> SANG HashSet<String> cho khớp với maCumSan kiểu String
    var favSet = new HashSet<String>();
    for (var fav : danhSachYeuThich) {
        // Nếu thực thể Favorite lưu maCumSan dạng String, hãy mở dòng này ra:
        // favSet.add(fav.getMaCumSan());
    }

    // 4. Đẩy toàn bộ dữ liệu sang giao diện Thymeleaf
    model.addAttribute("username", username);
    model.addAttribute("dateLabel", dateLabel);
    model.addAttribute("courtList", danhSachCumSan);
    model.addAttribute("filteredCount", danhSachCumSan != null ? danhSachCumSan.size() : 0);
    model.addAttribute("keyword", keyword);

    // Các biến cấu trúc giao diện ổn định
    model.addAttribute("isLoading", false);
    model.addAttribute("favCount", danhSachYeuThich.size());
    model.addAttribute("favSet", favSet);

    // ĐỔI SANG Key kiểu String để tương thích 100% với Entity
    model.addAttribute("courtImages", new HashMap<String, String>());
    model.addAttribute("distanceMap", new HashMap<String, String>());

    // Nếu đang tìm kiếm, kích hoạt trạng thái Badge hiển thị thông tin tìm kiếm
    boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());
    model.addAttribute("filterActive", hasKeyword);
    model.addAttribute("filterLabel", "Kết quả tìm kiếm cho: '" + keyword + "'");

    return "homescreen";
}
}
