package com.netflix.clone.demo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmailValidationResponse {
    private boolean valid;
    private boolean exists;
}
