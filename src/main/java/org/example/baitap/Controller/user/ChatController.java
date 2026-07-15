package org.example.baitap.Controller.user;

import org.example.baitap.dto.ChatMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ChatController {

    // Đường dẫn hiển thị trang giao diện phòng chat
    @GetMapping("/chat")
    public String getChatPage(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            username = "GUEST-" + System.currentTimeMillis() % 1000;
        }
        model.addAttribute("username", username);
        return "chat"; // Sẽ tìm file templates/chat.html
    }

    // Khi Client gửi tin tới '/app/chat.sendMessage', hàm này sẽ tiếp nhận
    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public") // Phát tán tin nhắn tới toàn bộ thiết bị đang lắng nghe kênh này
    public ChatMessage sendMessage(ChatMessage chatMessage) {
        return chatMessage;
    }
}