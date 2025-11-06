package com.bivgroup.controller;

import com.bivgroup.model.dto.ApiResponse;
import com.bivgroup.model.dto.FeedbackDto;
import com.bivgroup.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {
    private final FeedbackService service;

    @PostMapping
    public ApiResponse<Long> create(@Valid @RequestBody FeedbackDto dto) {
        return ApiResponse.success(service.create(dto), "Created");
    }

    @GetMapping
    public ApiResponse<List<FeedbackDto>> findAll() {
        return ApiResponse.success(service.findAll(), "Found");
    }

    @GetMapping("/page")
    public ApiResponse<Page<FeedbackDto>> getFeedbacksPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sort).descending());
        return ApiResponse.success(service.findPage(pageable), "Found");
    }

    @GetMapping("/{id}")
    public ApiResponse<FeedbackDto> findById(@PathVariable Long id) {
        return ApiResponse.success(service.findById(id), "Found");
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        service.updateStatus(id, body.get("status"));
        return ApiResponse.success(null, "Updated");
    }
}