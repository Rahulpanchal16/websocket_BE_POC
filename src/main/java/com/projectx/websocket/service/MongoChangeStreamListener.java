package com.projectx.websocket.service;

import com.mongodb.client.model.changestream.FullDocument;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.BsonDocument;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class MongoChangeStreamListener {

  private final MongoTemplate mongoTemplate;
  private final SimpMessagingTemplate messagingTemplate;

  @PostConstruct
  public void startListening() {

    new Thread(() -> {
      mongoTemplate.getDb()
        .watch()
        .fullDocument(FullDocument.UPDATE_LOOKUP)
        .forEach(change -> {

          String operation = change.getOperationType().getValue().toUpperCase();

          log.info("Change detected: {}", operation);

          Map<String, Object> payload = new HashMap<>();

          if ("DELETE".equals(operation)) {
            BsonDocument key = change.getDocumentKey();

            if (key != null && key.getObjectId("_id") != null) {
              String id = key.getObjectId("_id").getValue().toHexString();
              payload.put("id", id);
            }

          } else {
            Document doc = change.getFullDocument();

            if (doc == null) return;

            payload.putAll(doc);

            if (doc.getObjectId("_id") != null) {
              payload.put("id", doc.getObjectId("_id").toHexString());
            }
          }

          Map<String, Object> event = new HashMap<>();
          event.put("type", operation);
          event.put("data", payload);

          log.info("Sending event: {}", event); // 🔥 IMPORTANT DEBUG

          messagingTemplate.convertAndSend("/topic/users", Optional.of(event));
        });
    }).start();
  }
}