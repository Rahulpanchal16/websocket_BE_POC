package com.projectx.websocket.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@Document("users")
@NoArgsConstructor
@AllArgsConstructor
public class User {

  @Id
  private String id;
  private String name;
  private String email;
  private String phoneNumber;
  private Boolean active;
  private Instant createdAt;
}
