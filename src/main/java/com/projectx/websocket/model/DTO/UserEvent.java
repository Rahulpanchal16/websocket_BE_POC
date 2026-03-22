package com.projectx.websocket.model.DTO;

import com.projectx.websocket.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class UserEvent {
  private String type;
  private User user;
}
