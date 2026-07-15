package org.example.baitap.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Xử lý upload ảnh bill thanh toán.
 *
 * Mặc định lưu vào thư mục local: uploads/bills/
 * Có thể đổi sang Supabase Storage bằng cách override uploadBill().
 *
 * Cấu hình trong application.properties:
 *   app.upload.dir=uploads/bills
 *   app.base-url=http://localhost:8080
 */
@Service
public class FileUploadService {

    // Thư mục lưu file (relative to working directory)
    @Value("${app.upload.dir:uploads/bills}")
    private String uploadDir;

    // Base URL để tạo public URL trả về frontend
    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    /**
     * Upload file ảnh bill, trả về URL public có thể truy cập.
     * Tên file được sinh ngẫu nhiên để tránh trùng.
     */
    public String uploadBill(MultipartFile file) throws IOException {

        // Tạo thư mục nếu chưa có
        Path dirPath = Paths.get(uploadDir);
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        // Sinh tên file mới: UUID + extension gốc
        String originalName = file.getOriginalFilename();
        String ext = (originalName != null && originalName.contains("."))
                ? originalName.substring(originalName.lastIndexOf("."))
                : ".jpg";
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;

        // Lưu file
        Path targetPath = dirPath.resolve(fileName);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        // Trả về URL: http://localhost:8080/uploads/bills/xxx.jpg
        return baseUrl + "/" + uploadDir + "/" + fileName;
    }

    // ─── Optional: Supabase Storage ─────────────────────────────────────────
    // Nếu muốn dùng Supabase thay vì lưu local, thêm dependency:
    //   implementation 'io.github.jan-tennert.supabase:storage-kt:...'
    // rồi override method này.
    //
    // public String uploadBillToSupabase(MultipartFile file) throws Exception {
    //     // ... Supabase upload logic
    // }
}
