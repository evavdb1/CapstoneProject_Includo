package org.evavdb1.includo.dto.response;

/**
 * Summary DTO for School (used in nested responses)
 */

public class SchoolSummaryDTO {

    private Long id;
    private String name;


    public SchoolSummaryDTO() {    }

    public SchoolSummaryDTO(Long id, String name) {
        this.id = id;
        this.name = name;
    }


    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public String getName() {        return name;    }
    public void setName(String name) {        this.name = name;    }
}