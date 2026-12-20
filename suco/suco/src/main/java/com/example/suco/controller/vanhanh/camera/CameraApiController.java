package com.example.suco.controller.vanhanh.camera;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize; // ✅ Import thư viện này
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.suco.dto.vanhanh.camera.CameraMapDto;
import com.example.suco.model.BaoCaoSuCo;
import com.example.suco.repository.suco.baocao.SuCoAdminRepository;
import com.example.suco.service.vanhanh.camera.CameraNearService;
import com.example.suco.service.vanhanh.camera.CameraService;

import java.util.List;

@RestController
@RequestMapping("/api/camera")
public class CameraApiController {

    @Autowired
    private CameraService cameraService;

    @Autowired
    private SuCoAdminRepository baoCaoSuCoRepository;

    @Autowired
    private CameraNearService cameraNearService;

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('USER', 'TRUSO', 'ADMIN')")
    public List<CameraMapDto> getAllCamera() {
        try {
            return cameraService.getAllCameraForMap();
        } catch (Exception e) {
            System.err.println("🔥 LỖI TẠI CAMERA CONTROLLER: " + e.getMessage());
            e.printStackTrace(); // In toàn bộ vết lỗi ra console
            throw e;
        }
    }

    @GetMapping("/near-by-incident/{id}")
    @PreAuthorize("hasAnyRole('USER', 'TRUSO', 'ADMIN')") // ✅ Cho phép ROLE_USER truy cập
    public List<CameraMapDto> getCameraByIncident(@PathVariable Long id) {

        BaoCaoSuCo report = baoCaoSuCoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sự cố"));

        return cameraNearService.getCamerasNearIncident(
                report.getViDo(),
                report.getKinhDo());
    }
}