package com.example.doodle.api;

import com.example.doodle.api.dto.*;
import com.example.doodle.domain.User;
import com.example.doodle.repo.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * User endpoints to create and fetch a user and their calendar id.
 */
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserRepository users;
    public UserController(UserRepository users) { this.users = users; }

    /** Create a new user. A Calendar is created automatically. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@RequestBody @Validated CreateUserRequest req){
        User u = users.save(User.of(req.name(), req.email()));
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getCalendar().getId());
    }

    /** Get a user by id. */
    @GetMapping("/{id}")
    public UserResponse get(@PathVariable UUID id){
        User u = users.findById(id).orElseThrow();
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getCalendar().getId());
    }
}
