package org.example.baitap.Reponsitory;

import org.example.baitap.Entities.CumSanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CumSanRepo extends JpaRepository<CumSanEntity, String> {
    @Query("SELECT c FROM CumSanEntity c WHERE c.tenCumSan LIKE %:keyword% OR c.diaChi LIKE %:keyword%")
    List<CumSanEntity> searchByTenOrDiaChi(@Param("keyword") String keyword);
}