package com.example.suco.service.suco.baocao.user.workflow.gui;

import com.example.suco.model.BaoCaoSuCo;
import com.example.suco.repository.suco.baocao.SuCoAdminRepository;
import com.example.suco.mapper.SuCoMapper;
import com.example.suco.service.cloudinary.UploadResult;
import com.example.suco.service.file.FileStorageService;
import com.example.suco.service.location.GeocodingService;
import com.example.suco.service.suco.baocao.system.notification.BaoCaoRealtimeService;
import com.example.suco.service.suco.baocao.system.validation.TrungLapBaoCaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BaoCaoEnrichService {

    @Autowired
    private GeocodingService geocodingService;

    @Autowired
    private FileStorageService imageStorageService;

    @Autowired
    private SuCoAdminRepository reportRepository;

    @Autowired
    private TrungLapBaoCaoService trungLapBaoCaoService;

    @Autowired
    private BaoCaoRealtimeService realtimeService;

    @Autowired
    private SuCoMapper suCoMapper;

    public BaoCaoSuCo enrichAndSave(
            BaoCaoSuCo report,
            String base64
    ) {


        String address = geocodingService.getAddress(
                report.getViDo(),
                report.getKinhDo()
        );
        report.setDiaChi(address);

        // kiểm tra ảnh có hợp lệ không, nếu có thì lưu và set URL
        UploadResult result = imageStorageService.saveBase64(
        base64,
        "traffic-emergency/reports",
        "report",
        ".jpg"
        );

        report.setHinhAnhUrl(result.getUrl());
        report.setHinhAnhPublicId(result.getPublicId());

        report.setDoTinCay(1);

        BaoCaoSuCo saved = reportRepository.save(report);

        trungLapBaoCaoService.recalculateTrust(saved);

        saved = reportRepository.save(saved);

        realtimeService.broadcastReport(
                suCoMapper.toMapDto(saved)
        );

        realtimeService.broadcastAdminNotification(
                "Có báo cáo mới chờ AI xử lý: " + saved.getMoTa()
        );

        return saved;
    }
}