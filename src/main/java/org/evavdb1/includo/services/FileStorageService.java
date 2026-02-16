package org.evavdb1.includo.services;

import org.evavdb1.includo.exceptions.FileUploadException;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.UUID;

/**
 * File Storage Service
 * Handles uploading, downloading, and deleting IAC documents
 */

@Service
public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    @Value("${file.upload-dir:src/uploaded_iac_documents}")
    private String uploadDir;

    private Path fileStorageLocation;

    @PostConstruct
    public void init() {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
            logger.info("File storage directory created at: {}", this.fileStorageLocation);
        } catch (IOException e) {
            throw new FileUploadException("Could not create upload directory");
        }
    }

    /**
     * Store file and return the file path
     *
     * @param file Uploaded file
     * @param childId Child ID for organizing files
     * @return Stored file path
     */
    public String storeFile(MultipartFile file, String childId) {
        validateFile(file);

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());

        try {
            if (originalFilename.contains("..")) {
                throw new FileUploadException("Filename contains invalid path sequence: " + originalFilename);
            }

            String fileExtension = getFileExtension(originalFilename);
            String uniqueFilename = generateUniqueFilename(childId, fileExtension);

            Path childDirectory = this.fileStorageLocation.resolve(childId);
            Files.createDirectories(childDirectory);

            Path targetLocation = childDirectory.resolve(uniqueFilename);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }

            logger.info("File stored successfully: {}", targetLocation);

            return childId + "/" + uniqueFilename;

        } catch (IOException e) {
            throw new FileUploadException("Could not store file " + originalFilename);
        }
    }

    /**
     * Load file as Resource
     *
     * @param filePath File path (relative)
     * @return File as Resource
     */
    public Resource loadFileAsResource(String filePath) {
        try {
            Path file = this.fileStorageLocation.resolve(filePath).normalize();
            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("File not found: " + filePath);
            }
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Child", "file", filePath);
        }
    }

    /**
     * Delete file
     *
     * @param filePath File path (relative)
     */
    public void deleteFile(String filePath) {
        try {
            Path file = this.fileStorageLocation.resolve(filePath).normalize();

            if (Files.exists(file)) {
                Files.delete(file);
                logger.info("File deleted successfully: {}", file);

                Path parentDir = file.getParent();
                if (Files.isDirectory(parentDir) && isDirectoryEmpty(parentDir)) {
                    Files.delete(parentDir);
                    logger.info("Empty directory deleted: {}", parentDir);
                }
            }
        } catch (IOException e) {
            logger.error("Could not delete file: {}", filePath, e);
            throw new FileUploadException("Could not delete file: " + filePath);
        }
    }

    /**
     * Check if file exists
     *
     * @param filePath File path (relative)
     * @return true if file exists
     */
    public boolean fileExists(String filePath) {
        try {
            Path file = this.fileStorageLocation.resolve(filePath).normalize();
            return Files.exists(file);
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * Get file size
     *
     * @param filePath File path (relative)
     * @return File size in bytes
     */
    public long getFileSize(String filePath) {
        try {
            Path file = this.fileStorageLocation.resolve(filePath).normalize();
            return Files.size(file);
        } catch (IOException ex) {
            return 0;
        }
    }

    /**
     * Validate uploaded file
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileUploadException("Cannot upload empty file");
        }

        long maxSize = 10 * 1024 * 1024; // 10MB
        if (file.getSize() > maxSize) {
            throw new FileUploadException("File size exceeds maximum limit of 10MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.equals("application/pdf")) {
            throw new FileUploadException("Only PDF files are allowed");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || filename.trim().isEmpty()) {
            throw new FileUploadException("Invalid filename");
        }
    }

    /**
     * Generate unique filename
     */
    private String generateUniqueFilename(String childId, String extension) {
        String date = LocalDate.now().toString();
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return String.format("IAC_%s_%s_%s%s", childId, date, uuid, extension);
    }

    /**
     * Get file extension
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return filename.substring(lastDotIndex);
        }
        return "";
    }

    /**
     * Check if directory is empty
     */
    private boolean isDirectoryEmpty(Path directory) throws IOException {
        try (var entries = Files.list(directory)) {
            return !entries.findFirst().isPresent();
        }
    }

    /**
     * Get file storage location (for testing/debugging)
     */
    public Path getFileStorageLocation() {
        return fileStorageLocation;
    }
}