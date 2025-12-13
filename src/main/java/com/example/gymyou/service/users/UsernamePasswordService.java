package com.example.gymyou.service.users;

public interface UsernamePasswordService {
    String generateUsername(String firstName, String lastName);

    String generatePassword();
}
