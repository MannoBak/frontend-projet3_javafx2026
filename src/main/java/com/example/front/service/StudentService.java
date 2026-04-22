package com.example.front.service;

import com.example.front.api.ApiClient;
import com.example.front.dto.StudentDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

public class StudentService {
    private final ApiClient api = new ApiClient();

    public List<StudentDto> getAll() throws Exception {
        String raw = api.getRaw("/Student");
        return api.mapper().readValue(raw, new TypeReference<List<StudentDto>>() {});
    }

    public StudentDto create(StudentDto dto) throws Exception {
        return api.post("/Student", dto, StudentDto.class);
    }

    public StudentDto update(Long id, StudentDto dto) throws Exception {
        return api.put("/Student/" + id, dto, StudentDto.class);
    }

    public void delete(Long id) throws Exception {
        api.delete("/Student/" + id);
    }
}