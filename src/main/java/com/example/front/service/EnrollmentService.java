package com.example.front.service;

import com.example.front.api.ApiClient;
import com.example.front.dto.EnrollmentDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;


public class EnrollmentService {
    private final ApiClient api = new ApiClient();

    public void enroll(Long studentId, Long courseId) throws Exception {
        // Ton backend attend POST /enrollments/{studentId}/{courseId}
        api.post("/enrollments/" + studentId + "/" + courseId, null, Object.class);
    }

    public List<EnrollmentDto> getAll() throws Exception {
        String raw = api.getRaw("/enrollments");
        return api.mapper().readValue(raw, new TypeReference<List<EnrollmentDto>>() {});
    }

    public void delete(Long id) throws Exception {
        api.delete("/enrollments/" + id);
    }
}