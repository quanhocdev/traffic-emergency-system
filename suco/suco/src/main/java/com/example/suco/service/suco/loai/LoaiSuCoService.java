package com.example.suco.service.suco.loai;

import com.example.suco.model.LoaiSuCo;
import com.example.suco.repository.suco.loai.LoaiSuCoRepository;
import com.example.suco.service.cloudinary.UploadResult;
import com.example.suco.service.file.FileStorageService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class LoaiSuCoService {
    
    private static final Logger log = LoggerFactory.getLogger(LoaiSuCoService.class);
    
    @Autowired
    private LoaiSuCoRepository repository;

    @Autowired
    private FileStorageService fileStorageService;

    // Hàm tiện ích để tìm LoaiSuCo theo ID, dùng chung cho update và delete
    public LoaiSuCo findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Loại sự cố không tồn tại"
                ));
    }

    // Lấy tất cả loại sự cố
    public List<LoaiSuCo> getLoaiSuCo() {
        return repository.findAll();
    }

    // Tạo mới loại sự cố
    public LoaiSuCo createLoaiSuCo(String ten, MultipartFile file) throws IOException {
        log.info("\nAdmin gửi tên loại sự cố: {}", ten);
    if (ten == null || ten.trim().isEmpty()) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Tên loại sự cố không được để trống"
        );
    }
    

    LoaiSuCo l = new LoaiSuCo();
    l.setTen(ten);

    if (file != null && !file.isEmpty()) {
        UploadResult result =
        fileStorageService.saveMultipart(
                file,
                "traffic-emergency/icons"
        );

        l.setIconUrl(result.getUrl());
        l.setIconPublicId(result.getPublicId());
    }
    log.info("\nSau xử lý, tạo thành công loại sự cố:\nTen: {}\nIcon URL: {}", l.getTen(), l.getIconUrl());

    return repository.save(l);
}

    // Xóa loại sự cố theo ID
    public void deleteLoaiSuCo(Long id) {
    LoaiSuCo entity = findById(id);
    repository.delete(entity);
}


    // Cập nhật loại sự cố theo ID
    public LoaiSuCo updateLoaiSuCo(Long id, String ten, MultipartFile file) throws IOException {
        LoaiSuCo entity = findById(id);

        if (ten != null && !ten.isEmpty()) {
            entity.setTen(ten);
        }
        if (file != null && !file.isEmpty()) {
            UploadResult result =
        fileStorageService.saveMultipart(
                file,
                "traffic-emergency/icons"
        );

            entity.setIconUrl(result.getUrl());
            entity.setIconPublicId(result.getPublicId());
        }
        return repository.save(entity);
        }
}
