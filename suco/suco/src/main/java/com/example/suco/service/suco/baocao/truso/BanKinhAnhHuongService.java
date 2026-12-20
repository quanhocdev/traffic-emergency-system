
package com.example.suco.service.suco.baocao.truso;

import com.example.suco.dto.suco.baocao.SuCoMapResponseDTO;
import com.example.suco.mapper.SuCoMapper;
import com.example.suco.model.BaoCaoSuCo;
import com.example.suco.model.TruSo;
import com.example.suco.model.enums.TrangThaiXuLy;
import com.example.suco.repository.suco.baocao.SuCoAdminRepository;
import com.example.suco.service.suco.baocao.system.notification.BaoCaoRealtimeService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class BanKinhAnhHuongService {

    private static final Logger log = LoggerFactory.getLogger(BanKinhAnhHuongService.class);

    @Autowired
    private SuCoAdminRepository reportRepository;

    @Autowired
    private BaoCaoRealtimeService realtimeService;

    @Autowired
    private SuCoMapper suCoMapper;

    @Transactional
    public Map<String, Object> capNhatBanKinhAnhHuong(
            Long id,
            Double banKinhAnhHuong,
            TruSo current) {

        // 1. Tìm báo cáo sự cố
        BaoCaoSuCo suCo = reportRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy sự cố"));

        // 2. Kiểm tra bán kính
        if (banKinhAnhHuong == null || banKinhAnhHuong < 0
                || !Double.isFinite(banKinhAnhHuong)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Bán kính ảnh hưởng không hợp lệ");
        }

        // 3. Chỉ cho phép cập nhật khi đang xử lý
        if (suCo.getTrangThaiXuLy() != TrangThaiXuLy.DANG_XU_LY) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chỉ được cập nhật bán kính khi sự cố đang xử lý!");
        }

        // 4. Kiểm tra sự cố đã được trụ sở tiếp nhận
        if (suCo.getTruSoTiepNhan() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sự cố chưa được tiếp nhận!");
        }

        // 5. Kiểm tra quyền trụ sở
        if (current == null || current.getId() == null
                || !current.getId().equals(suCo.getTruSoTiepNhan().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bạn không có quyền chỉnh sửa bán kính ảnh hưởng của sự cố này!");
        }

        log.info(
                "Trụ sở {} cập nhật bán kính ảnh hưởng sự cố {} thành {} mét",
                current.getTenTruSo(),
                id,
                banKinhAnhHuong);

        // 6. Cập nhật và lưu
        suCo.setBanKinhAnhHuong(banKinhAnhHuong);

        BaoCaoSuCo saved = reportRepository.save(suCo);

        // 7. Chuyển sang DTO để phát realtime
        SuCoMapResponseDTO dto = suCoMapper.toMapDto(saved);

        if (saved.getTruSoTiepNhan() != null) {
            realtimeService.broadcastTruSo(
                    saved.getTruSoTiepNhan().getId(),
                    dto);
        }

        realtimeService.broadcastReport(dto);

        log.info(
                "Cập nhật bán kính ảnh hưởng thành công: {} mét",
                saved.getBanKinhAnhHuong());

        return Map.of(
                "message", "Cập nhật bán kính ảnh hưởng thành công",
                "banKinhAnhHuongMoi", saved.getBanKinhAnhHuong());
    }
}
