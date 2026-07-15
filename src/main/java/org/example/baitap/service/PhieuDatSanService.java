package org.example.baitap.service;

import org.example.baitap.Entities.PhieuDatSanEntity;
import org.example.baitap.Reponsitory.PhieuDatSanRepo;
import org.example.baitap.Reponsitory.SanRepo;
import org.example.baitap.dto.CreatePhieuDatRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PhieuDatSanService {

    @Autowired
    private PhieuDatSanRepo phieuDatSanRepo;
    @Autowired
    private SanRepo sanRepo;
    // ─── Thêm method này vào service hiện có của bạn ────────────────────────

    /**
     * Tạo phiếu đặt sân mới từ request của BookingWebController.
     * Trả về maPhieuDat nếu thành công, null nếu thất bại.
     *
     * Được gọi từ: BookingWebController.confirmBooking()
     */
    @Transactional
    public String createPhieuDat(CreatePhieuDatRequest req) {
        try {
            // 1. Kiểm tra slot có bị đặt trùng không
            boolean isConflict = phieuDatSanRepo.existsConflict(
                    req.getMaSan(), req.getBatDau(), req.getKetThuc()
            );
            if (isConflict) return null;

            // 2. Khởi tạo đối tượng Entity mới
            PhieuDatSanEntity entity = new PhieuDatSanEntity();
            entity.setMaPhieuDat("PD_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());            entity.setMaNguoiDung(req.getMaNguoiDung());
            entity.setMaSan(req.getMaSan());
            entity.setBatDau(req.getBatDau());
            entity.setKetThuc(req.getKetThuc());
            entity.setNgayLap(LocalDateTime.now());
            entity.setTrangThai("CHO_XAC_NHAN");

            // 3. Logic tính toán tổng tiền thực tế dựa trên số giờ (Cấu trúc truyền thống)
            double tongTienPhieu = 0;

            // Tìm thông tin thực thể sân đấu từ ID gửi lên
            var sanOptional = sanRepo.findById(req.getMaSan());
            if (sanOptional.isPresent()) {
                var san = sanOptional.get();

                // Kiểm tra an toàn xem trường giá của sân trong DB có bị null không
                double giaSan = san.getGia();

                // Tính toán khoảng cách thời gian giữa giờ bắt đầu và kết thúc
                if (req.getBatDau() != null && req.getKetThuc() != null) {
                    long soPhut = Duration.between(req.getBatDau(), req.getKetThuc()).toMinutes();
                    double soGio = soPhut / 60.0; // Đổi phút ra số thực giờ (Ví dụ: 90 phút = 1.5 giờ)

                    tongTienPhieu = soGio * giaSan;
                }
            }

            // Gán giá trị tổng tiền thực tế tính được vào đối tượng lưu trữ
            entity.setTongTien(tongTienPhieu);

            // 4. Đồng bộ lưu dữ liệu xuống MySQL thông qua Repository
            phieuDatSanRepo.save(entity);
            return entity.getMaPhieuDat();

        } catch (Exception e) {
            System.err.println("createPhieuDat error: " + e.getMessage());
            return null;
        }
    }

    // ─── Các method khác giữ nguyên ─────────────────────────────────────────

    public PhieuDatSanEntity getPhieuDat(String maPhieuDat) {
        return phieuDatSanRepo.findById(maPhieuDat).orElse(null);
    }

    public List<PhieuDatSanEntity> getPhieuDatSanTheoUser(String maNguoiDung) {
        return phieuDatSanRepo.findByMaNguoiDung(maNguoiDung);
    }
    public List<PhieuDatSanEntity> getPhieuDatTheoNgay(java.time.LocalDate ngay) {
        LocalDateTime startOfDay = ngay.atStartOfDay();
        LocalDateTime endOfDay   = ngay.atTime(23, 59, 59);
        return phieuDatSanRepo.findByBatDauBetween(startOfDay, endOfDay);
    }
    public boolean deletePhieuDat(String maPhieuDat) {
        if (!phieuDatSanRepo.existsById(maPhieuDat)) {
            return false;
        }
        phieuDatSanRepo.deleteById(maPhieuDat);
        return true;
    }
}
