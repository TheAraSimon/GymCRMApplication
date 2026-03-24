package com.example.gymyou.service.users;

public interface UserService {
    String generateUsername(String firstName, String lastName);

    String generatePassword();

    void changePassword(String username, String oldPassword, String newPassword);
}
