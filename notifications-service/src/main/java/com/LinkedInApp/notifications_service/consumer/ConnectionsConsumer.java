package com.LinkedInApp.notifications_service.consumer;

import com.LinkedInApp.notifications_service.entity.Notification;
import com.LinkedInApp.notifications_service.event.AcceptConnectionRequestEvent;
import com.LinkedInApp.notifications_service.event.SendConnectionRequestEvent;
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
public class ConnectionsConsumer {

    private final NotificationService notificationService;

    @KafkaListener( topics = "send_connection_request_topic", properties = {"spring.json.value.default.type=com.LinkedInApp.notifications_service.event.SendConnectionRequestEvent"})
    public void handleSendConnectionRequest(SendConnectionRequestEvent sendConnectionRequestEvent){

        String message = String.format("User with ID: %d has sent a connection request to user with ID: %d",
                sendConnectionRequestEvent.getSenderId(), sendConnectionRequestEvent.getReceiverId());

        Notification notification = Notification.builder()
                .message(message)
                .userId(sendConnectionRequestEvent.getReceiverId())
                .build();
        notificationService.addNotification(notification);
    }

    @KafkaListener( topics = "accept_connection_request_topic", properties = {"spring.json.value.default.type=com.LinkedInApp.notifications_service.event.AcceptConnectionRequestEvent"})
    public void handleAcceptConnectionRequest(AcceptConnectionRequestEvent acceptConnectionRequestEvent){

        String message = String.format("User with ID: %d has accepted a connection request from user with ID: %d.",
                acceptConnectionRequestEvent.getReceiverId(), acceptConnectionRequestEvent.getSenderId());

        Notification notification = Notification.builder()
                .message(message)
                .userId(acceptConnectionRequestEvent.getSenderId())
                .build();
        notificationService.addNotification(notification);

    }
}
