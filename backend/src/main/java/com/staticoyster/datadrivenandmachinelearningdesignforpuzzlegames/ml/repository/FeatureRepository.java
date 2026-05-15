package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.repository;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample.TrainingSample;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FeatureRepository extends MongoRepository<TrainingSample, String> {

    Optional<TrainingSample> findByGameSessionId(String gameSessionId);

    Optional<TrainingSample> findByLevel(int level);
}
