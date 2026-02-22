package org.evavdb1.includo.dto.response;

public class GoalsImportStatusResponse {
    private boolean imported;
    private String importDate;
    private String importedBy;

    public GoalsImportStatusResponse() {}

    public GoalsImportStatusResponse(boolean imported, String importDate, String importedBy) {
        this.imported = imported;
        this.importDate = importDate;
        this.importedBy = importedBy;
    }

    public boolean isImported() {        return imported;    }
    public void setImported(boolean imported) {        this.imported = imported;    }
    public String getImportDate() {        return importDate;    }
    public void setImportDate(String importDate) {        this.importDate = importDate;    }
    public String getImportedBy() {        return importedBy;    }
    public void setImportedBy(String importedBy) {        this.importedBy = importedBy;    }
}