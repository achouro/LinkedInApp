package com.LinkedInApp.notifications_service.service;


import com.LinkedInApp.notifications_service.entity.Notification;
import com.LinkedInApp.notifications_service.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void addNotification(Notification notification){
        log.info("Adding to database notification: "+ notification.getMessage());
        notification=notificationRepository.save((notification));

        //send mailer for email, fmc notification for android,
    }
}
