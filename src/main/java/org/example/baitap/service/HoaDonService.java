package org.example.baitap.service;

import org.example.baitap.Entities.HoaDonEntity;
import org.example.baitap.Reponsitory.HoaDonRepo;
import org.example.baitap.Reponsitory.PhieuDatSanRepo;
import org.example.baitap.dto.CreateHoaDonRequest;
import org.example.baitap.dto.BankAccountDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class HoaDonService {

    @Autowired
    private HoaDonRepo hoaDonRepo;
    @Autowired
    private PhieuDatSanRepo phieuDatSanRepo;
    // ─── Tạo hóa đơn mới ────────────────────────────────────────────────────
    /**
     * Tạo một HoaDonEntity từ request DTO và lưu vào DB.
     * Được gọi từ InvoiceController.submitInvoice() (POST /api/hoa-don)
     */
    public boolean addHoaDon(HoaDonEntity hoaDon) {
        System.out.println("Before save: " + hoaDon.getNgayLap());
        hoaDonRepo.save(hoaDon);
        System.out.println("After save: " + hoaDon.getNgayLap());
        return true;
    }

    /**
     * Nhận DTO từ frontend, tạo entity rồi lưu.
     * Trả về maHoaDon vừa tạo nếu thành công, null nếu thất bại.
     */
    public String createHoaDon(CreateHoaDonRequest request) {
        try {
            HoaDonEntity entity = new HoaDonEntity();
            // Tự sinh mã nếu frontend không gửi
            String maHoaDon = (request.getMaHoaDon() != null && !request.getMaHoaDon().isBlank())
                    ? request.getMaHoaDon()
                    : "HD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            entity.setMaHoaDon(maHoaDon);
            entity.setMaPhieuDat(request.getMaPhieuDat());
            entity.setMaKhuyenMai(request.getMaKhuyenMai());   // có thể null
            entity.setTongTien(request.getTongTien());
            entity.setBillThanhToan(request.getBillThanhToan());
            entity.setNgayLap(LocalDateTime.now());             // luôn dùng server time

            hoaDonRepo.save(entity);
            return maHoaDon;

        } catch (Exception e) {
            System.err.println("createHoaDon error: " + e.getMessage());
            return null;
        }
    }
    @Transactional
    public boolean codeThanhToanHoaDon(CreateHoaDonRequest req) {
        try {
            // 1. Kiểm tra sự tồn tại của Phiếu đặt sân bằng cấu trúc truyền thống
            var phieuOptional = phieuDatSanRepo.findById(req.getMaPhieuDat());
            if (phieuOptional.isPresent() == false) {
                return false; // Không tìm thấy phiếu đặt tương ứng
            }
            var phieuDat = phieuOptional.get();

            // 2. Khởi tạo đối tượng thực thể Hóa đơn mới
            HoaDonEntity hoaDon = new HoaDonEntity();

            // Tự động tạo chuỗi mã hóa đơn ngẫu nhiên dạng: HD-XXXXXXXX
            String maHDNgauNhien = "HD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            hoaDon.setMaHoaDon(maHDNgauNhien);

            // Điền đầy đủ các thuộc tính khớp chính xác với Entity của bạn
            hoaDon.setMaPhieuDat(req.getMaPhieuDat());
            hoaDon.setMaKhuyenMai(req.getMaKhuyenMai());
            hoaDon.setTongTien(req.getTongTien());
            hoaDon.setBillThanhToan(req.getBillThanhToan());
            hoaDon.setNgayLap(LocalDateTime.now()); // Khớp với trường ngayLap trong thực thể

            // Lưu trữ thực thể hóa đơn vào cơ sở dữ liệu MySQL
            hoaDonRepo.save(hoaDon);

            // 3. Chuyển đổi trạng thái của phiếu đặt sân sang "DA_THANH_TOAN"
            phieuDat.setTrangThai("DA_THANH_TOAN");
            phieuDatSanRepo.save(phieuDat);

            return true;
        } catch (Exception e) {
            System.err.println("Lỗi thực hiện lưu hóa đơn: " + e.getMessage());
            return false;
        }
    }
    // ─── Lấy hóa đơn theo mã phiếu đặt ─────────────────────────────────────
    /**
     * Trả về HoaDonEntity đầu tiên khớp maPhieuDat, hoặc null nếu chưa có.
     * Dùng trong GET /get-hoa-don/{maPhieuDat}.
     */
//    public HoaDonEntity getHoaDon(String maPhieuDat) {
//        // Ưu tiên dùng query có sẵn trong repo nếu đã khai báo
//        // hoaDonRepo.findByMaPhieuDat(maPhieuDat) — xem HoaDonRepo bên dưới
//        return hoaDonRepo.findAll().stream()
//                .filter(hd -> maPhieuDat.equals(hd.getMaPhieuDat()))
//                .findFirst()
//                .orElse(null);
//    }
//    @Autowired
//    private org.example.baitap.Reponsitory.HoaDonRepo hoaDonRepo; // Đảm bảo đã inject repo này

    public HoaDonEntity getHoaDon(String maPhieuDat) {
        if (maPhieuDat == null) {
            return null;
        }

        // Lấy toàn bộ danh sách hóa đơn từ Database về
        List<HoaDonEntity> danhSachHoaDon = (List<HoaDonEntity>) hoaDonRepo.findAll();

        // Dùng vòng lặp for truyền thống để tìm hóa đơn có maPhieuDat trùng khớp
        for (int i = 0; i < danhSachHoaDon.size(); i++) {
            HoaDonEntity hoaDon = danhSachHoaDon.get(i);
            if (hoaDon.getMaPhieuDat() != null && hoaDon.getMaPhieuDat().equals(maPhieuDat)) {
                return hoaDon; // Tìm thấy thì trả về ngay lập tức
            }
        }

        return null; // Không tìm thấy bản ghi nào khớp
    }
    /**
     * Lấy hóa đơn theo mã hóa đơn chính.
     */
    public HoaDonEntity getHoaDonByMa(String maHoaDon) {
        return hoaDonRepo.findById(maHoaDon).orElse(null);
    }

    /**
     * Lấy tất cả hóa đơn của một người dùng
     * (join qua PhieuDatSan trong service tầng trên, hoặc dùng query).
     */
    public List<HoaDonEntity> getHoaDonByUser(String maNguoiDung) {
        // Cần HoaDonRepo.findByMaNguoiDung — xem repo bên dưới
        return hoaDonRepo.findByMaNguoiDung(maNguoiDung);
    }

    // ─── Cập nhật bill sau khi upload ───────────────────────────────────────
    /**
     * Cập nhật đường dẫn bill thanh toán vào hóa đơn đã có.
     */
    public boolean updateBill(String maPhieuDat, String billUrl) {
        HoaDonEntity hd = getHoaDon(maPhieuDat);
        if (hd == null) return false;
        hd.setBillThanhToan(billUrl);
        hoaDonRepo.save(hd);
        return true;
    }

    // ─── Danh sách ngân hàng thanh toán (hardcode hoặc từ config) ───────────
    /**
     * Trả về danh sách tài khoản ngân hàng nhận tiền.
     * Có thể đổi sang lấy từ DB / application.properties tùy dự án.
     */
    public List<BankAccountDTO> getBankList() {
        return List.of(
            new BankAccountDTO("MBBANK",  "0383222791", "LE NGUYEN VIET HUNG"),
            new BankAccountDTO("VIETCOMBANK", "1234567890", "LE NGUYEN VIET HUNG")
        );
    }
}
