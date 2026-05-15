package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.repository;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.BoardSnapshot;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BoardSnapshotRepository extends MongoRepository<BoardSnapshot, String> {

    Optional<BoardSnapshot> findBySnapshotId(String snapshotId);

    List<BoardSnapshot> findByLevelId(String levelId);

    List<BoardSnapshot> findByLevel(int level);
}
