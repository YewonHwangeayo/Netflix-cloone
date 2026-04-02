package com.netflix.clone.demo.config;

import com.netflix.clone.demo.entity.Category;
import com.netflix.clone.demo.entity.User;
import com.netflix.clone.demo.entity.Video;
import com.netflix.clone.demo.entity.WatchList;
import com.netflix.clone.demo.repository.CategoryRepository;
import com.netflix.clone.demo.repository.UserRepository;
import com.netflix.clone.demo.repository.VideoRepository;
import com.netflix.clone.demo.repository.WatchListRepository;
import com.netflix.clone.demo.enums.Role;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final VideoRepository videoRepository;
    private final WatchListRepository watchListRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 데모용 기본 계정 생성 (이미 있으면 스킵)
        User demoUser = userRepository.findByEmail("demo@netflixclone.local").orElseGet(() -> {
            User u = new User();
            u.setEmail("demo@netflixclone.local");
            u.setPassword(passwordEncoder.encode("demo1234"));
            u.setFullName("Demo User");
            u.setRole(Role.USER);
            u.setActive(true);
            return userRepository.save(u);
        });

        // Swagger에서 ADMIN 전용 API(영상 등록/수정/삭제) 테스트용 계정
        userRepository.findByEmail("admin@netflixclone.local").orElseGet(() -> {
            User u = new User();
            u.setEmail("admin@netflixclone.local");
            u.setPassword(passwordEncoder.encode("admin1234"));
            u.setFullName("Admin User");
            u.setRole(Role.ADMIN);
            u.setActive(true);
            return userRepository.save(u);
        });

        // videos가 비어있으면 샘플 데이터를 넣습니다.
        if (videoRepository.count() == 0) {
            Category kDrama = categoryRepository.findByName("K-Drama").orElseGet(() -> {
                Category c = new Category();
                c.setName("K-Drama");
                return categoryRepository.save(c);
            });

            Category action = categoryRepository.findByName("Action").orElseGet(() -> {
                Category c = new Category();
                c.setName("Action");
                return categoryRepository.save(c);
            });

            Category comedy = categoryRepository.findByName("Comedy").orElseGet(() -> {
                Category c = new Category();
                c.setName("Comedy");
                return categoryRepository.save(c);
            });

            Video v1 = new Video();
            v1.setTitle("Kingdom");
            v1.setDescription("조선의 세상을 뒤흔드는 이야기");
            v1.setYear(2019);
            v1.setRating("TV-MA");
            v1.setDuration(58);
            v1.setPublished(true);
            v1.setCategories(Set.of(kDrama, action));

            Video v2 = new Video();
            v2.setTitle("Crash Landing on You");
            v2.setDescription("우연과 운명이 만드는 로맨스");
            v2.setYear(2020);
            v2.setRating("TV-14");
            v2.setDuration(60);
            v2.setPublished(true);
            v2.setCategories(Set.of(kDrama, comedy));

            Video v3 = new Video();
            v3.setTitle("The Great Show");
            v3.setDescription("장르의 재미를 담은 쇼");
            v3.setYear(2021);
            v3.setRating("TV-16");
            v3.setDuration(45);
            v3.setPublished(false);
            v3.setCategories(Set.of(action));

            Video v4 = new Video();
            v4.setTitle("Funny Moments");
            v4.setDescription("웃음이 멈추지 않는 시간");
            v4.setYear(2022);
            v4.setRating("TV-PG");
            v4.setDuration(30);
            v4.setPublished(true);
            v4.setCategories(Set.of(comedy));

            videoRepository.save(v1);
            videoRepository.save(v2);
            videoRepository.save(v3);
            videoRepository.save(v4);
        }

        seedWatchListIfNeeded(demoUser);
    }

    private void seedWatchListIfNeeded(User demoUser) {
        if (demoUser == null || videoRepository.count() == 0) {
            return;
        }

        if (watchListRepository.count() > 0) {
            return;
        }

        Video firstVideo = videoRepository.findAll().get(0);

        WatchList wl = new WatchList();
        wl.setUser(demoUser);
        wl.setVideo(firstVideo);
        watchListRepository.save(wl);
    }
}

