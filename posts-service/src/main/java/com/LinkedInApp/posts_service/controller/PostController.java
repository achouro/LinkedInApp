package com.LinkedInApp.posts_service.controller;

import com.LinkedInApp.posts_service.auth.AuthContextHolder;
import com.LinkedInApp.posts_service.dto.PostCreateRequestDTO;
import com.LinkedInApp.posts_service.dto.PostDTO;
import com.LinkedInApp.posts_service.service.PostService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/core")
public class PostController {

    private final PostService postService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
   // public ResponseEntity<PostDTO> createPost(@RequestBody PostCreateRequestDTO postCreateRequestDTO){ //},
    public ResponseEntity<PostDTO> createPost(@RequestPart("post") PostCreateRequestDTO postCreateRequestDTO,
                                              @RequestPart(value = "file", required = false) MultipartFile file){ //},

        PostDTO postDTO= postService.createPost(postCreateRequestDTO, file);

        return new ResponseEntity<>(postDTO, HttpStatus.CREATED);

    }

    @GetMapping("/users/{userId}/allPosts")
    public ResponseEntity<List<PostDTO>> getAllPosts(@PathVariable Long userId , HttpServletRequest httpServletRequest) {
        List<PostDTO> posts = postService.getAllPostsOfUser(userId);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostDTO> getPostById(@PathVariable Long postId,
                                               //@RequestHeader("X-User-Id") Long userId ,
                                               HttpServletRequest httpServletRequest) {
        Long userId= AuthContextHolder.getCurrentUserId();
        PostDTO postDTO = postService.getPostById(postId);
        return ResponseEntity.ok(postDTO);
    }

    @PutMapping("/{postId}")
    public ResponseEntity<PostDTO> updatePost(@PathVariable Long postId,
                                              @RequestBody PostCreateRequestDTO postCreateRequestDTO,
                                              HttpServletRequest httpServletRequest) throws BadRequestException {
        PostDTO postDTO = postService.updatePost(postId, postCreateRequestDTO, 1L);
        return ResponseEntity.ok(postDTO);
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable Long postId,
                                           HttpServletRequest httpServletRequest) throws BadRequestException {
        postService.deletePost(postId, 1L);
        return ResponseEntity.noContent().build();
    }



}
