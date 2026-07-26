package com.example.suco.service.vanhanh.camera;

import com.example.suco.dto.vanhanh.camera.CameraMapDto;
import com.example.suco.dto.vanhanh.camera.CameraRequestDTO;
import com.example.suco.dto.vanhanh.camera.CameraResponseDTO;
import com.example.suco.mapper.info.InfoCameraMapper;
import com.example.suco.model.Camera;
import com.example.suco.repository.vanhanh.CameraRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.suco.service.cloudinary.UploadResult;
import com.example.suco.service.file.FileStorageService;
import com.example.suco.service.geohash.GeoHashService;
import com.example.suco.service.location.GeocodingService;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class CameraService {
    @Autowired
    private CameraRepository cameraRepository;

    @Autowired
private InfoCameraMapper cameraMapper;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
private GeocodingService geocodingService;

@Autowired
private FileStorageService fileStorageService;

@Autowired
private GeoHashService geoHashHelperService;


    public CameraResponseDTO createCamera(CameraRequestDTO dto){

    System.out.println("===== CREATE CAMERA =====");

    Camera camera = cameraMapper.toEntity(dto);

    if(dto.getAnhCamera() != null && !dto.getAnhCamera().isEmpty()){

        System.out.println("Upload image start");

        UploadResult imageResult =
                fileStorageService.saveMultipart(
                        dto.getAnhCamera(),
                        "traffic-emergency/cameras"
                );

        System.out.println("Upload image success: " + imageResult.getUrl());

        camera.setAnhCamera(imageResult.getUrl());
        camera.setAnhCameraPublicId(imageResult.getPublicId());
    }

    if(dto.getVideoFile() != null && !dto.getVideoFile().isEmpty()){

        System.out.println("Upload video start");

        UploadResult videoResult =
                fileStorageService.saveMultipart(
                        dto.getVideoFile(),
                        "traffic-emergency/cameras/videos"
                );

        System.out.println("Upload video success: " + videoResult.getUrl());

        camera.setVideoUrl(videoResult.getUrl());
        camera.setVideoPublicId(videoResult.getPublicId());
    }

    System.out.println("Before save database");

    Camera saved = saveCamera(camera);

    System.out.println("Save database success");

    return cameraMapper.toResponseDto(saved);
}

public CameraResponseDTO updateCamera(Long id, CameraRequestDTO dto) {

    Camera camera = cameraRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy camera"));

    // cập nhật tên
    camera.setTenCamera(dto.getTenCamera());

    // cập nhật tọa độ
    camera.setKinhDo(dto.getKinhDo());
    camera.setViDo(dto.getViDo());

    // cập nhật ảnh nếu có
    if (dto.getAnhCamera() != null && !dto.getAnhCamera().isEmpty()) {

    if (camera.getAnhCameraPublicId() != null) {
        fileStorageService.delete(camera.getAnhCameraPublicId());
    }

    UploadResult result =
            fileStorageService.saveMultipart(
                    dto.getAnhCamera(),
                    "traffic-emergency/cameras"
            );

    camera.setAnhCamera(result.getUrl());
    camera.setAnhCameraPublicId(result.getPublicId());
}

    // cập nhật video nếu có
    if (dto.getVideoFile() != null && !dto.getVideoFile().isEmpty()) {

    if (camera.getVideoPublicId() != null) {
        fileStorageService.delete(camera.getVideoPublicId());
    }

    UploadResult result =
            fileStorageService.saveMultipart(
                    dto.getVideoFile(),
                    "traffic-emergency/cameras/videos"
            );

    camera.setVideoUrl(result.getUrl());
    camera.setVideoPublicId(result.getPublicId());
}

    Camera saved = saveCamera(camera);

    return cameraMapper.toResponseDto(saved);
}
public CameraResponseDTO updateLocation(
        Long id,
        double kinhDo,
        double viDo
){

    Camera camera = cameraRepository.findById(id)
            .orElseThrow(
                () -> new RuntimeException("Không tìm thấy camera")
            );

    camera.setKinhDo(kinhDo);
    camera.setViDo(viDo);

    Camera saved = saveCamera(camera);

    return cameraMapper.toResponseDto(saved);
}

public CameraResponseDTO getCameraDetail(Long id){

    Camera camera = cameraRepository.findById(id)
            .orElseThrow(
                () -> new RuntimeException("Không tìm thấy camera")
            );

    return cameraMapper.toResponseDto(camera);
}

    // 1. Lấy tất cả camera (Dạng Model cho Admin quản lý bảng)
   public List<CameraResponseDTO> getAllCameras() {
    return cameraRepository.findAll()
            .stream()
            .map(cameraMapper::toResponseDto)
            .toList();
}
    // 2. Lấy danh sách camera chưa gán tọa độ 
    public List<CameraResponseDTO> getCamerasChuaGan() {
        return cameraRepository.findAll().stream()
                .filter(c -> c.getKinhDo() == null || c.getKinhDo() == 0.0)
                .map(cameraMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    // 3. Lấy tất cả camera dưới dạng DTO (Dùng cho Mapbox API)
    public List<CameraMapDto> getAllCameraForMap() {
    return cameraRepository.findAll().stream()
            .filter(c -> c.getKinhDo() != null && c.getKinhDo() != 0.0)
            .map(cameraMapper::toMapDto)
            .collect(Collectors.toList());
    }

    // 4. Lưu hoặc Cập nhật vị trí Camera
@Transactional
private Camera saveCamera(Camera camera) {

    if (camera.getViDo() != null
            && camera.getKinhDo() != null
            && camera.getViDo() != 0) {

        camera.setGeohash(
                geoHashHelperService.getGeoHash(
                    camera.getViDo(),
                    camera.getKinhDo(),
                    8
                )
        );
        camera.setDiaChi(
                geocodingService.getAddress(
                        camera.getViDo(),
                        camera.getKinhDo()
                )
        );
    }


    Camera saved = cameraRepository.save(camera);


    messagingTemplate.convertAndSend(
            "/topic/camera",
            cameraMapper.toMapDto(saved)
    );


    return saved;
}
// 5. Xóa Camera
@Transactional
public void deleteCamera(Long id) {

    Camera camera = cameraRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Camera không tồn tại"));

    // Xóa ảnh trên Cloudinary
    if (camera.getAnhCameraPublicId() != null
            && !camera.getAnhCameraPublicId().isBlank()) {

        fileStorageService.delete(
                camera.getAnhCameraPublicId()
        );
    }

    // Xóa video trên Cloudinary
    if (camera.getVideoPublicId() != null
            && !camera.getVideoPublicId().isBlank()) {

        fileStorageService.delete(
                camera.getVideoPublicId()
        );
    }

    // Xóa bản ghi trong Database
    cameraRepository.delete(camera);

    // Thông báo realtime
    messagingTemplate.convertAndSend(
            "/topic/camera-delete",
            id
    );
}
    
}