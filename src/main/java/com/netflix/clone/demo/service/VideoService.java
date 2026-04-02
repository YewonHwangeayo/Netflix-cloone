package com.netflix.clone.demo.service;

import com.netflix.clone.demo.dto.request.VideoRequest;
import com.netflix.clone.demo.dto.response.PageResponse;
import com.netflix.clone.demo.dto.response.VIdeoStatsResponse;
import com.netflix.clone.demo.dto.response.VIdeoResponse;
import com.netflix.clone.demo.entity.Category;
import com.netflix.clone.demo.entity.User;
import com.netflix.clone.demo.entity.Video;
import com.netflix.clone.demo.repository.CategoryRepository;
import com.netflix.clone.demo.repository.UserRepository;
import com.netflix.clone.demo.repository.VideoRepository;
import com.netflix.clone.demo.repository.WatchListRepository;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;
    private final CategoryRepository categoryRepository;
    private final WatchListRepository watchListRepository;
    private final UserRepository userRepository;

    public VIdeoResponse create(VideoRequest req) {
        User user = getCurrentUser(); // for isInWatchList
        Video video = new Video();
        applyVideoFields(video, req);
        Video saved = videoRepository.save(video);
        boolean isInWatchList = watchListRepository.findByUserAndVideo(user, saved).isPresent();
        return toResponse(saved, isInWatchList);
    }

    public VIdeoResponse update(Long id, VideoRequest req) {
        User user = getCurrentUser();
        Video existing = videoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Video not found"));
        applyVideoFields(existing, req);
        Video saved = videoRepository.save(existing);
        boolean isInWatchList = watchListRepository.findByUserAndVideo(user, saved).isPresent();
        return toResponse(saved, isInWatchList);
    }

    public void delete(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new IllegalArgumentException("Video not found");
        }
        videoRepository.deleteById(id);
    }

    public PageResponse<VIdeoResponse> list(int page, int size, Boolean published, String categoryName) {
        User user = getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));

        Page<Video> videoPage;
        if (categoryName != null && published != null) {
            videoPage = videoRepository.findDistinctByPublishedAndCategories_Name(published, categoryName, pageable);
        } else if (categoryName != null) {
            videoPage = videoRepository.findDistinctByCategories_Name(categoryName, pageable);
        } else if (published != null) {
            videoPage = videoRepository.findByPublished(published, pageable);
        } else {
            videoPage = videoRepository.findAll(pageable);
        }

        List<VIdeoResponse> content = videoPage.getContent().stream()
                .map(v -> toResponse(v, watchListRepository.findByUserAndVideo(user, v).isPresent()))
                .toList();

        PageResponse<VIdeoResponse> res = new PageResponse<>();
        res.setContent(content);
        res.setTotalElements(videoPage.getTotalElements());
        res.setTotalPages(videoPage.getTotalPages());
        res.setSize(videoPage.getSize());
        res.setNumber(videoPage.getNumber());
        return res;
    }

    public PageResponse<VIdeoResponse> search(String keyword, int page, int size) {
        User user = getCurrentUser();
        String normalized = keyword == null ? "" : keyword.trim();
        // 검색어가 너무 짧으면(요청 조건: 4글자 이상) 결과를 제공하지 않습니다.
        if (normalized.length() < 4) {
            PageResponse<VIdeoResponse> empty = new PageResponse<>();
            empty.setContent(Collections.emptyList());
            empty.setTotalElements(0L);
            empty.setTotalPages(0);
            empty.setSize(size);
            empty.setNumber(page);
            return empty;
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Video> videoPage = videoRepository.findByPublishedTrueAndTitleContainingIgnoreCase(normalized, pageable);

        List<VIdeoResponse> content = videoPage.getContent().stream()
                .map(v -> toResponse(v, watchListRepository.findByUserAndVideo(user, v).isPresent()))
                .toList();

        PageResponse<VIdeoResponse> res = new PageResponse<>();
        res.setContent(content);
        res.setTotalElements(videoPage.getTotalElements());
        res.setTotalPages(videoPage.getTotalPages());
        res.setSize(videoPage.getSize());
        res.setNumber(videoPage.getNumber());
        return res;
    }

    public VIdeoStatsResponse stats() {
        long totalVideos = videoRepository.count();
        long publishedVideos = videoRepository.countByPublished(true);
        long totalDuration = videoRepository.sumDuration();
        return new VIdeoStatsResponse(totalVideos, publishedVideos, totalDuration);
    }

    private void applyVideoFields(Video video, VideoRequest req) {
        video.setTitle(req.getTitle());
        video.setDescription(req.getDescription());
        video.setYear(req.getYear());
        video.setRating(req.getRating());
        video.setDuration(req.getDuration());
        video.setSrc(req.getSrc());
        video.setPoster(req.getPoster());
        video.setPublished(req.isPublished());

        Set<Category> categories = new HashSet<>();
        if (req.getCategories() != null) {
            for (String name : req.getCategories()) {
                if (name == null || name.trim().isEmpty()) {
                    continue;
                }
                String normalized = name.trim();
                Category cat = categoryRepository.findByName(normalized)
                        .orElseGet(() -> categoryRepository.save(newCategory(normalized)));
                categories.add(cat);
            }
        }
        video.setCategories(categories);
    }

    private Category newCategory(String name) {
        Category c = new Category();
        c.setName(name);
        return c;
    }

    private VIdeoResponse toResponse(Video v, boolean isInWatchList) {
        List<String> categoryNames = v.getCategories() == null ? Collections.emptyList() :
                v.getCategories().stream().map(Category::getName).filter(Objects::nonNull).toList();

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
        res.setCategories(categoryNames);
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

