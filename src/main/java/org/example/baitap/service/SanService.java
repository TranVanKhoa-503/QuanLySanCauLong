package org.example.baitap.service;


import org.example.baitap.Entities.SanEntity;
import org.example.baitap.Reponsitory.SanRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SanService {

    @Autowired
    private SanRepo sanRepo;

    public List<SanEntity> getSanTheoCum(String maCum) {

        List<SanEntity> sanList = new ArrayList<>();

        for (var s : sanRepo.findAll()) {
            if (s.getMaCumSan().equals(maCum)) {
                if (s.isTrangThai()) {
                    sanList.add(s);
                }
            }
        }

        return sanList;
    }

    public int getSoLuongSan() {

        return (int)sanRepo.count();

    }

    public SanEntity getSanInfo(String maSan) {

        for (var s : sanRepo.findAll()) {
            if (s.getMaSan().equals(maSan)) {
                return s;
            }
        }
        return null;
    }

    public List<SanEntity> getAllSanTheoCum(String maCumSan) {
        List<SanEntity> sanList = new ArrayList<>();

        for (var s : sanRepo.findAll()) {
            if (s.getMaCumSan().equals(maCumSan)) {
                sanList.add(s); // Cứ thuộc cụm này là lấy lên bảng hiển thị
            }
        }

        return sanList;
    }

    // 1. SỬA HÀM XÓA: Xóa vĩnh viễn khỏi Database
    public boolean deleteSan(String maSan) {
        var exist = sanRepo.findById(maSan);

        if (exist.isPresent()) {
            sanRepo.delete(exist.get()); // Gọi lệnh delete để xóa hẳn hàng dữ liệu trong SQL
            return true;
        }

        return false;
    }

    // 2. SỬA HÀM THÊM MỚI: Luôn bật trạng thái true cho sân mới tinh
    public boolean addNewSan(SanEntity san) {
        var exist = sanRepo.findById(san.getMaSan());

        if (exist.isEmpty()) {
            san.setTrangThai(true); // Luôn set true để hiển thị lên bảng công cộng
            sanRepo.save(san);
            return true;
        }

        return false; // Trả về false nếu trùng mã (Tuy nhiên dùng UUID tự sinh thì không lo trùng)
    }

    public boolean editSan(SanEntity san) {

        var exist = sanRepo.findById(san.getMaSan());

        if (exist.isPresent()) {
            sanRepo.save(san);
            return true;
        }

        return false;
    }


}