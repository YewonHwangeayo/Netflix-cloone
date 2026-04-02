package com.netflix.clone.demo.dto.request;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

@Data
public class VideoRequest {

     @NotBlank(message="Title is required")
     private String title;
     
     @Size(max=4000, message="Description must be less than 4000 characters")
     private String description;

     private Integer year;
     private String rating;
     private Integer duration;
     private String src;
     private String poster;
     private boolean published;
     private List<String> categories;

}
