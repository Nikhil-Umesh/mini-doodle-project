package com.example.doodle.api;

import com.example.doodle.domain.User;
import com.example.doodle.model.CreateUserRequest;
import com.example.doodle.model.UserResponse;
import com.example.doodle.repo.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for managing users.
 * Provides endpoints for creating a new user and retrieving user details.
 */
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserRepository users;

    /**
     * Constructs a new UserController with the specified UserRepository.
     *
     * @param users the repository used to manage user data
     */
    public UserController(UserRepository users) { this.users = users; }

    /**
     * Creates a new user. A calendar is automatically created for the user.
     *
     * @param req the request payload containing the details of the user to be created
     * @return a UserResponse containing the details of the created user and their calendar ID
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@RequestBody @Validated CreateUserRequest req){
        User u = users.save(User.of(req.name(), req.email()));
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getCalendar().getId());
    }

    /**
     * Retrieves a user by their unique identifier.
     *
     * @param id the unique identifier of the user
     * @return a UserResponse containing the details of the retrieved user and their calendar ID
     */
    @GetMapping("/{id}")
    public UserResponse get(@PathVariable UUID id){
        User u = users.findById(id).orElseThrow();
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getCalendar().getId());
    }
}