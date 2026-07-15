package org.example.baitap.Reponsitory;

import org.example.baitap.Entities.Bank.QR;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QRRepo extends JpaRepository<QR, String> {
}