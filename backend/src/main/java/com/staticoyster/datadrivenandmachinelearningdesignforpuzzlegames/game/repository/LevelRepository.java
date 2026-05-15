package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.repository;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Level;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface LevelRepository extends MongoRepository<Level, String> {

    Optional<Level> findByLevelId(String levelId);

    Optional<Level> findByLevel(int level);

    @Query("{ 'moveLimit': { '$lt': ?0 } }")
    List<Level> findByMoveLimitLessThan(int maxMove);

    @Query("{ 'moveLimit': { '$mt': ?0 } }")
    List<Level> findByMoveLimitMoreThan(int minMove);

    @Query("{ 'booster.?0' : { $exists: true } }")
    List<Level> findLevelsHavingACertainBooster(String booster);

    @Query("{ 'ingredient.?0' : { $exists: true } }")
    List<Level> findLevelsHavingIngredient(String ingredient);

    @Query("{ 'blocker.?0' : { $exists: true } }")
    List<Level> findLevelsHavingACertainBlocker(String blocker);

    @Query("{ 'mechanism.?0' : { $exists: true } }")
    List<Level> findLevelsHavingACertainMechanism(String mechanism);
}
