package claye.malounga.tp_rest.services;

import claye.malounga.tp_rest.dto.requests.LoginRequest;
import claye.malounga.tp_rest.dto.responses.AuthResponse;
import claye.malounga.tp_rest.entity.User;

public interface Authservice {

    AuthResponse login(LoginRequest request);

    String generateToken(User user);
}
