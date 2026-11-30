package com.LinkedInApp.connections_service.service;

import com.LinkedInApp.connections_service.auth.AuthContextHolder;
import com.LinkedInApp.connections_service.entity.Person;
import com.LinkedInApp.connections_service.event.AcceptConnectionRequestEvent;
import com.LinkedInApp.connections_service.event.SendConnectionRequestEvent;
import com.LinkedInApp.connections_service.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConnectionService {

    private final PersonRepository personRepository;

    private final KafkaTemplate<Long, SendConnectionRequestEvent> sendConnectionRequestEventKafkaTemplate;
    private final KafkaTemplate<Long, AcceptConnectionRequestEvent> acceptConnectionRequestEventKafkaTemplate;
    public void sendConnectionRequest(Long receiverId) throws BadRequestException {
        Long senderId= AuthContextHolder.getCurrentUserId();

        if (senderId.equals(receiverId)) { throw new BadRequestException("Error. Cannot send or accept request from oneself.");}

        boolean isAlreadyConnected=personRepository.alreadyConnected(senderId, receiverId);
        if(isAlreadyConnected){ throw new BadRequestException("User connection already exists, cannot add again.");}

        boolean isRequestAlreadySent=personRepository.requestAlreadySent(senderId, receiverId);
        if(isRequestAlreadySent){ throw new BadRequestException("Connection request already exists, cannot send again.");}

        ///kafka notification message
        SendConnectionRequestEvent event = SendConnectionRequestEvent.builder()
                .senderId(senderId)
                .receiverId(receiverId)
                .build();

        sendConnectionRequestEventKafkaTemplate.send("send_connection_request_topic", receiverId, event);
        ///
        log.info("Successfully sent connection request to receiver with ID:"+ receiverId);
        personRepository.addConnectionRequest(senderId, receiverId);
    }

    public void acceptConnectionRequest(Long senderId){
        Long receiverId= AuthContextHolder.getCurrentUserId();

        if (senderId.equals(receiverId)) { throw new RuntimeException("Error. Cannot send or accept request from oneself.");}

        boolean isAlreadyConnected=personRepository.alreadyConnected(senderId, receiverId);
        if(isAlreadyConnected){ throw new RuntimeException("User connection already exists, cannot add again.");}

        boolean isRequestAlreadySent=personRepository.requestAlreadySent(senderId, receiverId);
        if(!isRequestAlreadySent){ throw new RuntimeException("No connection request  exists, cannot accept without request.");}

        ///kafka notification message
        AcceptConnectionRequestEvent event = AcceptConnectionRequestEvent.builder()
                .senderId(senderId)
                .receiverId(receiverId)
                .build();

        acceptConnectionRequestEventKafkaTemplate.send("send_connection_request_topic", receiverId, event);
        ///

        log.info("Successfully accepted connection request from sender with ID:"+ senderId);
        personRepository.acceptConnectionRequest(senderId, receiverId);
    }

    public void rejectConnectionRequest(Long senderId){
        Long receiverId= AuthContextHolder.getCurrentUserId();

        if (senderId.equals(receiverId)) { throw new RuntimeException("Error. Cannot send, accept or reject request from oneself.");}

        boolean isAlreadyConnected=personRepository.alreadyConnected(senderId, receiverId);
        if(isAlreadyConnected){ throw new RuntimeException("User connection already exists, cannot reject.");}

        boolean isRequestAlreadySent=personRepository.requestAlreadySent(senderId, receiverId);
        if(!isRequestAlreadySent){ throw new RuntimeException("No connection request  exists, cannot reject without request.");}

        log.info("Successfully rejected connection request from sender with ID:"+ senderId);
        personRepository.rejectConnectionRequest(senderId, receiverId);
    }



    public List<Person> getFirstDegreeConnectionsOfUserWithId(Long userId){
        log.info("Getting first degree connections for user with ID: "+userId);
        return personRepository.getFirstDegreeConnections(userId);

    }

    public List<Person> getSecondDegreeConnectionsOfUserWithId(Long userId){
        log.info("Getting first degree connections for user with ID: "+userId);
        return personRepository.getSecondDegreeConnections(userId);

    }

    public List<Person> getThirdDegreeConnectionsOfUserWithId(Long userId){
        log.info("Getting first degree connections for user with ID: "+userId);
        return personRepository.getThirdDegreeConnections(userId);

    }
}
