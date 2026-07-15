//package org.example.baitap.api;
//
//
//import org.example.baitap.Entities.CumSanEntity;
//import org.example.baitap.dto.TopCumSanDTO;
//import org.example.baitap.service.CumSanService;
//import org.example.baitap.service.ThongKeService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/cumsan")
//public class CumSanController {
//
//    @Autowired
//    private CumSanService cumSanService;
//
//    @Autowired
//    private ThongKeService thongKeService;
//
//    @GetMapping("/{amount}")
//    public ResponseEntity<?> getCumSan(@PathVariable int amount) {
//        return ResponseEntity.ok(cumSanService.getCumSan(amount));
//    }
//
//    @GetMapping("/cum-san-info/{maCumSan}")
//    public ResponseEntity<?> getCumSanInfo(@PathVariable String maCumSan) {
//
//        return ResponseEntity.ok(cumSanService.getCumSanInfo(maCumSan));
//    }
//
//    @GetMapping("/top-10-cum-san")
//    public ResponseEntity<List<TopCumSanDTO>> getTop10CumSan() {
//
//        return ResponseEntity.ok(thongKeService.getTop10CumSanDatNhieuNhat());
//    }
//
//    @PostMapping("/create-cum-san")
//    public ResponseEntity<?> createCumSan(@RequestBody CumSanEntity cumsan) {
//
//        cumSanService.createCumSan(cumsan);
//
//        return ResponseEntity.ok("");
//    }
//
//    @PostMapping("/edit-cum-san")
//    public ResponseEntity<?> editCumSan(@RequestBody CumSanEntity cumSan) {
//
//        cumSanService.editCumSan(cumSan);
//
//        return ResponseEntity.ok("");
//    }
//
//    @GetMapping("/delete-cum-san/{maCumSan}")
//    public ResponseEntity<?> deleteCumSan(@PathVariable String maCumSan) {
//
//        var result = cumSanService.deleteCumSan(maCumSan);
//
//        if (result) {
//            return ResponseEntity.ok("Deleted successfully!");
//        }
//
//        return ResponseEntity.badRequest().body("Deleting failed!");
//    }
//}