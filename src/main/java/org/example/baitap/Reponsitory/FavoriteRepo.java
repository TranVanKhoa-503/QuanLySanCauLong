package org.example.baitap.Reponsitory;

import org.example.baitap.Entities.FavoriteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FavoriteRepo extends JpaRepository<FavoriteEntity, String> {
    List<FavoriteEntity> findAllByMaNguoiDung(String maNguoiDung);

    boolean existsByMaNguoiDungAndMaCumSan(String maNguoiDung, String maCumSan);
}