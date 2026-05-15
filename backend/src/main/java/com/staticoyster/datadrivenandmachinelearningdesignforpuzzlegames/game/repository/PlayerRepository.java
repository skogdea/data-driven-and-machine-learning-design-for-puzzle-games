package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.repository;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.player.Player;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PlayerRepository extends MongoRepository<Player, String> {
    Optional<Player> findByPlayerId(String playerId);

    Optional<Player> findByPlayer(int player);
}
