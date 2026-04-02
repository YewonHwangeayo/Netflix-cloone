package com.netflix.clone.demo.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
public class VIdeoResponse {

     private Long id;
     private String title;
     private String description;
     private Integer year;
     private String rating;

     private Integer duration;
     private String src;
     private String poster;
     private boolean published;

     private List<String> categories;

     private LocalDateTime createdAt;
     private LocalDateTime updatedAt;

     private Boolean isInWatchList;
}
