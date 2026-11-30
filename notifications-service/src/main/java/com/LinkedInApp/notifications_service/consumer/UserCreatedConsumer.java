package com.LinkedInApp.notifications_service.consumer;


import com.LinkedInApp.notifications_service.entity.Notification;
import com.LinkedInApp.notifications_service.event.UserCreatedEvent;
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
public class UserCreatedConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "user_created_topic", properties = {"spring.json.value.default.type=com.LinkedInApp.notifications_service.event.UserCreatedEvent"})
    public void handleUserCreated(UserCreatedEvent userCreatedEvent) {
        log.info("Received userCreated event: {}", userCreatedEvent);

        String message = String.format("User with name: %s created with ID: %d.",  userCreatedEvent.getName(), userCreatedEvent.getUserId());

        Notification notification = Notification.builder()
                .message(message)
                .userId(userCreatedEvent.getUserId())
                .build();

        notificationService.addNotification(notification);
    }



}
