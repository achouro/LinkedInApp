package com.LinkedInApp.user_service.service;

import com.LinkedInApp.user_service.dto.SignupRequestDTO;
import com.LinkedInApp.user_service.dto.UserDTO;
import com.LinkedInApp.user_service.entity.User;
import com.LinkedInApp.user_service.event.UserCreatedEvent;
import com.LinkedInApp.user_service.exception.ResourceNotFoundException;
import com.LinkedInApp.user_service.repository.UserRepository;
import com.LinkedInApp.user_service.util.BCrypt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.LinkedInApp.user_service.exception.BadRequestException;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final JWTService jwtService;

    private final KafkaTemplate<Long, UserCreatedEvent> userCreatedEventKafkaTemplate;

    public UserDTO signup(SignupRequestDTO signupRequestDTO) {
        log.info("Singning up user with email: "+ signupRequestDTO.getEmail());
    boolean exists= userRepository.existsByEmail(signupRequestDTO.getEmail());

        if(exists){ throw new BadRequestException("User already exists with email: "+ signupRequestDTO.getEmail());}


        User user=modelMapper.map(signupRequestDTO, User.class);

        user.setPassword( BCrypt.hash((signupRequestDTO.getPassword())));

        user=userRepository.save(user);

        ///kafka notification message

        UserCreatedEvent userCreatedEvent= UserCreatedEvent.builder()
                .userId(user.getId())
                .name(user.getName())
                .build();
        userCreatedEventKafkaTemplate.send("user_created_topic", userCreatedEvent);
        ////


        return modelMapper.map(user, UserDTO.class);

    }

    public String login(SignupRequestDTO loginRequestDTO) {

        log.info("Logging in user with email: "+ loginRequestDTO.getEmail());

        User user= userRepository.findByEmail(loginRequestDTO.getEmail())
                .orElseThrow(()->new ResourceNotFoundException("User does not exists with email: "+ loginRequestDTO.getEmail()));

        boolean isPasswordMatching= BCrypt.match(loginRequestDTO.getPassword(), user.getPassword());

        if(!isPasswordMatching){throw new BadRequestException("Incorrect email or password. Try Again.");}

        return jwtService.generateAccessToken(user);


    }
}
