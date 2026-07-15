package org.example.baitap.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Bật hệ thống môi giới tin nhắn nội bộ để truyền nhận tin
        config.enableSimpleBroker("/topic");
        // Tiền tố đường dẫn để client gửi tin nhắn lên server
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Điểm kết nối cổng Chat ngầm, cho phép toàn bộ dải mạng LAN truy cập (AllowedOrigins)
        registry.addEndpoint("/ws-smashzone").setAllowedOriginPatterns("*").withSockJS();
    }
}