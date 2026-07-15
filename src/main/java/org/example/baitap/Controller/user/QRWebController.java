package org.example.baitap.Controller.user;

import org.example.baitap.Reponsitory.QRRepo;
import org.example.baitap.dto.request.QRResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/web/qr") // Phân biệt với API cũ
public class QRWebController {

    @Autowired
    private QRRepo qrRepo;

    @GetMapping("/getQR/{receiver}")
    public String getQRCode(@PathVariable String receiver, Model model) {

        var qrOptional = qrRepo.findById(receiver);

        // Xử lý trường hợp không tìm thấy QR
        if (qrOptional.isEmpty()) {
            model.addAttribute("errorMessage", "Không tìm thấy mã QR của tài khoản: " + receiver);
            return "bao-loi"; // Trả về trang báo lỗi chung
        }

        var qr = qrOptional.get();

        // Đóng gói dữ liệu giống y như cũ
        QRResponse response = new QRResponse(
                qr.getReceiver(),
                qr.getQRcode()
        );

        // Đẩy dữ liệu sang cho file HTML
        model.addAttribute("qrData", response);

        return "hien-thi-qr"; // Trả về file hien-thi-qr.html
    }
}