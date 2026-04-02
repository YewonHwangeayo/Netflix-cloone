package com.netflix.clone.demo.dto.response;

import java.util.List;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResponse<T> {
     private List<T> content;
     private Long totalElements;
     private Integer totalPages;
     private Integer size;
     private Integer number;
     
}
