package com.kshitij.auth.dto.response;

public class RegisterResponse {

    private Long id;
    private String username;
    private String message;

    public RegisterResponse(Long id, String username) {
        this.id = id;
        this.username = username;
        this.message = "User registered successfully";
    }

    public Long getId()         { return id; }
    public String getUsername() { return username; }
    public String getMessage()  { return message; }
}
