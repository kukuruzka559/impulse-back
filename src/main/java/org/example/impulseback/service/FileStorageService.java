package org.example.impulseback.service;

import org.example.impulseback.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final Map<String, String> IMAGE_TYPES = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png"
    );

    private final Path uploadDirectory;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public String storeImage(MultipartFile file, String category) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Image file is required");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("Image must be 5 MB or smaller");
        }

        String contentType = file.getContentType();
        String extension = contentType == null ? null : IMAGE_TYPES.get(contentType.toLowerCase(Locale.ROOT));
        if (extension == null) {
            throw new BadRequestException("Only JPEG and PNG images are supported");
        }

        try (InputStream input = file.getInputStream(); ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {
            if (imageInput == null) {
                throw new BadRequestException("Uploaded file is not a valid image");
            }
            var readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw new BadRequestException("Uploaded file is not a valid image");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                String detectedFormat = reader.getFormatName().toLowerCase(Locale.ROOT);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                boolean typeMatches = extension.equals("jpg")
                        ? detectedFormat.equals("jpeg") || detectedFormat.equals("jpg")
                        : detectedFormat.equals("png");
                if (!typeMatches || width <= 0 || height <= 0 || width > 10000 || height > 10000 || (long) width * height > 40_000_000) {
                    throw new BadRequestException("Image format or dimensions are not supported");
                }
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new BadRequestException("Could not read uploaded image");
        }

        String fileName = UUID.randomUUID() + "." + extension;
        Path destination = uploadDirectory.resolve(category).resolve(fileName).normalize();
        if (!destination.startsWith(uploadDirectory)) {
            throw new BadRequestException("Invalid upload path");
        }

        try {
            Files.createDirectories(destination.getParent());
            file.transferTo(destination);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not store uploaded image", exception);
        }

        return "/uploads/" + category + "/" + fileName;
    }
}
