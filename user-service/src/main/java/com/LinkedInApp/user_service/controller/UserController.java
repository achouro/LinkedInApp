package com.LinkedInApp.user_service.controller;

import com.LinkedInApp.user_service.dto.SignupRequestDTO;
import com.LinkedInApp.user_service.dto.UserDTO;
import com.LinkedInApp.user_service.service.AuthService;
import com.LinkedInApp.user_service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<UserDTO> signup(@RequestBody SignupRequestDTO signupRequestDTO) {

        UserDTO userDTO= authService.signup(signupRequestDTO);

        return new ResponseEntity<>(userDTO, HttpStatus.CREATED);

    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody SignupRequestDTO loginRequestDTO)  {

        String token= authService.login(loginRequestDTO);

        return ResponseEntity.ok(token);

    }




}
