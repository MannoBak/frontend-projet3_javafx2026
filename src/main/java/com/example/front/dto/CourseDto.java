package com.example.front.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)  // ✨ AJOUT : Ignore les champs inconnus comme "enrollments"
public class CourseDto {

    @JsonAlias({"Id","id"})
    private Long id;

    private String title;
    private String description;

    @JsonAlias({"credit","credits"})
    @JsonProperty("credit")   // À L'ENVOI, ça sortira "credit"
    private Integer credits;

    public CourseDto() {}

    public CourseDto(String title, String description, Integer credits) {
        this.title = title;
        this.description = description;
        this.credits = credits;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getCredits() { return credits; }
    public void setCredits(Integer credits) { this.credits = credits; }

    @Override
    public String toString() {
        return credits == null ? title : title + " (" + credits + ")";
    }
}