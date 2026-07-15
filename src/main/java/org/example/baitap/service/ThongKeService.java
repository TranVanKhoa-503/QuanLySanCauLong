package org.example.baitap.service;

import org.example.baitap.Reponsitory.PhieuDatSanRepo;
import org.example.baitap.dto.TopCumSanDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ThongKeService {

    @Autowired
    private PhieuDatSanRepo phieuDatSanRepository;

    public List<TopCumSanDTO> getTop10CumSanDatNhieuNhat() {
        return phieuDatSanRepository
                .findTopCumSan(PageRequest.of(0, 10))
                .stream()
                .map(row -> new TopCumSanDTO((String) row[0], (Long) row[1]))
                .toList();
    }
}