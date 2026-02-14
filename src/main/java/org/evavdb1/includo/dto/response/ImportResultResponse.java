package org.evavdb1.includo.dto.response;

/**
 * Import result DTO
 */
public class ImportResultResponse {

    private boolean success;
    private int totalImported;
    private int leerdoelenCount;
    private int ontwikkelingsdoelenCount;
    private String message;

    public ImportResultResponse() {
        this.success = false;
    }

    public boolean isSuccess() {        return success;    }
    public void setSuccess(boolean success) {        this.success = success;    }
    public int getTotalImported() {        return totalImported;    }
    public void setTotalImported(int totalImported) {        this.totalImported = totalImported;    }
    public int getLeerdoelenCount() {        return leerdoelenCount;    }
    public void setLeerdoelenCount(int leerdoelenCount) {        this.leerdoelenCount = leerdoelenCount;    }
    public int getOntwikkelingsdoelenCount() {        return ontwikkelingsdoelenCount;    }
    public void setOntwikkelingsdoelenCount(int ontwikkelingsdoelenCount) {        this.ontwikkelingsdoelenCount = ontwikkelingsdoelenCount;    }
    public String getMessage() {        return message;    }
    public void setMessage(String message) {        this.message = message;    }
}