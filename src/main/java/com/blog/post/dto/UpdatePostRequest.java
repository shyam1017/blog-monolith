package com.blog.post.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
public class UpdatePostRequest {

    @Size(max = 200)
    private String title;

    private String content;

    @Size(max = 500)
    private String summary;

    private Set<Long> tagIds;
}
