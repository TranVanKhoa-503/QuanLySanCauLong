package org.example.baitap.Controller.admin;

import org.example.baitap.service.HinhAnhSanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/web/anh-san") // Gom đường dẫn gốc về đây
public class HinhAnhSanWebController {

    @Autowired
    private HinhAnhSanService hinhAnhSanService;

    // ==========================================
    // 1. LẤY HÌNH ẢNH THEO TỪNG CỤM SÂN
    // ==========================================
    @GetMapping("/{maCumSan}")
    public String getHinhAnhSan(@PathVariable String maCumSan, Model model) {

        var result = hinhAnhSanService.getHinhAnh(maCumSan);

        // Đẩy danh sách hình ảnh của cụm sân này lên giao diện
        model.addAttribute("danhSachAnh", result);
        model.addAttribute("maCumSan", maCumSan); // Gửi kèm mã cụm để hiển thị tiêu đề

        return "danh-sach-anh-san"; // Trả về file danh-sach-anh-san.html
    }

    // ==========================================
    // 2. LẤY TẤT CẢ HÌNH ẢNH (Dạng Thư viện / Gallery)
    // ==========================================
    @GetMapping("/tat-ca") // Đổi tên đường dẫn một chút cho rõ nghĩa
    public String getAllHinhAnhSan(Model model) {

        var result = hinhAnhSanService.getAllAnhSan();

        // Đẩy toàn bộ danh sách hình ảnh lên giao diện
        model.addAttribute("danhSachAnh", result);

        return "thu-vien-anh-san"; // Trả về file thu-vien-anh-san.html
    }
}