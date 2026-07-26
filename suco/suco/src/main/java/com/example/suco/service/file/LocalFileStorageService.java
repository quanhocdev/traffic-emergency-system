package com.example.suco.service.file;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.suco.service.cloudinary.UploadResult;

import java.io.IOException;
import java.nio.file.*;
import java.util.Base64;

@Service
public class LocalFileStorageService implements FileStorageService {

    @Override
public UploadResult saveBase64(
        String base64,
        String folder,
        String prefix,
        String extension
) {
    try {

        String fileName =
                System.currentTimeMillis() + "_" + prefix + extension;

        Path uploadPath = Paths.get(
                System.getProperty("user.dir"),
                "uploads",
                folder
        );

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String cleanBase64 = base64.contains(",")
                ? base64.split(",")[1]
                : base64;

        byte[] bytes = Base64.getDecoder().decode(cleanBase64);

        Files.write(uploadPath.resolve(fileName), bytes);

        return new UploadResult(
                "/uploads/" + folder + "/" + fileName,
                null
        );

    } catch (IOException e) {
        throw new RuntimeException("Lỗi lưu file", e);
    }
}

    @Override
public UploadResult saveMultipart(
        MultipartFile file,
        String folder
) {
    try {
        String filename =
                System.currentTimeMillis() + "_" + file.getOriginalFilename();

        Path uploadDir = Paths.get(
                System.getProperty("user.dir"),
                "uploads",
                folder
        );

        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        Files.copy(
                file.getInputStream(),
                uploadDir.resolve(filename),
                StandardCopyOption.REPLACE_EXISTING
        );

        return new UploadResult(
                "/uploads/" + folder + "/" + filename,
                null
        );

    } catch (IOException e) {
        throw new RuntimeException("Lỗi lưu multipart file", e);
    }
}
// @Override
// public void delete(String publicId) {

//     if (publicId == null || publicId.isBlank()) {
//         return;
//     }

//     try {

//         String relativePath = publicId.startsWith("/")
//                 ? publicId.substring(1)
//                 : publicId;

//         Path file = Paths.get(
//                 System.getProperty("user.dir"),
//                 relativePath
//         );

//         Files.deleteIfExists(file);

//     } catch (IOException e) {
//         throw new RuntimeException("Không thể xóa file", e);
//     }
// }
@Override
public void delete(String publicId) {
    // không làm gì
}
}