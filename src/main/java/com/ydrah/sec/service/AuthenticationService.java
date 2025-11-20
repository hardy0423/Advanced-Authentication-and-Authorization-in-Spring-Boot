package com.ydrah.sec.service;
import java.util.HashMap;

import com.ydrah.sec.Enum.RoleEnum;
import com.ydrah.sec.Model.Role;
import com.ydrah.sec.Model.UserModel;
import com.ydrah.sec.apiResponse.ApiResponse;
import com.ydrah.sec.dto.AuthenticationRequest;
import com.ydrah.sec.dto.RegisterUserDto;
import com.ydrah.sec.repositories.RoleRepository;
import com.ydrah.sec.repositories.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.validation.Valid;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RoleRepository roleRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(UserRepository userRepository, JwtService jwtService,
                                 RoleRepository roleRepository, PasswordEncoder passwordEncoder,

                                 AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.roleRepository = roleRepository;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
    }

    public ApiResponse register(@Valid RegisterUserDto registerTeacherDto) {
        Role role  = roleRepository.findByRole(RoleEnum.valueOf(registerTeacherDto.getRole()));
        if (role == null) {
            throw new RuntimeException("Role not found: " + registerTeacherDto.getRole());
        }
        String contact = "+977" + registerTeacherDto.getContactNumber();
        System.out.println("Role = " + registerTeacherDto.getRole());

        UserModel teachers = UserModel.builder()
                .name(registerTeacherDto.getName())
                .phone(contact)
                .email(registerTeacherDto.getEmail())
                .roleName(registerTeacherDto.getRole())
                .password(passwordEncoder.encode(registerTeacherDto.getPassword()))
                .role(role).build();
        userRepository.save(teachers);
        var jwtToken = jwtService.generateToken(teachers);
        var refreshToken = jwtService.generateRefresh(new HashMap<>(), teachers);

        return ApiResponse.builder()
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .build();

    }

    public ApiResponse authenticate(AuthenticationRequest authenticationRequest) {
        System.out.println("getosdhh shakti");

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authenticationRequest.getEmail(),
                authenticationRequest.getPassword()));
        System.out.println("getosdhh shakti");

        var user = this.userRepository.findByEmail(authenticationRequest.getEmail());
        if (user == null) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        var jwtToken = jwtService.generateToken(user);
        var refreshToken = jwtService.generateRefresh(new HashMap<>(), user);
        return ApiResponse.builder().statusCode(HttpStatus.OK.value())
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .role(user.getRoleName())
                .userId(user.getId())
                .build();
    }
}
