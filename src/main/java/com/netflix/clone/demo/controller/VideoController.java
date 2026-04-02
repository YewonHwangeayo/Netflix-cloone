package com.netflix.clone.demo.controller;

import com.netflix.clone.demo.dto.request.VideoRequest;
import com.netflix.clone.demo.dto.response.MessageResponse;
import com.netflix.clone.demo.dto.response.PageResponse;
import com.netflix.clone.demo.dto.response.VIdeoResponse;
import com.netflix.clone.demo.dto.response.VIdeoStatsResponse;
import com.netflix.clone.demo.service.VideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
@Tag(name = "Videos", description = "영상 목록/등록/통계 및 관리")
public class VideoController {

    private final VideoService videoService;

    @Operation(summary = "영상 목록 조회")
    @GetMapping
    public ResponseEntity<PageResponse<VIdeoResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) Boolean published,
            @RequestParam(required = false) String category
    ) {
        return ResponseEntity.ok(videoService.list(page, size, published, category));
    }

    @Operation(summary = "영상 검색")
    @GetMapping("/search")
    public ResponseEntity<PageResponse<VIdeoResponse>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ResponseEntity.ok(videoService.search(keyword, page, size));
    }

    @Operation(summary = "영상 통계")
    @GetMapping("/stats")
    public ResponseEntity<VIdeoStatsResponse> stats() {
        return ResponseEntity.ok(videoService.stats());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "영상 등록 (ADMIN)")
    @PostMapping
    public ResponseEntity<VIdeoResponse> create(@Valid @RequestBody VideoRequest request) {
        VIdeoResponse created = videoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "영상 수정 (ADMIN)")
    @PutMapping("/{id}")
    public ResponseEntity<VIdeoResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody VideoRequest request
    ) {
        return ResponseEntity.ok(videoService.update(id, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "영상 삭제 (ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        videoService.delete(id);
        return ResponseEntity.ok(new MessageResponse("deleted"));
    }
}

