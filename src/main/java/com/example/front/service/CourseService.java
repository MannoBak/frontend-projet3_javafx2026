package com.example.front.service;

import com.example.front.api.ApiClient;
import com.example.front.dto.CourseDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

public class CourseService {
    private final ApiClient api = new ApiClient();

    public List<CourseDto> getAll() throws Exception {
        String raw = api.getRaw("/courses");
        return api.mapper().readValue(raw, new TypeReference<List<CourseDto>>() {});
    }

    public CourseDto create(CourseDto dto) throws Exception {
        return api.post("/courses", dto, CourseDto.class);
    }

    public CourseDto update(Long id, CourseDto dto) throws Exception {
        return api.put("/courses/" + id, dto, CourseDto.class);
    }

    public void delete(Long id) throws Exception {
        api.delete("/courses/" + id);
    }


}