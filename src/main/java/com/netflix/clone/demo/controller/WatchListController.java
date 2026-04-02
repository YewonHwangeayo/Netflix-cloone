package com.netflix.clone.demo.controller;

import com.netflix.clone.demo.dto.response.MessageResponse;
import com.netflix.clone.demo.dto.response.PageResponse;
import com.netflix.clone.demo.dto.response.VIdeoResponse;
import com.netflix.clone.demo.service.WatchListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/watchlist")
@RequiredArgsConstructor
@Tag(name = "WatchList", description = "내 시청목록")
public class WatchListController {

    private final WatchListService watchListService;

    @Operation(summary = "시청목록에 추가")
    @PostMapping("/{videoId}")
    public ResponseEntity<MessageResponse> add(@PathVariable Long videoId) {
        watchListService.addToWatchList(videoId);
        return ResponseEntity.ok(new MessageResponse("added"));
    }

    @Operation(summary = "시청목록에서 제거")
    @DeleteMapping("/{videoId}")
    public ResponseEntity<MessageResponse> remove(@PathVariable Long videoId) {
        watchListService.removeFromWatchList(videoId);
        return ResponseEntity.ok(new MessageResponse("removed"));
    }

    @Operation(summary = "내 시청목록 조회")
    @GetMapping
    public ResponseEntity<PageResponse<VIdeoResponse>> myWatchList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ResponseEntity.ok(watchListService.getMyWatchList(page, size));
    }
}

