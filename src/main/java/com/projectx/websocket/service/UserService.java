package com.projectx.websocket.service;

import com.projectx.websocket.model.DTO.UserEvent;
import com.projectx.websocket.model.User;
import com.projectx.websocket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

  private final UserRepository userRepository;
  private final SimpMessagingTemplate simpMessagingTemplate;
  private final MongoTemplate mongoTemplate;
  private static final int BATCH_SIZE = 20;
  private static final int TOTAL_USERS = 1000;

  public User createUser(User user) {
    Instant now = Instant.now();
    user.setCreatedAt(now);
    user.setActive(Boolean.FALSE);
    User savedUser = userRepository.save(user);
    simpMessagingTemplate.convertAndSend(
      "/topic/users",
      new UserEvent("CREATE", savedUser)
    );
    return savedUser;
  }

  public List<User> getAll(int page, int size) {
    return userRepository.findAll(PageRequest.of(page,size)).getContent();
  }

  public User updateUser(String userId, User user) {
    User ogUser = userRepository.findById(userId).orElse(user);
    ogUser.setActive(Boolean.FALSE);
    ogUser.setName(user.getName());
    ogUser.setEmail(user.getEmail());
    ogUser.setPhoneNumber(user.getPhoneNumber());
    userRepository.save(ogUser);
    return ogUser;
  }

  public void delete(String userId) {
    userRepository.deleteById(userId);
    simpMessagingTemplate.convertAndSend(
      "/topic/users",
      new UserEvent("DELETE", new User(userId, null, null, null, null, null))
    );
  }

  private void broadcast() {
    List<User> allUsers = userRepository.findAll();
    simpMessagingTemplate.convertAndSend("/topic/users", allUsers);
  }

  @Async("taskExecutor")
  public void createMillionUser() {
    long startTime = System.currentTimeMillis();
    List<User> users = new ArrayList<>(BATCH_SIZE);
    Instant now = Instant.now();

    for (int i = 0; i < TOTAL_USERS; i++) {

      User user = User.builder()
        .name("User" + i)
        .email("user" + i + "@test.com")
        .phoneNumber("99999" + i)
        .active(Boolean.TRUE)
        .createdAt(now)
        .build();

      users.add(user);

      if (users.size() == BATCH_SIZE) {
        mongoTemplate.insert(users, User.class);
        users.clear();

        if (i % 10000 == 0) {
          log.info("Inserted {} users", i);
        }
      }
    }

    if (!users.isEmpty()) {
      mongoTemplate.insert(users, User.class);
    }

    long endTime = System.currentTimeMillis();
    log.info("Finished inserting {} users in {} ms",
      TOTAL_USERS, (endTime - startTime));
  }
}
