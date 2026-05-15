package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.repository;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEvent;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PlayerEventRepository extends MongoRepository<PlayerEvent, String> {

    Optional<PlayerEvent> findByEventId(String eventId);

    List<PlayerEvent> findByPlayerIdOrderByTimestampAsc(String playerId);

    Optional<PlayerEvent> findByPlayerEventType(PlayerEventType playerEventType);

    List<PlayerEvent> findByLevelIdOrderByTimestampAsc(String levelId);

    List<PlayerEvent> findByLevelOrderByTimestampAsc(int level);
}
