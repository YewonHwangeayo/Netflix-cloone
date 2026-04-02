package com.netflix.clone.demo.service;

import com.netflix.clone.demo.dto.response.PageResponse;
import com.netflix.clone.demo.dto.response.VIdeoResponse;
import com.netflix.clone.demo.entity.Category;
import com.netflix.clone.demo.entity.User;
import com.netflix.clone.demo.entity.Video;
import com.netflix.clone.demo.entity.WatchList;
import com.netflix.clone.demo.repository.UserRepository;
import com.netflix.clone.demo.repository.VideoRepository;
import com.netflix.clone.demo.repository.WatchListRepository;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WatchListService {

    private final WatchListRepository watchListRepository;
    private final VideoRepository videoRepository;
    private final UserRepository userRepository;

    public void addToWatchList(Long videoId) {
        User user = getCurrentUser();
        Video video = videoRepository.findById(videoId).orElseThrow(() -> new IllegalArgumentException("Video not found"));

        watchListRepository.findByUserAndVideo(user, video)
                .ifPresent(existing -> {
                    // already exists -> no-op
                });
        if (watchListRepository.findByUserAndVideo(user, video).isPresent()) {
            return;
        }

        WatchList wl = new WatchList();
        wl.setUser(user);
        wl.setVideo(video);
        watchListRepository.save(wl);
    }

    public void removeFromWatchList(Long videoId) {
        User user = getCurrentUser();
        Video video = videoRepository.findById(videoId).orElseThrow(() -> new IllegalArgumentException("Video not found"));

        WatchList existing = watchListRepository.findByUserAndVideo(user, video)
                .orElseThrow(() -> new IllegalArgumentException("Not in watch list"));
        watchListRepository.delete(existing);
    }

    public PageResponse<VIdeoResponse> getMyWatchList(int page, int size) {
        User user = getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<WatchList> watchListPage = watchListRepository.findAllByUser(user, pageable);

        List<VIdeoResponse> content = watchListPage.getContent().stream()
                .map(wl -> toVideoResponse(wl.getVideo(), true))
                .toList();

        PageResponse<VIdeoResponse> res = new PageResponse<>();
        res.setContent(content);
        res.setTotalElements(watchListPage.getTotalElements());
        res.setTotalPages(watchListPage.getTotalPages());
        res.setSize(watchListPage.getSize());
        res.setNumber(watchListPage.getNumber());
        return res;
    }

    private VIdeoResponse toVideoResponse(Video v, boolean isInWatchList) {
        List<String> categories = v.getCategories() == null ? Collections.emptyList() :
                v.getCategories().stream().map(Category::getName).toList();

        VIdeoResponse res = new VIdeoResponse();
        res.setId(v.getId());
        res.setTitle(v.getTitle());
        res.setDescription(v.getDescription());
        res.setYear(v.getYear());
        res.setRating(v.getRating());
        res.setDuration(v.getDuration());
        res.setSrc(v.getSrc());
        res.setPoster(v.getPoster());
        res.setPublished(v.isPublished());
        res.setCategories(categories);
        res.setCreatedAt(v.getCreatedAt());
        res.setUpdatedAt(v.getUpdatedAt());
        res.setIsInWatchList(isInWatchList);
        return res;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        if (email == null || email.isEmpty()) {
            throw new IllegalStateException("No authenticated user");
        }
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }
}

