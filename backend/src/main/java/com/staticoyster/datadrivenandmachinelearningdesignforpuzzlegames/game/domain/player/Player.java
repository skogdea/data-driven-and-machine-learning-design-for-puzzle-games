package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.player;

import jakarta.persistence.Id;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class Player {

    @Id
    private String playerId;

    private int player;

    //    private String accountName;
    //
    //    private String email;
    //
    //    private int score;
    //
    //    private int star;
    //
    //    private int lives;
    //
    //    private int boosterInventory;
    //
    //    private int levelsCompleted;
    //
    //    private Map<String, Object> extraData;

    public Player() {}

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public int getPlayer() {
        return player;
    }

    public void setPlayer(int player) {
        this.player = player;
    }

    //    public String getAccountName() {
    //        return accountName;
    //    }
    //
    //    public void setAccountName(String accountName) {
    //        this.accountName = accountName;
    //    }
    //
    //    public String getEmail() {
    //        return email;
    //    }
    //
    //    public void setEmail(String email) {
    //        this.email = email;
    //    }
    //
    //    public int getScore() {
    //        return score;
    //    }
    //
    //    public void setScore(int score) {
    //        this.score = score;
    //    }
    //
    //    public int getStar() {
    //        return star;
    //    }
    //
    //    public void setStar(int star) {
    //        this.star = star;
    //    }
    //
    //    public int getLives() {
    //        return lives;
    //    }
    //
    //    public void setLives(int lives) {
    //        this.lives = lives;
    //    }
    //
    //    public int getBoosterInventory() {
    //        return boosterInventory;
    //    }
    //
    //    public void setBoosterInventory(int boosterInventory) {
    //        this.boosterInventory = boosterInventory;
    //    }
    //
    //    public int getLevelsCompleted() {
    //        return levelsCompleted;
    //    }
    //
    //    public void setLevelsCompleted(int levelsCompleted) {
    //        this.levelsCompleted = levelsCompleted;
    //    }
    //
    //    public Map<String, Object> getExtraData() {
    //        return extraData;
    //    }
    //
    //    public void setExtraData(Map<String, Object> extraData) {
    //        this.extraData = extraData;
    //    }

    private Player(Builder builder) {
        playerId = builder.playerId;
        player = builder.player;
        //        accountName = builder.accountName;
        //        email = builder.email;
        //        score = builder.score;
        //        star = builder.star;
        //        lives = builder.lives;
        //        boosterInventory = builder.boosterInventory;
        //        levelsCompleted = builder.levelsCompleted;
        //        extraData = builder.extraData;
    }

    public static final class Builder {
        private String playerId;
        private int player;
        //        private String accountName;
        //        private String email;
        //        private int score;
        //        private int star;
        //        private int lives;
        //        private int boosterInventory;
        //        private int levelsCompleted;
        //        private Map<String, Object> extraData;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withPlayerId(String val) {
            playerId = val;
            return this;
        }

        public Builder withPlayer(int val) {
            player = val;
            return this;
        }

        //        public Builder withAccountName(String val) {
        //            accountName = val;
        //            return this;
        //        }
        //
        //        public Builder withEmail(String val) {
        //            email = val;
        //            return this;
        //        }
        //
        //        public Builder withScore(int val) {
        //            score = val;
        //            return this;
        //        }
        //
        //        public Builder withStar(int val) {
        //            star = val;
        //            return this;
        //        }
        //
        //        public Builder withLives(int val) {
        //            lives = val;
        //            return this;
        //        }
        //
        //        public Builder withBoosterInventory(int val) {
        //            boosterInventory = val;
        //            return this;
        //        }
        //
        //        public Builder withLevelsCompleted(int val) {
        //            levelsCompleted = val;
        //            return this;
        //        }
        //
        //        public Builder withExtraData(Map<String, Object> val) {
        //            extraData = val;
        //            return this;
        //        }

        public Player build() {
            return new Player(this);
        }
    }

    @Override
    public String toString() {
        return "Player{" + ", playerId='" + playerId + '\'' + ", player=" + player + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Player that = (Player) object;
        return player == that.player && Objects.equals(playerId, that.playerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerId, player);
    }
}
