package com.genie.hotel_genie_backend.user.service;

import com.genie.hotel_genie_backend.user.model.Admin;
import com.genie.hotel_genie_backend.user.model.Client;

public interface UserService {
    Client registerClient(Client client);
    Admin registerAdmin(Admin admin);
    void changePassword(String email, String oldPassword, String newPassword, String confirmPassword);
}