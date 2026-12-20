
package com.example.suco.controller.suco.baocao.truso;

import com.example.suco.dto.suco.baocao.truso.BanKinhAnhHuongRequestDTO;
import com.example.suco.model.TruSo;
import com.example.suco.service.suco.baocao.truso.BanKinhAnhHuongService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping
public class BanKinhAnhHuongController {

    @Autowired
    private BanKinhAnhHuongService banKinhService;

    @PatchMapping("/su-co/cap-nhat-ban-kinh-anh-huong/{id}")
    public ResponseEntity<?> capNhatBanKinhAnhHuong(
            @PathVariable Long id,
            @Valid @RequestBody BanKinhAnhHuongRequestDTO body,
            HttpSession session) {

        TruSo current = (TruSo) session.getAttribute("currentTruSo");

        if (current == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Vui lòng đăng nhập!"));
        }

        Map<String, Object> result = banKinhService.capNhatBanKinhAnhHuong(
                id,
                body.getBanKinhAnhHuong(),
                current);

        return ResponseEntity.ok(result);
    }
}
