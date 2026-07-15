package org.example.baitap.Reponsitory;

import org.example.baitap.Entities.HoaDonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HoaDonRepo extends JpaRepository<HoaDonEntity, String> {

    // Tìm hóa đơn theo mã phiếu đặt (1-1)
    Optional<HoaDonEntity> findByMaPhieuDat(String maPhieuDat);

    // Tìm hóa đơn của người dùng (join qua PhieuDatSan)
    @Query("""
        SELECT h FROM HoaDonEntity h
        JOIN PhieuDatSanEntity p ON h.maPhieuDat = p.maPhieuDat
        WHERE p.maNguoiDung = :maNguoiDung
        ORDER BY h.ngayLap DESC
        """)
    List<HoaDonEntity> findByMaNguoiDung(@Param("maNguoiDung") String maNguoiDung);

    // Kiểm tra hóa đơn đã tồn tại chưa
    boolean existsByMaPhieuDat(String maPhieuDat);
    List<HoaDonEntity> findByMaPhieuDatIn(List<String> maPhieuDatList);

    // Tổng chi tiêu của user
    @Query("SELECT COALESCE(SUM(h.tongTien), 0) FROM HoaDonEntity h WHERE h.maPhieuDat IN :maList")
    double sumTongTienByMaPhieuDatIn(@Param("maList") List<String> maList);
}
