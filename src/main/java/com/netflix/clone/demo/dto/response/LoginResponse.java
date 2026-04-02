package com.netflix.clone.demo.dto.response;

import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class LoginResponse {

     private String token;
     private String fullName;
     private String email;
     private String role;
}
