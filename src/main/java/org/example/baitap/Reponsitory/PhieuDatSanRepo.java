package org.example.baitap.Reponsitory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.example.baitap.Entities.PhieuDatSanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PhieuDatSanRepo extends JpaRepository<PhieuDatSanEntity, String> {

    List<PhieuDatSanEntity> findByMaNguoiDung(String maNguoiDung);

    List<PhieuDatSanEntity> findByMaSan(String maSan);

    /**
     * Kiểm tra xem slot đã bị đặt trùng chưa.
     * Overlap khi: batDau_mới < ketThuc_cũ  AND  ketThuc_mới > batDau_cũ
     * Chỉ check phiếu đã xác nhận hoặc chờ xác nhận (bỏ qua đã hủy).
     */
    @Query("""
        SELECT COUNT(p) > 0 FROM PhieuDatSanEntity p
        WHERE p.maSan = :maSan
          AND p.trangThai IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN')
          AND p.batDau  < :ketThuc
          AND p.ketThuc > :batDau
        """)
    boolean existsConflict(
            @Param("maSan")    String maSan,
            @Param("batDau")   LocalDateTime batDau,
            @Param("ketThuc")  LocalDateTime ketThuc
    );
    List<PhieuDatSanEntity> findByBatDauBetween(
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );
    @Query("""
    SELECT s.maCumSan, COUNT(p) as soLan
    FROM PhieuDatSanEntity p
    JOIN SanEntity s ON p.maSan = s.maSan
    WHERE p.trangThai IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN')
    GROUP BY s.maCumSan
    ORDER BY soLan DESC
    """)
    List<Object[]> findTopCumSan(Pageable pageable);
    long countByMaNguoiDung(String maNguoiDung);
    long countByMaNguoiDungAndTrangThai(String maNguoiDung, String trangThai);
}
