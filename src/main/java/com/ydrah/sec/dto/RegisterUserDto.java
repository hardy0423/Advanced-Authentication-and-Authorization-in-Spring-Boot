package com.ydrah.sec.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class RegisterUserDto {
    private String name;
    private String email;
    private String contactNumber;
    private String role;
    private String password;
}