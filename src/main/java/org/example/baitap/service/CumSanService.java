package org.example.baitap.service;

import org.example.baitap.Entities.CumSanEntity;
import org.example.baitap.Reponsitory.CumSanRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CumSanService {

    @Autowired
    private CumSanRepo cumSanRepo;

//    public List<CumSanEntity> getCumSan(int soLuong) {
//
//        if (soLuong > cumSanRepo.count()) soLuong = (int)cumSanRepo.count();
//
//        List<CumSanEntity> cumSanList = new ArrayList<>();
//        List<CumSanEntity> ds = cumSanRepo.findAll();
//
//        for (int i = 0; i < soLuong; i++) {
//            if (ds.get(i).getTrangThai().equals("ACTIVE")) {
//                cumSanList.add(ds.get(i));
//            }
//        }
//
//        return cumSanList;
//    }
    public List<CumSanEntity> getCumSan(int soLuong) {
        // Lấy tất cả danh sách từ Database lên
        List<CumSanEntity> ds = cumSanRepo.findAll();

        if (ds == null || ds.isEmpty()) {
            return new ArrayList<>(); // Trả về list rỗng an toàn nếu DB chưa có gì
        }

        // Dùng Stream để xử lý mượt mà và an toàn
        return ds.stream()
                .filter(cumSan -> cumSan.getTrangThai() != null && cumSan.getTrangThai().equals("ACTIVE")) // Chỉ lấy sân ACTIVE, né luôn lỗi NullPointerException
                .limit(soLuong) // Giới hạn đúng số lượng bạn cần lấy
                .toList(); // Gộp lại thành List trả về
    }

    public CumSanEntity getCumSanInfo(String maCumSan) {

        for (var cs : cumSanRepo.findAll()) {
            if (cs.getMaCumSan().equals(maCumSan)) {
                return cs;
            }
        }

        return null;
    }

    public void createCumSan(CumSanEntity cumsan) {

        var exist = cumSanRepo.findById(cumsan.getMaCumSan());

        if (exist.isEmpty()) {
            cumSanRepo.save(cumsan);
        }
    }

    public void editCumSan(CumSanEntity cumsan) {

        var exist = cumSanRepo.findById(cumsan.getMaCumSan());

        if (!exist.isEmpty()) {
            cumSanRepo.save(cumsan);
        }
    }

    public boolean deleteCumSan(String maCumSan) {

        var exist = cumSanRepo.findById(maCumSan);

        if (exist.isPresent()) {

            CumSanEntity cumSan = exist.get();
            cumSan.setTrangThai("DELETED");

            cumSanRepo.save(cumSan);

            return true;
        }

        return false;
    }
    // Thêm hàm này vào file CumSanService.java của bạn
    public List<CumSanEntity> searchCumSan(String keyword) {
        // 1. Lấy danh sách thô khớp từ khóa từ database lên
        List<CumSanEntity> danhSachTho = cumSanRepo.searchByTenOrDiaChi(keyword);
        List<CumSanEntity> ketQuaLoc = new ArrayList<>();

        if (danhSachTho == null || danhSachTho.isEmpty()) {
            return ketQuaLoc; // Trả về danh sách rỗng an toàn nếu không khớp từ khóa nào
        }

        // 2. Duyệt vòng lặp truyền thống để lọc chỉ lấy các sân đang hoạt động (ACTIVE)
        for (int i = 0; i < danhSachTho.size(); i++) {
            CumSanEntity cs = danhSachTho.get(i);

            // Kiểm tra trạng thái an toàn để tránh NullPointerException
            if (cs.getTrangThai() != null && cs.getTrangThai().equals("ACTIVE")) {
                ketQuaLoc.add(cs);
            }
        }

        return ketQuaLoc;
    }
}