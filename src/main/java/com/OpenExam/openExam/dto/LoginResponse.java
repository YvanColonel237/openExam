package com.OpenExam.openExam.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String jwt;
    private String message; // Optional: for status messages
    private String userType; // Optional: to quickly tell Angular the user's role
}