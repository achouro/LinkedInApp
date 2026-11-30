package com.LinkedInApp.notifications_service.consumer;

import com.LinkedInApp.notifications_service.entity.Notification;
import com.LinkedInApp.notifications_service.event.PostCreated;
import com.LinkedInApp.notifications_service.event.PostLiked;
import com.LinkedInApp.notifications_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
@Component
public class PostsConsumer {

    private final NotificationService notificationService;


    @KafkaListener(topics="post_created_topic", properties = {"spring.json.value.default.type=com.LinkedInApp.notifications_service.event.PostCreated"})
    public void handlePostCreated(PostCreated postCreated){

        log.info("Received notification: "+ postCreated);

        String message= String.format("Your connection with ID: %d has created a new post: %s", postCreated.getOwnerId(), postCreated.getContent());

        Notification notification=Notification.builder()
                                            .message(message)
                                            .userId(postCreated.getUserId())
                                            .build();

        notificationService.addNotification(notification);

    }

    @KafkaListener(topics="post_liked_topic",         properties = {"spring.json.value.default.type=com.LinkedInApp.notifications_service.event.PostLiked"})
    public void handlePostLiked(PostLiked postLiked){

        log.info("Received notification: "+ postLiked);

        String message= String.format("Your connection with ID: %d has liked your post with ID: %s", postLiked.getOwnerId(), postLiked.getPostId());

        Notification notification=Notification.builder()
                .message(message)
                .userId(postLiked.getOwnerId())
                .build();

        notificationService.addNotification(notification);


    }

}
