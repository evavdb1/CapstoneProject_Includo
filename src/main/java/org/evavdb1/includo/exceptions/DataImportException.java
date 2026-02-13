package org.evavdb1.includo.exceptions;

/**
 * Exception thrown when data import fails
 * HTTP Status: 500 INTERNAL SERVER ERROR
 */

public class DataImportException extends RuntimeException {

    private String fileName;
    private int rowNumber;
    private String details;

    public DataImportException(String message) {
        super(message);
    }

    public DataImportException(String fileName, String message) {
        super(String.format("Import failed for '%s': %s", fileName, message));
        this.fileName = fileName;
    }

    public DataImportException(String fileName, int rowNumber, String details) {
        super(String.format("Import failed for '%s' at row %d: %s", fileName, rowNumber, details));
        this.fileName = fileName;
        this.rowNumber = rowNumber;
        this.details = details;
    }

    public String getFileName() {        return fileName;    }
    public int getRowNumber() {        return rowNumber;    }
    public String getDetails() {        return details;    }
}