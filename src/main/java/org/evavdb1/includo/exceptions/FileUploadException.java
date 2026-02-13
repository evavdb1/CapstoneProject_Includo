package org.evavdb1.includo.exceptions;

/**
 * Exception thrown when file upload fails
 * HTTP Status: 413 PAYLOAD TOO LARGE or 415 UNSUPPORTED MEDIA TYPE
 */

public class FileUploadException extends RuntimeException {

    private String fileName;
    private String reason;
    private Long fileSize;

    public FileUploadException(String message) {
        super(message);
    }

    public FileUploadException(String fileName, String reason) {
        super(String.format("File upload failed for '%s': %s", fileName, reason));
        this.fileName = fileName;
        this.reason = reason;
    }

    public FileUploadException(String fileName, Long fileSize, Long maxSize) {
        super(String.format("File '%s' too large: %d bytes (max: %d bytes)",
                fileName, fileSize, maxSize));
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.reason = "File too large";
    }

    public String getFileName() {        return fileName;    }
    public String getReason() {        return reason;    }
    public Long getFileSize() {        return fileSize;    }
}