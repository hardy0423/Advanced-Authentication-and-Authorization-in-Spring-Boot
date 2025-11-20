package com.ydrah.sec.controller;

import com.ydrah.sec.Model.UserModel;
import com.ydrah.sec.apiResponse.ApiResponse;
import com.ydrah.sec.dto.AuthenticationRequest;
import com.ydrah.sec.dto.RegisterUserDto;
import com.ydrah.sec.repositories.UserRepository;
import com.ydrah.sec.service.AuthenticationService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/auth-service")

public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;

    public AuthenticationController(AuthenticationService authenticationService, UserRepository userRepository) {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> postMethodName(@RequestBody RegisterUserDto registerTeacherDto) {
        try {
            UserModel userModel = userRepository.findByEmail(registerTeacherDto.getEmail());
            System.out.println(
                    " Register :" + registerTeacherDto.getName()
                            + registerTeacherDto.getRole());
            if (userModel == null) {
                authenticationService.register(registerTeacherDto);
                ApiResponse apiResponse = ApiResponse.builder().message("User registered successfully!")
                        .statusCode(HttpStatus.OK.value()).build();
                return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
            } else {
                ApiResponse apiResponse = ApiResponse.builder().message("User with email already exist")
                        .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value()).build();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponse);
            }

        } catch (Exception ex) {
            ApiResponse apiResponse = ApiResponse.builder().message("Failed: " + ex.getMessage())
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value()).build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponse);

        }
    }

    @PostMapping("/authenticate")
    public ResponseEntity<ApiResponse> postMethodName(@RequestBody AuthenticationRequest authenticationRequest) {
        try {
            ApiResponse res = authenticationService.authenticate(authenticationRequest);
            return ResponseEntity.ok(res);
        } catch (Exception ex) {
            ApiResponse apiResponse = ApiResponse.builder().message("Failed: " + ex.getMessage())
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value()).build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponse);
        }
    }
}
