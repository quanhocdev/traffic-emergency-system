package com.example.suco.controller.vanhanh.truso;

import com.example.suco.dto.info.truso.TruSoMapDto;
import com.example.suco.service.xacthuc.truso.TruSoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize; // ✅ Import thư viện này
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tru-so")
public class TruSoApiController {

    @Autowired
    private TruSoService truSoService;

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('USER', 'TRUSO', 'ADMIN')")
    public List<TruSoMapDto> getAllTruSo() {
        try {
            return truSoService.getAllTruSoForMap();
        } catch (Exception e) {
            System.err.println("🔥 LỖI TẠI TRỤ SỞ CONTROLLER: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}