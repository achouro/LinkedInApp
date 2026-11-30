package com.LinkedInApp.connections_service.service;


import com.LinkedInApp.connections_service.entity.Person;
import com.LinkedInApp.connections_service.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PersonService {

    private final PersonRepository personRepository;

    public void createPerson(Long userID, String name){

        Person person= Person.builder().name(name).userId(userID).build();
        personRepository.save(person);
    }
}
