package com.netflix.clone.demo.dto.response;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VIdeoStatsResponse {
     private Long totalVideos;
     private Long publishedVideos;
     private Long totalDuration;
     
}
