package com.blog.tag;

import com.blog.common.exception.ResourceNotFoundException;
import com.blog.tag.dto.CreateTagRequest;
import com.blog.tag.dto.TagDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    @Override
    @Transactional
    public TagDTO createTag(CreateTagRequest request) {
        if (tagRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Tag already exists: " + request.getName());
        }
        if (tagRepository.existsBySlug(request.getSlug())) {
            throw new IllegalArgumentException("Slug already taken: " + request.getSlug());
        }
        Tag tag = Tag.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .build();
        return toDTO(tagRepository.save(tag));
    }

    @Override
    public TagDTO getTagById(Long id) {
        return toDTO(tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", id)));
    }

    @Override
    public TagDTO getTagBySlug(String slug) {
        return toDTO(tagRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found with slug: " + slug)));
    }

    @Override
    public List<TagDTO> getAllTags() {
        return tagRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteTag(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", id));
        tagRepository.delete(tag);
    }

    private TagDTO toDTO(Tag tag) {
        return new TagDTO(tag.getId(), tag.getName(), tag.getSlug(), tag.getCreatedAt());
    }
}
