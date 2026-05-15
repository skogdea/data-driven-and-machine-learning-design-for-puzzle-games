package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.service;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.player.ImmutablePlayerDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.player.Player;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.player.PlayerDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception.PlayerNotFoundException;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.repository.PlayerRepository;
import org.springframework.stereotype.Service;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public PlayerDto getPlayerByPlayerId(String playerId) {
        return playerRepository
                .findByPlayerId(playerId)
                .map(this::convertToDto)
                .orElseThrow(() -> new PlayerNotFoundException(playerId));
    }

    // player here means playerNumber:
    public PlayerDto getPlayerByPlayer(int player) {
        return playerRepository
                .findByPlayer(player)
                .map(this::convertToDto)
                .orElseThrow(() -> new PlayerNotFoundException(player));
    }

    public PlayerDto convertToDto(Player model) {
        return ImmutablePlayerDto.builder()
                .playerId(model.getPlayerId())
                .player(model.getPlayer())
                .build();
    }

    public Player convertToModel(PlayerDto dto) {
        return Player.Builder.newBuilder()
                .withPlayerId(dto.getPlayerId())
                .withPlayer(dto.getPlayer())
                .build();
    }
}
