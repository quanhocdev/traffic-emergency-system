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

    public LoaiSuCo findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Loại sự cố không tồn tại"
            ));
    }

    public List<LoaiSuCo> getLoaiSuCo() {
        return repository.findAll();
    }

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
            UploadResult result = fileStorageService.saveMultipart(
                file,
                "traffic-emergency/icons"
            );

            l.setIconUrl(result.getUrl());
            l.setIconPublicId(result.getPublicId());
        }
        log.info("\nSau xử lý, tạo thành công loại sự cố:\nTen: {}\nIcon URL: {}", l.getTen(), l.getIconUrl());

        return repository.save(l);
    }

    // Xóa loại sự cố (Database + Cloudinary)
    public void deleteLoaiSuCo(Long id) {
        LoaiSuCo entity = findById(id);

        // 1. Nếu loại sự cố này có icon trên Cloudinary -> Xóa file trên Cloud trước
        if (entity.getIconPublicId() != null && !entity.getIconPublicId().isEmpty()) {
            try {
                fileStorageService.delete(entity.getIconPublicId());
                log.info("Đã xóa icon cũ trên Cloudinary: {}", entity.getIconPublicId());
            } catch (Exception e) {
                log.error("Lỗi khi xóa icon trên Cloudinary: {}", e.getMessage());
            }
        }

        // 2. Xóa record trong Database
        repository.delete(entity);
    }

    // Cập nhật loại sự cố theo ID
    public LoaiSuCo updateLoaiSuCo(Long id, String ten, MultipartFile file) throws IOException {
        LoaiSuCo entity = findById(id);

        if (ten != null && !ten.trim().isEmpty()) {
            entity.setTen(ten);
        }

        if (file != null && !file.isEmpty()) {
            // 1. Xóa icon CŨ trên Cloudinary trước khi ghi đè icon mới
            if (entity.getIconPublicId() != null && !entity.getIconPublicId().isEmpty()) {
                try {
                    fileStorageService.delete(entity.getIconPublicId());
                } catch (Exception e) {
                    log.error("Lỗi xóa icon cũ khi update: {}", e.getMessage());
                }
            }

            // 2. Upload icon MỚI
            UploadResult result = fileStorageService.saveMultipart(
                file,
                "traffic-emergency/icons"
            );

            entity.setIconUrl(result.getUrl());
            entity.setIconPublicId(result.getPublicId());
        }

        return repository.save(entity);
    }
}