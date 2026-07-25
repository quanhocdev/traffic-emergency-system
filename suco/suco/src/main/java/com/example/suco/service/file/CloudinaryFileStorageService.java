package com.example.suco.service.file;
import com.example.suco.service.cloudinary.CloudinaryService;
import com.example.suco.service.cloudinary.UploadResult;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


@Service
public class CloudinaryFileStorageService implements FileStorageService {

    private final CloudinaryService cloudinaryService;

    public CloudinaryFileStorageService(
            CloudinaryService cloudinaryService
    ) {
        this.cloudinaryService = cloudinaryService;
    }

    @Override
    public UploadResult saveMultipart(
            MultipartFile file,
            String folder
    ) {
        return cloudinaryService.uploadImage(file, folder);
    }

    @Override
    public UploadResult saveBase64(
            String base64,
            String folder,
            String prefix,
            String extension
    ) {
        throw new UnsupportedOperationException("Chưa implement");
    }

    @Override
    public void delete(String publicId) {
        // sẽ làm sau
    }
}