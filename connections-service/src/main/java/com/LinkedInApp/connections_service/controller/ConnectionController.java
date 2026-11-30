package com.LinkedInApp.connections_service.controller;


import com.LinkedInApp.connections_service.entity.Person;
import com.LinkedInApp.connections_service.service.ConnectionService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/core")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionService connectionService;

    @PostMapping("/request/{userId}")
    public ResponseEntity<Void> sendConnectionRequest(@PathVariable Long userId) throws BadRequestException {

            connectionService.sendConnectionRequest(userId);
            return ResponseEntity.noContent().build();
    }

    @PostMapping("/accept/{userId}")
    public ResponseEntity<Void> acceptConnectionRequest(@PathVariable Long userId){

        connectionService.acceptConnectionRequest(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reject/{userId}")
    public ResponseEntity<Void> rejectConnectionRequest(@PathVariable Long userId){

        connectionService.rejectConnectionRequest(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/first-degree")
    public ResponseEntity<List<Person>> getFirstDegreeConnections(@PathVariable Long userId){
                                                                  //@RequestHeader("X-User-Id") Long userIdFromHeader){

        List<Person> personList= connectionService.getFirstDegreeConnectionsOfUserWithId(userId);//userIdFromHeader);

        return ResponseEntity.ok(personList);
    }

    @GetMapping("/{userId}/second-degree")
    public ResponseEntity<List<Person>> getSecondDegreeConnections(@PathVariable Long userId){

        List<Person> personList= connectionService.getSecondDegreeConnectionsOfUserWithId(userId);

        return ResponseEntity.ok(personList);
    }

    @GetMapping("/{userId}/third-degree")
    public ResponseEntity<List<Person>> getThirdDegreeConnections(@PathVariable Long userId){

        List<Person> personList= connectionService.getThirdDegreeConnectionsOfUserWithId(userId);

        return ResponseEntity.ok(personList);
    }
}
