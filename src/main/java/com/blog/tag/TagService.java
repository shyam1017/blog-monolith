package com.blog.tag;

import com.blog.tag.dto.CreateTagRequest;
import com.blog.tag.dto.TagDTO;

import java.util.List;

// MIGRATION NOTE: On migration, replace TagServiceImpl with a Feign client
// that calls tag-service REST endpoints. Interface contract stays identical.
// PostServiceImpl currently calls TagRepository directly — after migration
// it must call this interface (which maps to tag-service via Feign).
public interface TagService {
    TagDTO createTag(CreateTagRequest request);
    TagDTO getTagById(Long id);
    TagDTO getTagBySlug(String slug);
    List<TagDTO> getAllTags();
    void deleteTag(Long id);
}
