package com.netflix.clone.demo.repository;

import com.netflix.clone.demo.entity.WatchList;
import com.netflix.clone.demo.entity.Video;
import com.netflix.clone.demo.entity.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WatchListRepository extends JpaRepository<WatchList, Long> {

    Optional<WatchList> findByUserAndVideo(User user, Video video);

    Page<WatchList> findAllByUser(User user, Pageable pageable);
}

