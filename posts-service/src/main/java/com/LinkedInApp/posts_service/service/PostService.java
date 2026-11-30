package com.LinkedInApp.posts_service.service;

import com.LinkedInApp.posts_service.client.UploaderServiceClient;
import com.LinkedInApp.posts_service.dto.PersonDTO;
import com.LinkedInApp.posts_service.auth.AuthContextHolder;
import com.LinkedInApp.posts_service.client.ConnectionsServiceClient;
import com.LinkedInApp.posts_service.dto.PostCreateRequestDTO;
import com.LinkedInApp.posts_service.dto.PostDTO;
import com.LinkedInApp.posts_service.entity.Post;
import com.LinkedInApp.posts_service.event.PostCreated;
import com.LinkedInApp.posts_service.event.PostLiked;
import com.LinkedInApp.posts_service.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final ModelMapper modelMapper;
    private final ConnectionsServiceClient connectionsServiceClient;

    private final KafkaTemplate<Long, PostCreated> postCreatedKafkaTemplate;

    private final UploaderServiceClient uploaderServiceClient;


    public PostDTO createPost(PostCreateRequestDTO postCreateRequestDTO, MultipartFile file){

        Long userId= AuthContextHolder.getCurrentUserId();

        log.info("Creating post for user with ID: "+userId);

        ResponseEntity<String> fileUrl=uploaderServiceClient.uploadFile(file);

        Post post= modelMapper.map(postCreateRequestDTO, Post.class);
        post.setUserId(userId);

        post.setFileUrl(fileUrl.getBody());

        post= postRepository.save(post);

        ///Kafka notification messaging part

        PostCreated postCreated= PostCreated.builder()
                                            .postId(post.getId())
                                            .ownerId(userId)
                                            .userId(post.getUserId())
                                            .content(post.getContent())
                                            .build();

        List<PersonDTO> personDTOList=connectionsServiceClient.getFirstDegreeConnections(userId);

        for( PersonDTO personDTO:personDTOList){
            postCreatedKafkaTemplate.send("post_created_topic", post.getUserId(), postCreated);
        }

        ////

        return modelMapper.map(post, PostDTO.class );

    }

    public List<PostDTO> getAllPostsOfUser(Long userId) {
        log.info("Getting all post for user with ID: "+userId);

        List<Post> posts= postRepository.findByUserId(userId); //.orElseThrow("Post not found with user ID: "userId);

        return posts.stream().map(post-> modelMapper.map(post, PostDTO.class)).collect(Collectors.toList());


    }

    public PostDTO getPostById(Long postId) {

        log.info("Getting post with ID: "+postId);

        Long userId= AuthContextHolder.getCurrentUserId();

        List<PersonDTO> personDTOList=connectionsServiceClient.getFirstDegreeConnections(userId);

        log.info(personDTOList.toString());

        Post post= postRepository.findById(postId).orElseThrow(()->new RuntimeException("Post not found with ID: "+ postId));

        return modelMapper.map(post, PostDTO.class);
    }

    public PostDTO updatePost(Long postId, PostCreateRequestDTO postCreateRequestDTO, long userId) throws BadRequestException {

        log.info("Updating post with ID: "+postId);

        Post post= postRepository.findById(postId).orElseThrow(()->new RuntimeException("Post not found with ID: "+ postId));

        if(!post.getUserId().equals(userId)){ throw new BadRequestException("Action unautorized for user with ID: "+ userId); }

        modelMapper.map(postCreateRequestDTO, post);
        post.setUserId(userId);
        Post updatedPost= postRepository.save(post);

       return modelMapper.map(updatedPost, PostDTO.class);

    }

    public void deletePost(Long postId, long userId) throws BadRequestException {

        log.info("Deleting post with ID: "+postId);

        Post post= postRepository.findById(postId).orElseThrow(()->new RuntimeException("Post not found with ID: "+ postId));

        if(!post.getUserId().equals(userId)){ throw new BadRequestException("Action unautorized for user with ID: "+ userId);}

        postRepository.deleteById(postId);


    }
}
