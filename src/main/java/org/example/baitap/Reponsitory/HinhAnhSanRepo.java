package org.example.baitap.Reponsitory;

import org.example.baitap.Entities.HinhAnhSanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HinhAnhSanRepo extends JpaRepository<HinhAnhSanEntity, String> {
}