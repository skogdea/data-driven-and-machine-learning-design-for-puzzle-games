package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.repository;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.Checkpoint;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CheckpointRepository extends MongoRepository<Checkpoint, String> {}
