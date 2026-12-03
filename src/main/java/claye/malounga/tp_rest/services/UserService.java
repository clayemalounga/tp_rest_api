package claye.malounga.tp_rest.services;

import claye.malounga.tp_rest.dto.requests.CreateUserRequest;
import claye.malounga.tp_rest.dto.requests.UpdateUserRequest;
import claye.malounga.tp_rest.dto.responses.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    void deleteUser(Long id);
}
