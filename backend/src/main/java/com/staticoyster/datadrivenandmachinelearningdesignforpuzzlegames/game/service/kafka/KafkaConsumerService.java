package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.service.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.schema.BoardSnapshotSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.schema.PlayerEventSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.gamesession.schema.GameSessionSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.schema.LevelSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.player.schema.PlayerSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    @Autowired
    private MongoTemplate mongoTemplate;

    private final ObjectMapper mapper;

    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);

    public KafkaConsumerService(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    // Subscribe topic:
    @KafkaListener(
            topics = {"levels", "players", "game-sessions", "player-events", "board-snapshots"},
            groupId = "candy-crush-group")
    public void consume(@Payload String message, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        logger.debug("Consumed event: {}", message);
        logger.debug("Raw JSON: {}", message);

        try {
            // Parse JSON to JsonNode:
            JsonNode node = mapper.readTree(message);
            logger.debug("RAW JSON moveLimit={}", node.get("move_limit"));
            switch (topic) {
                case "levels":
                    logger.debug("RAW JSON={}", node);
                    // Deserialization: JSON → Java Object
                    LevelSchema level = mapper.treeToValue(node, LevelSchema.class);
                    logger.debug("levelSchema deserialized={}", level);
                    validateLevel(level);
                    break;
                case "players":
                    // Deserialization: JSON → Java Object
                    PlayerSchema player = mapper.treeToValue(node, PlayerSchema.class);
                    validatePlayer(player);
                    break;
                case "game-sessions":
                    // Deserialization: JSON → Java Object
                    GameSessionSchema gameSession = mapper.treeToValue(node, GameSessionSchema.class);
                    validateGameSession(gameSession);
                    logger.debug("gameSessionSchema deserialized={}", gameSession);
                    break;
                case "player-events":
                    // Deserialization: JSON → Java Object
                    PlayerEventSchema playerEvent = mapper.treeToValue(node, PlayerEventSchema.class);
                    logger.debug("playerEventSchema deserialized={}", playerEvent);
                    validatePlayerEvent(playerEvent);
                    break;
                case "board-snapshots":
                    // Deserialization: JSON → Java Object
                    BoardSnapshotSchema boardSnapshot = mapper.treeToValue(node, BoardSnapshotSchema.class);
                    logger.debug("Raw JSON objectiveProgress = {}", node.get("objective_progress"));
                    logger.debug("snapshot deserialized={}", boardSnapshot);
                    validateBoardSnapshot(boardSnapshot);
                    break;
                default:
                    logger.warn("Unknown topic: {}", topic);
            }
        } catch (Exception e) {
            logger.error("Schema validation failed, message={}, error={}", message, e.getMessage(), e);
        }
    }

    private void validateLevel(LevelSchema levelSchema) {
        if (levelSchema.getMoveLimit() == 0) {
            throw new IllegalArgumentException("moveLimit cannot be 0");
        }
        // Save in MongoDB:
        mongoTemplate.save(levelSchema, "kafka");
    }

    private void validatePlayer(PlayerSchema playerSchema) {
        if (playerSchema.getPlayerId() == null) {
            throw new IllegalArgumentException("playerId can not be null");
        }
        // Save in MongoDB:
        mongoTemplate.save(playerSchema, "kafka");
    }

    private void validateGameSession(GameSessionSchema gameSessionSchema) {
        if (gameSessionSchema.getEndTime() != null
                && gameSessionSchema.getEndTime().isBefore(gameSessionSchema.getStartTime())) {
            throw new IllegalArgumentException("endTime < startTime");
        }
        // Save in MongoDB:
        mongoTemplate.save(gameSessionSchema, "kafka");
    }

    private void validatePlayerEvent(PlayerEventSchema playerEventSchema) {
        if (playerEventSchema.getPlayerId() == null) {
            throw new IllegalArgumentException("playerId can not be null");
        }
        // Save in MongoDB:
        logger.debug("playerEventSchema before saving in Mongodb={}", playerEventSchema);
        mongoTemplate.save(playerEventSchema, "kafka");
    }

    private void validateBoardSnapshot(BoardSnapshotSchema boardSnapshotSchema) {
        if (boardSnapshotSchema.getMoveLimit() < boardSnapshotSchema.getMoveLeft()) {
            throw new IllegalArgumentException("moveLimit can not be less than moveLeft");
        }
        // Save in MongoDB:
        logger.debug("snapshotSchema before saving in Mongodb={}", boardSnapshotSchema);
        mongoTemplate.save(boardSnapshotSchema, "kafka");
    }
}
