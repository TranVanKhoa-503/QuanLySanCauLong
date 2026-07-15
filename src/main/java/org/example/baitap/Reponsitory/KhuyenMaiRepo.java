package org.example.baitap.Reponsitory;

import org.example.baitap.Entities.voucher.KhuyenMaiEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KhuyenMaiRepo extends JpaRepository<KhuyenMaiEntity, String> {
}