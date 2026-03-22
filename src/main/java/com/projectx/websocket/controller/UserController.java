package com.projectx.websocket.controller;

import com.projectx.websocket.model.User;
import com.projectx.websocket.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

  private final UserService userService;

  @PostMapping
  public ResponseEntity<User> createUser(@RequestBody User user) {
    return new ResponseEntity<>(userService.createUser(user), HttpStatus.CREATED);
  }

  @GetMapping("/all")
  public ResponseEntity<List<User>> getAllUsers(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
    log.info("getting all users");
    return new ResponseEntity<>(userService.getAll(page, size), HttpStatus.OK);
  }

  @DeleteMapping
  public ResponseEntity<String> deleteUserById(@RequestParam String userId) {
    userService.delete(userId);
    return ResponseEntity.noContent().build();
  }

  @PutMapping
  public ResponseEntity<User> updateUser(
    @RequestParam String userId, @RequestBody User user
  ) {
    return ResponseEntity.ok(userService.updateUser(userId, user));
  }

  @PostMapping("/createUsers")
  public ResponseEntity<String> createMillionUsers() {
    userService.createMillionUser();
    return ResponseEntity.accepted().body("User creation started in background");
  }
}
