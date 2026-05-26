package com.blog.tag.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class TagDTO {
    private Long id;
    private String name;
    private String slug;
    private LocalDateTime createdAt;
}
