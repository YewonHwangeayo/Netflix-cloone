package com.netflix.clone.demo.dto.response;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
     private Long id;
     private String email;
     private String fullName;
     private String role;
     private String active;
     private LocalDateTime createdAt;
     private LocalDateTime updatedAt;
}
