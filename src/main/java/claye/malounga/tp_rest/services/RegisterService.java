package claye.malounga.tp_rest.services;

import claye.malounga.tp_rest.dto.requests.RegisterRequest;
import claye.malounga.tp_rest.dto.responses.UserResponse;

public interface RegisterService {

    UserResponse register(RegisterRequest request);
}
