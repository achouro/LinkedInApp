package com.LinkedInApp.posts_service.service;

import com.LinkedInApp.posts_service.auth.AuthContextHolder;
import com.LinkedInApp.posts_service.client.ConnectionsServiceClient;
import com.LinkedInApp.posts_service.entity.Post;
import com.LinkedInApp.posts_service.entity.PostLike;
import com.LinkedInApp.posts_service.event.PostLiked;
import com.LinkedInApp.posts_service.exception.ResourceNotFoundException;
import com.LinkedInApp.posts_service.repository.PostLikeRepository;
import com.LinkedInApp.posts_service.repository.PostRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostLikedService {

    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final ModelMapper modelMapper;
    private final ConnectionsServiceClient connectionsServiceClient;
    private final KafkaTemplate<Long, PostLiked> postLikedKafkaTemplate;

    @Transactional
    public void likePost(Long postId) throws BadRequestException {

        //Long userId=1L;
        Long userId= AuthContextHolder.getCurrentUserId();

        log.info("Liking post with ID: "+postId );

        Post post= postRepository.findById(postId).orElseThrow(()->new ResourceNotFoundException("Post not found with ID: "+ postId));

        boolean userAlreadyLiked= postLikeRepository.existsByUserIdAndPostId(userId, postId);

        if(userAlreadyLiked){throw new BadRequestException(String.format("Unauthorized: User with ID: {} already liked post with ID: {}", userId, postId));}

        PostLike postLike= new PostLike();

        postLike.setPostId(postId);
        postLike.setUserId(userId);

        postLikeRepository.save(postLike);


        ///Kafka notification messaging part

        PostLiked postLiked= PostLiked.builder()
                .postId(postId) //post.getId())
                .ownerId(post.getUserId())
                .likedByUserId(userId)
                .build();


        postLikedKafkaTemplate.send("post_liked_topic",post.getUserId(), postLiked);

        ////
    }

    @Transactional
    public void unlikePost(Long postId) throws BadRequestException {

        //Long userId=1L;
        Long userId= AuthContextHolder.getCurrentUserId();
        log.info("Unliking post with ID: "+postId );

        Post post= postRepository.findById(postId).orElseThrow(()->new ResourceNotFoundException("Post not found with ID: "+ postId));

        boolean userAlreadyLiked= postLikeRepository.existsByUserIdAndPostId(userId, postId);

        if(!userAlreadyLiked){throw new BadRequestException(String.format("Unauthorized: User with ID: {} cannot dislike post not liked with ID: {}", userId, postId));}

        postLikeRepository.deleteByUserIdAndPostId(userId, postId);
    }
}
