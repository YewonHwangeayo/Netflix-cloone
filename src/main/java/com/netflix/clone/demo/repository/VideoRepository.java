package com.netflix.clone.demo.repository;

import com.netflix.clone.demo.entity.Video;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VideoRepository extends JpaRepository<Video, Long> {

    Optional<Video> findByTitle(String title);

    boolean existsByTitle(String title);

    Page<Video> findByPublished(boolean published, Pageable pageable);

    Page<Video> findDistinctByCategories_Name(String name, Pageable pageable);

    Page<Video> findDistinctByPublishedAndCategories_Name(boolean published, String name, Pageable pageable);

    Page<Video> findByPublishedTrueAndTitleContainingIgnoreCase(String title, Pageable pageable);

    long countByPublished(boolean published);

    @Query("select coalesce(sum(v.duration),0) from Video v")
    long sumDuration();
}

