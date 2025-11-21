package com.example.gymyou.util;

public interface UsernamePasswordService {
    String generateUsername(String firstName, String lastName);

    String generatePassword();
}
