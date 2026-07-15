// service/UserStatsService.java
package org.example.baitap.service;

import org.example.baitap.Entities.*;
import org.example.baitap.Reponsitory.*;
import org.example.baitap.dto.CumSanStatDTO;
import org.example.baitap.dto.UserStatsDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserStatsService {

    @Autowired private UserRepo            userRepo;
    @Autowired private PhieuDatSanRepo     phieuDatRepo;
    @Autowired private HoaDonRepo          hoaDonRepo;
    @Autowired private SanRepo             sanRepo;
    @Autowired private CumSanRepo          cumSanRepo;

    public UserStatsDTO getStats(String username) {
        UserEntity user = userRepo.findById(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        UserStatsDTO dto = new UserStatsDTO();
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRole(user.getRole());

        // ── Phiếu đặt ──────────────────────────────────
        List<PhieuDatSanEntity> phieuList = phieuDatRepo.findByMaNguoiDung(username);
        dto.setTongPhieuDat(phieuList.size());
        dto.setPhieuDangChoXuLy(phieuList.stream().filter(p -> "PENDING".equalsIgnoreCase(p.getTrangThai())).count());
        dto.setPhieuHoanThanh(phieuList.stream().filter(p -> "DONE".equalsIgnoreCase(p.getTrangThai())).count());
        dto.setPhieuHuy(phieuList.stream().filter(p -> "CANCELLED".equalsIgnoreCase(p.getTrangThai())).count());

        // ── Hóa đơn ────────────────────────────────────
        List<String> maPhieuList = phieuList.stream()
                .map(PhieuDatSanEntity::getMaPhieuDat)
                .collect(Collectors.toList());

        if (!maPhieuList.isEmpty()) {
            List<HoaDonEntity> hoaDonList = hoaDonRepo.findByMaPhieuDatIn(maPhieuList);
            dto.setTongHoaDon(hoaDonList.size());
            dto.setTongChiTieu(hoaDonList.stream().mapToDouble(HoaDonEntity::getTongTien).sum());
        } else {
            dto.setTongHoaDon(0);
            dto.setTongChiTieu(0);
        }

        // ── Cụm sân đã đặt ─────────────────────────────
        // Nhóm phiếu đặt theo maSan → maCumSan
        Map<String, Long> sanCountMap = phieuList.stream()
                .collect(Collectors.groupingBy(PhieuDatSanEntity::getMaSan, Collectors.counting()));

        // Với mỗi san → tìm cumSan
        Map<String, List<String>> cumSanToSanMap = new LinkedHashMap<>();
        Map<String, Long>         cumSanSoLanMap = new LinkedHashMap<>();

        for (Map.Entry<String, Long> entry : sanCountMap.entrySet()) {
            String maSan = entry.getKey();
            long soLan   = entry.getValue();

            sanRepo.findById(maSan).ifPresent(san -> {
                String maCum = san.getMaCumSan();
                cumSanToSanMap.computeIfAbsent(maCum, k -> new ArrayList<>()).add(maSan);
                cumSanSoLanMap.merge(maCum, soLan, Long::sum);
            });
        }
        List<PhieuDatSanEntity> recent = phieuList.stream()
                .sorted(Comparator.comparing(PhieuDatSanEntity::getNgayLap,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(10)
                .collect(Collectors.toList());
        dto.setPhieuGanNhat(recent);
        List<CumSanStatDTO> cumSanStats = new ArrayList<>();
        for (String maCum : cumSanSoLanMap.keySet()) {
            cumSanRepo.findById(maCum).ifPresent(cum -> {
                CumSanStatDTO cs = new CumSanStatDTO(
                        cum.getMaCumSan(),
                        cum.getTenCumSan(),
                        cum.getDiaChi(),
                        cumSanSoLanMap.get(maCum),
                        cumSanToSanMap.get(maCum).size()
                );
                cumSanStats.add(cs);
            });
        }
        // Sắp xếp theo số lần đặt giảm dần
        cumSanStats.sort(Comparator.comparingLong(CumSanStatDTO::getSoLanDat).reversed());
        dto.setCumSanDaDat(cumSanStats);

        return dto;
    }
}