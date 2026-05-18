package com.toltect.hotelplatform.housekeeping.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ChecklistItemEmbeddable {

    @Column(length = 50) private String code;
    @Column(length = 200) private String description;
    private boolean passed;
    @Column(length = 500) private String note;

    public ChecklistItemEmbeddable() {}

    public ChecklistItemEmbeddable(String code, String description, boolean passed, String note) {
        this.code = code; this.description = description;
        this.passed = passed; this.note = note;
    }

    public String getCode() { return code; } public void setCode(String code) { this.code = code; }
    public String getDescription() { return description; } public void setDescription(String d) { this.description = d; }
    public boolean isPassed() { return passed; } public void setPassed(boolean passed) { this.passed = passed; }
    public String getNote() { return note; } public void setNote(String note) { this.note = note; }
}
