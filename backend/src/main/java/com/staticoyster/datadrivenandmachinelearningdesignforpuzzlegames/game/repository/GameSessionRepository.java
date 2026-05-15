package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.repository;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.gamesession.GameSession;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface GameSessionRepository extends MongoRepository<GameSession, String> {

    Optional<GameSession> findByGameSessionId(String gameSessionId);
}
