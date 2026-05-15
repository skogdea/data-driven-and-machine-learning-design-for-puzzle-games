package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.schema.BoardSnapshotSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.schema.PlayerEventSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.gamesession.schema.GameSessionSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Result;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.schema.LevelSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.Checkpoint;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample.ImmutableTrainingSampleDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample.Sampling;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample.TrainingSample;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample.TrainingSampleDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.exception.TrainingSampleNotFoundException;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.repository.CheckpointRepository;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.repository.FeatureRepository;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class FeatureService {

    private final FeatureRepository featureRepository;
    private final FeatureBuilder featureBuilder;
    private final TrainingSampleExporter trainingSampleExporter;
    private final CheckpointRepository checkpointRepository;
    private static final Logger logger = LoggerFactory.getLogger(FeatureService.class);
    private final MongoTemplate mongoTemplate;
    private final ObjectMapper mapper;
    // Retrieve data from database in small batches so that it won't occupy the memory largely (heap space):
    private static final int BATCH_SIZE = 100;

    @Value("${ml.export.path}")
    private Path exportPath;

    private Path fullPath;

    // Define the filename once at the start of each run, which is active run state as its lifecycle:
    private String timestamp;
    // Define the format for timestamp in the file name:
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public FeatureService(
            FeatureRepository featureRepository,
            FeatureBuilder featureBuilder,
            TrainingSampleExporter trainingSampleExporter,
            CheckpointRepository checkpointRepository,
            MongoTemplate mongoTemplate,
            ObjectMapper mapper) {
        this.featureRepository = featureRepository;
        this.featureBuilder = featureBuilder;
        this.trainingSampleExporter = trainingSampleExporter;
        this.checkpointRepository = checkpointRepository;
        this.mongoTemplate = mongoTemplate;
        this.mapper = mapper;
    }

    // PlayerEventSchema is Parent class, and others are Child classes in domain:
    Set<String> playerEventSchemaClasses = Set.of(
            "LevelStartSchema",
            "MoveMadeSchema",
            "SpecialCandyMatchedSchema",
            "ComboCombinedSchema",
            "BoosterUsedSchema",
            "LivesLostSchema",
            "LivesRechargedSchema",
            "LevelResultSchema",
            "ScoreGainedSchema",
            "StarGainedSchema",
            "LevelEndSchema");

    // Run daily at 00:00:00:
    @Scheduled(cron = "0 0 0 * * *")
    public synchronized void getBuildAndExport() {

        /* For debug:
        logger.debug("Template = {}", mongoTemplate);
        LocalDateTime since = LocalDateTime.now().minusMinutes(1);

        Document query = new Document("gameSessionId", "72718bc6-645c-402e-b901-79c193856cee")
                .append("_class", "GameSessionSchema");
        Document doc = mongoTemplate.getCollection("kafka")
                .find(query)
                .first();
        logger.debug("RAW DOC from mongo: {}", doc);
        */

        // If the previous run finished successfully (or it's the first run), generate a new timestamp:
        if (timestamp == null) {
            timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        }

        // This timestamp will be used for all batches/retries of this run:
        String fileName = String.format("game_data_%s.csv", timestamp);
        // Use .resolve() to combine the directory path with the filename:
        // e.g.: fullPath: "ml-service\...\export\game_data_20260307_153119.csv", exportPath: "ml-service\...\export":
        this.fullPath = exportPath.resolve(fileName);

        long getDataSinceLong;

        // Retrieve checkpoint from database:
        Checkpoint checkpoint = checkpointRepository.findById("default").orElse(null);

        // Build a flag:
        boolean isFirstRun = (checkpoint == null);

        // Scenario 1: First time to pull schemas from MongoDB, the earliest one is the first data:
        if (isFirstRun) {
            GameSessionSchema firstData = mongoTemplate.findOne(
                    Query.query(Criteria.where("_class").is("GameSessionSchema"))
                            .with(Sort.by(Sort.Direction.ASC, "startTime")),
                    GameSessionSchema.class,
                    "kafka");

            /* For debug:
            Document document = mongoTemplate.findOne(Query.query(Criteria.where("gameSessionId")
                    .is("72718bc6-645c-402e-b901-79c193856cee")), Document.class, "kafka");
            if (document != null) {
                GameSessionSchema mapped = mongoTemplate.getConverter().read(GameSessionSchema.class, document);
                logger.debug("Mapped object: {}", mapped);
                logger.debug(document.toJson());
            }
            */

            if (firstData == null || firstData.getStartTime() == null) {
                logger.warn("No valid GameSessionSchema found.");
                return;
            }
            // Get the timestamp of the first data:
            // In GameSessionSchema, there's no timestamp, but startTime which is a LocalDateTime:
            getDataSinceLong = firstData.getStartTime().toEpochMilli();
            // Scenario 2: If checkpoint isn't null, it means this isn't the first time to run, get that timestamp then:
        } else {
            getDataSinceLong = checkpoint.getLastProcessedTimestamp();
        }

        logger.debug("getDataSinceLong (milliseconds): {}", getDataSinceLong);

        // Convert the long to Instant in order to do the sessionQuery:
        Instant getDataSinceInstant = Instant.ofEpochMilli(getDataSinceLong);
        logger.debug("Starting the current batch process from: {}", getDataSinceInstant);

        // Create a list to save all sampleDtos built for this run before exporting:
        // Help for exporting to only one file for each run, and the training script loads only the latest file:
        // But this variable might be big, a risk for OutOfMemory: Java heap space!!!
        List<TrainingSampleDto> allSamplesForThisRun = new ArrayList<>();

        // Retrieve data from MongoDB batch by batch:

        // Only for logging:
        long dataRetrieved = 0;

        while (true) {
            // Create a query with pagination:
            Query sessionQuery = Query.query(Criteria.where("_class")
                            .is("GameSessionSchema")
                            .andOperator(getTimeCriteria(getDataSinceInstant, isFirstRun))) // pagination
                    .with(Sort.by(Sort.Direction.ASC, "startTime"))
                    // Fetch only a small batch to relieve the memory:
                    .limit(BATCH_SIZE);
            logger.info(
                    "The current batch starts from the sessionSchema just after the last one of the previous "
                            + "batch with startTime {}",
                    getDataSinceInstant);

            // Fetch only a small batch of sessions:
            List<GameSessionSchema> sessionsSchema = mongoTemplate.find(sessionQuery, GameSessionSchema.class, "kafka");

            // Exit the loop if no more sessions are found:
            if (sessionsSchema.isEmpty()) {
                logger.info("All available data batches processed. Exiting feature build process.");
                logger.info("Run complete. Resetting timestamp for the next run.");
                // If the current run finished successfully, reset the state so the next run gets a fresh file
                // (new timestamp in file name):
                this.timestamp = null;
                // Exit while loop when no more data is found:
                break;
            }
            // Only for logging:
            long batch = dataRetrieved / BATCH_SIZE;
            logger.info("Starting to process at batch {} with {} sessions...", batch, sessionsSchema.size());

            try {
                processDataAfterRetrievingSessionsSchema(sessionsSchema);

                // Update getDataSinceInstant for the NEXT iteration in the loop through grabbing the startTime of
                // the last sessionSchema in the list until reaching the last iteration (i.e.: the loop ends):
                getDataSinceInstant =
                        sessionsSchema.get(sessionsSchema.size() - 1).getStartTime();
                logger.debug("getDataSinceInstant is updated to {}.", getDataSinceInstant);

                // Update the database only when that all the way through from building, saving to exporting succeeds:
                updateCheckpointRepository(getDataSinceInstant);
                logger.info("Batch {} processed successfully, and the checkpoint is updated.", batch);
                isFirstRun = false;

                // Update the dataRetrieved only for logging:
                dataRetrieved += BATCH_SIZE;
            } catch (Exception e) {
                // If processing fails, the loop stops, and the checkpoint is not updated:
                logger.error(
                        "Failed to process batch {}. Checkpoint remains at {}. System will retry this batch.",
                        batch,
                        getDataSinceInstant,
                        e);
                // If the current run fails, the timestamp in the file name will not be reset, which ensures that data
                // are appended to the same .csv file when you retry:
                logger.error("Batch failed. Retry data will be appended in the same file: {}.", fileName);
                // Stop the run until the issue is fixed:
                throw new RuntimeException(
                        "Failed to process batch: " + batch + ". See logs for details. "
                                + "Aborting run to allow retry into the same file.",
                        e);
            }
        }
    }

    private void processDataAfterRetrievingSessionsSchema(List<GameSessionSchema> sessionsSchema) {

        // Build a set of game session ids for this batch:
        Set<String> sessionIds =
                sessionsSchema.stream().map(GameSessionSchema::getGameSessionId).collect(Collectors.toSet());

        // Fetch only relevant player events and snapshots via game session ids:

        // Fetch relevant player events:
        Query eventQuery = Query.query(Criteria.where("_class")
                .in(playerEventSchemaClasses)
                .and("gameSessionId")
                .in(sessionIds));

        // Here use Document, because ObjectMapper often only maps the fields present in target class specified in
        // the query, which was Parent Class (PlayerEventSchema) that didn't have the fields specified in child classes:
        List<Document> rawEventsSchemaDocuments = mongoTemplate.find(eventQuery, Document.class, "kafka");

        // Initialize a list to save objects after convert the Document into the correct subclass of PlayerEventSchema:
        // This list saves all playerEventsSchema having the current set of sessionIds:
        List<PlayerEventSchema> eventsSchema = new ArrayList<>();

        for (Document doc : rawEventsSchemaDocuments) {
            if (doc != null) {
                // Use ObjectMapper to convert the Document into the correct subclass of PlayerEventSchema:
                PlayerEventSchema eventSchema = convertDocumentToObject(doc, PlayerEventSchema.class);
                eventsSchema.add(eventSchema);
            }
        }

        /* For debug:

        Optional<PlayerEventSchema> special = eventsSchema.stream()
                .filter(e -> e.getPlayerEventType().equals(PlayerEventType.SPECIAL_CANDY_MATCHED))
                .findFirst();
        Optional<PlayerEventSchema> score = eventsSchema.stream()
                .filter(e -> e.getPlayerEventType().equals(PlayerEventType.SCORE_GAINED))
                .findFirst();
        logger.debug("eventsSchema of SpecialCandyMatched retrieved from database: {}, of scoreGained: {}",
                special.orElse(null), score.orElse(null));

        logger.debug("eventsSchema: {}", eventsSchema.stream()
                .limit(1)
                .toList());
        */

        // Fetch relevant snapshots:
        Query snapshotQuery = Query.query(Criteria.where("_class")
                .is("BoardSnapshotSchema")
                .and("gameSessionId")
                .in(sessionIds));

        List<BoardSnapshotSchema> snapshotsSchema =
                mongoTemplate.find(snapshotQuery, BoardSnapshotSchema.class, "kafka");

        // Map game session ids to game session schema and snapshot schema:
        Map<String, GameSessionSchema> sessionsSchemaMap =
                sessionsSchema.stream().collect(Collectors.toMap(GameSessionSchema::getGameSessionId, s -> s));

        Map<String, List<PlayerEventSchema>> eventsSchemaMap =
                eventsSchema.stream().collect(Collectors.groupingBy(PlayerEventSchema::getGameSessionId));

        for (String sessionId : sessionIds) {
            List<PlayerEventSchema> playerEventsSchemaInCurrentSession =
                    eventsSchemaMap.getOrDefault(sessionId, Collections.emptyList());
            // Sometimes when data are just generated, there's NPE for levelResult while building
            // ImmutableTrainingSampleDto, better to check if levelResult exists in each game session before updating
            // checkPointRepository, even if one of the gameSessions in the current BATCH has no LevelResult yet, the
            // whole BATCH will fail and system will retry it at that time all LevelResult should be ready:
            boolean hasLevelResult = playerEventsSchemaInCurrentSession.stream()
                    .anyMatch(e -> e instanceof PlayerEventSchema.LevelResultSchema);
            logger.debug("if hasLevelResult is {}", hasLevelResult);

            if (!hasLevelResult) {
                logger.warn("Current batch contains incomplete data. Aborting batch to retry later.");
                throw new RuntimeException("Incomplete data found in batch for session: " + sessionId);
            }
        }

        /* For debug:
        List<PlayerEventSchema> var = eventsSchemaMap.get("23455011-dfa2-4b10-b96e-e9af94c832bc");
        Optional<PlayerEventSchema> comboCombined = var.stream()
                        .filter(e -> e.getPlayerEventType().equals(PlayerEventType.COMBO_COMBINED))
                        .findFirst();
        logger.debug("comboCombinedSchema from eventsSchemaMap is {}", comboCombined.orElse(null));
        Optional<PlayerEventSchema> specialCandyMatched = var.stream()
                .filter(e -> e.getPlayerEventType().equals(PlayerEventType.SPECIAL_CANDY_MATCHED))
                .findFirst();
        logger.debug("specialCandyMatchedSchema from eventsSchemaMap is {}", specialCandyMatched.orElse(null));
        */

        Map<String, List<BoardSnapshotSchema>> snapshotsSchemaMap =
                snapshotsSchema.stream().collect(Collectors.groupingBy(BoardSnapshotSchema::getGameSessionId));

        buildSaveAndExport(sessionsSchemaMap, eventsSchemaMap, snapshotsSchemaMap);
    }

    // Merge, Build, Save and Export:
    private void buildSaveAndExport(
            Map<String, GameSessionSchema> sessionsSchemaMap,
            Map<String, List<PlayerEventSchema>> eventsSchemaMap,
            Map<String, List<BoardSnapshotSchema>> snapshotsSchemaMap) {

        // Initialize a list to save the built dtos:
        List<TrainingSampleDto> builtSampleDtos = new ArrayList<>();

        if (sessionsSchemaMap != null && eventsSchemaMap != null && snapshotsSchemaMap != null) {
            List<TrainingSampleDto> sampleDtos =
                    mergeSchemasAndConvertToDtos(sessionsSchemaMap, eventsSchemaMap, snapshotsSchemaMap);
            logger.debug("{} sample dtos are merged", sampleDtos.size());

            for (TrainingSampleDto dto : sampleDtos) {
                // Get the sampling Map which is {moveMade, itsIndex} at three phases for each game session,
                // QUARTER(0.25), HALF(0.5) and THREE_QUARTER(0.75), see Sampling.java for details:
                Map<Integer, Integer> samplingPoints = getSamplingTakenPoints(dto);
                // Iterate each Entry<> of the Map<>:
                for (Map.Entry<Integer, Integer> entry : samplingPoints.entrySet()) {

                    // Get the current samplePoint Map:
                    Map<Integer, Integer> samplePoint = Map.of(entry.getKey(), entry.getValue());

                    // Use the current samplePoint to build vectors of the current dto, max. 3 data points/vectors
                    // for each if it has gone to that far;
                    // Only one samplePoint is passed to build sampleDto :
                    TrainingSampleDto builtSampleDto = buildSampleDto(dto, samplePoint);
                    builtSampleDtos.add(builtSampleDto);
                }
                logger.debug("{} sampleDtos are built and saved", builtSampleDtos.size());
            }
        }
        saveTrainingSamples(builtSampleDtos);
        logger.debug("{} builtSampleDtos are saved", builtSampleDtos);
        exportToCsv(builtSampleDtos);
    }

    // Use ObjectMapper to convert the Document into the correct subclass of PlayerEventSchema:
    private <T> T convertDocumentToObject(Document doc, Class<T> targetClass) {
        // Manually convert the data type of "_id" from ObjectId to String before read by Jackson:
        ObjectId objectId = doc.getObjectId("_id");
        if (objectId != null) {
            doc.put("_id", objectId.toHexString());
        }

        // Convert all camelCase keys to snake_case recursively before mapping:
        Document rawSnakeCaseDoc = convertKeysToSnakeCase(doc);

        // Use ObjectMapper to convert the Document into the Java object:
        return mapper.convertValue(rawSnakeCaseDoc, targetClass);
    }

    private void updateCheckpointRepository(Instant getDataSinceInstant) {

        long lastProcessedTimestamp = getDataSinceInstant.toEpochMilli();

        checkpointRepository.save(Checkpoint.Builder.newBuilder()
                .withId("default")
                .withLastProcessedTimestamp(lastProcessedTimestamp)
                .build());
    }

    private List<TrainingSampleDto> mergeSchemasAndConvertToDtos(
            Map<String, GameSessionSchema> sessionsSchemaMap,
            Map<String, List<PlayerEventSchema>> eventsSchemaMap,
            Map<String, List<BoardSnapshotSchema>> snapshotsSchemaMap) {

        List<TrainingSampleDto> sampleDtos = new ArrayList<>();

        for (String gameSessionId : sessionsSchemaMap.keySet()) {

            GameSessionSchema currentSessionSchema = sessionsSchemaMap.get(gameSessionId);

            // Each gameSessionId map to a list of playerEventSchema, get the list or an empty list:
            List<PlayerEventSchema> eventsSchemaInCurrentSession =
                    eventsSchemaMap.getOrDefault(gameSessionId, Collections.emptyList());

            List<BoardSnapshotSchema> snapshotsSchemaInCurrentSession =
                    snapshotsSchemaMap.getOrDefault(gameSessionId, Collections.emptyList());

            // Pull the current levelSchema from MongoDB:
            int curLevel = currentSessionSchema.getLevel();
            Query levelQuery = Query.query(
                    Criteria.where("level").is(curLevel).and("_class").is("LevelSchema"));

            Document rawDocument = mongoTemplate.findOne(levelQuery, Document.class, "kafka");

            if (rawDocument != null) {
                LevelSchema levelSchema = convertDocumentToObject(rawDocument, LevelSchema.class);

                // Sort eventsSchemaInCurrentSession before iteration:
                eventsSchemaInCurrentSession.sort(getPlayerEventSchemaComparator());

                // Initialize a sorted list for snapshotsSchema:
                List<BoardSnapshotSchema> snapshotsSchemaInCurrentSessionSorted = new ArrayList<>();

                // Match each playerEventSchema (sorted) to its boardSnapshotSchema:
                for (PlayerEventSchema eventSchema : eventsSchemaInCurrentSession) {

                    if (eventSchema != null) {
                        // BoardSnapshot is only taken for Level_Start and Move_Made events, filter out other events in
                        // order to keep the data clean:
                        if (eventSchema.getPlayerEventType() == PlayerEventType.LEVEL_START
                                || eventSchema.getPlayerEventType() == PlayerEventType.MOVE_MADE) {

                            // eventsSchemaInCurrentSession is sorted so that snapshotSchemaMatched is also sorted:
                            BoardSnapshotSchema snapshotSchemaMatched = findNearestSnapshotForCurrentPlayerEvent(
                                    eventSchema, snapshotsSchemaInCurrentSession);

                            // Add the sorted snapshotsSchema in the list:
                            snapshotsSchemaInCurrentSessionSorted.add(snapshotSchemaMatched);
                        }
                    }
                }

                // All four types of schemas are ready to be converted to trainingSampleDtos:
                if (levelSchema != null && snapshotsSchemaInCurrentSession != null) {

                    TrainingSampleDto sampleDto = SchemaToTrainingSampleDto.fromSchemaToTrainingSampleDto(
                            levelSchema,
                            currentSessionSchema,
                            eventsSchemaInCurrentSession,
                            snapshotsSchemaInCurrentSessionSorted);

                    /* For debug:

                    int count = 0;
                    if (!sampleDto.getSpecialCandyMatched().keySet().isEmpty()) {
                        count++;
                    }
                    logger.debug("{} specialCandyMatched isn't empty", count);
                    if (!sampleDto.getComboCombined().keySet().isEmpty()) {
                        count++;
                    }
                    logger.debug("{} comboCombined isn't empty", count);
                    if (!sampleDto.getBoosterUsed().keySet().isEmpty()) {
                        count++;
                    }
                    logger.debug("{} boosterUsed isn't empty", count);

                    if (sampleDto.getScore() != -1) {
                        count++;
                    }
                    logger.debug("{} score isn't -1", count);
                    */

                    // Add each sampleDto to the list:
                    sampleDtos.add(sampleDto);
                }
            } else {
                logger.warn("Current levelSchema of level {} is not found.", curLevel);
            }
        }
        logger.debug("one of the sampleDto: {}", sampleDtos.stream().limit(1).toList());
        return sampleDtos;
    }

    // Used to sort playerEventsSchema before sending to SchemaToTrainingSampleDto Class:
    private static final Map<PlayerEventType, Integer> PLAYER_EVENT_TYPE_ORDER = Map.ofEntries(
            Map.entry(PlayerEventType.LEVEL_START, 1),
            Map.entry(PlayerEventType.MOVE_MADE, 2),
            Map.entry(PlayerEventType.SPECIAL_CANDY_MATCHED, 3),
            Map.entry(PlayerEventType.COMBO_COMBINED, 4),
            Map.entry(PlayerEventType.BOOSTER_USED, 5),
            Map.entry(PlayerEventType.LIVES_LOST, 6),
            Map.entry(PlayerEventType.LIVES_RECHARGED, 7),
            Map.entry(PlayerEventType.LEVEL_RESULT, 8),
            Map.entry(PlayerEventType.SCORE_GAINED, 9),
            Map.entry(PlayerEventType.STAR_GAINED, 10),
            Map.entry(PlayerEventType.LEVEL_END, 11));

    // Create a Comparator that sorts PlayerEventSchema objects first by the playerEvent timestamp, and then by
    // a custom chronological PlayerEventType order:
    private static Comparator<PlayerEventSchema> getPlayerEventSchemaComparator() {
        return (event1, event2) -> {

            // Primary Sort: by timestamp：

            // Convert long to Long before comparing:
            Long timestamp1 = event1.getTimestamp();
            Long timestamp2 = event2.getTimestamp();

            int timestampCompare = timestamp1.compareTo(timestamp2);

            if (timestampCompare != 0) {
                return timestampCompare;
            }

            // Otherwise, the two events being compared are synchronous,
            // so a Secondary Sort is necessary: by PlayerEventType Order:

            Integer order1 = PLAYER_EVENT_TYPE_ORDER.getOrDefault(event1.getPlayerEventType(), Integer.MAX_VALUE);
            Integer order2 = PLAYER_EVENT_TYPE_ORDER.getOrDefault(event2.getPlayerEventType(), Integer.MAX_VALUE);

            return order1.compareTo(order2);
        };
    }

    // BoardSnapshot is only taken for Level_Start and Move_Made events, mind to filter out other events before
    // calling this function in order to keep the data clean:
    private BoardSnapshotSchema findNearestSnapshotForCurrentPlayerEvent(
            PlayerEventSchema eventSchema, List<BoardSnapshotSchema> snapshotsSchema) {

        if (snapshotsSchema.isEmpty()) {
            return null;
        }
        return snapshotsSchema.stream()
                .min(Comparator.comparingLong(s -> Math.abs(eventSchema.getTimestamp() - s.getTimestamp())))
                .orElse(null);
    }

    // Queries to get schemas from MongoDB are varied depending on whether it's the first run:
    // When first run: use .gte() in order to include the first data, .gt() otherwise:
    private Criteria getTimeCriteria(Instant time, boolean isFirstRun) {
        Criteria criteria = Criteria.where("startTime");
        if (isFirstRun) {
            return criteria.gte(time);
        } else {
            return criteria.gt(time);
        }
    }

    private Document convertKeysToSnakeCase(Document document) {
        Document snakeCaseDocument = new Document();
        for (Map.Entry<String, Object> entry : document.entrySet()) {
            String camelCaseKey = entry.getKey();
            Object value = entry.getValue();

            // Convert key: camelCase to snake_case
            // This regex/replacement is for converting camelCase to snake_case:
            String snakeCaseKey =
                    camelCaseKey.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();

            if (value instanceof Document) {
                // Recursively convert nested documents:
                value = convertKeysToSnakeCase((Document) value);
            } else if (value instanceof List) {
                // Convert items in lists
                List<?> list = (List<?>) value;
                List<Object> snakeCaseList = new ArrayList<>();
                for (Object item : list) {
                    if (item instanceof Document) {
                        snakeCaseList.add(convertKeysToSnakeCase((Document) item));
                    } else {
                        snakeCaseList.add(item);
                    }
                }
                value = snakeCaseList;
            }
            snakeCaseDocument.put(snakeCaseKey, value);
        }
        return snakeCaseDocument;
    }

    // Below functions work for building training samples and exporting:

    // Training samples are processed by FeatureBuilder:
    private TrainingSampleDto buildSampleDto(TrainingSampleDto dto, Map<Integer, Integer> samplingPoint) {

        logger.debug("current samplingPoint: {}", samplingPoint);

        List<Double> featuresVector = featureBuilder.buildFeaturesVector(dto, samplingPoint);
        Result levelResult = dto.getLevelResult();
        logger.debug("levelResult {}", levelResult);
        double label = levelResult == Result.WIN ? 1.0 : 0.0;
        logger.debug("{} featuresVector are built", featuresVector.size());
        logger.debug("label is {}", label);

        return ImmutableTrainingSampleDto.builder()
                .from(dto)
                .features(featuresVector)
                .label(label)
                .build();
    }

    private void exportToCsv(List<TrainingSampleDto> dtos) {
        try {
            trainingSampleExporter.exportToCsv(dtos, fullPath);
        } catch (Exception exception) {
            logger.error("Failed to export to .csv", exception);
            // Ensure export failures actually stop the process: besides the exception thrown at try-catch in
            // getBuildAndExport(), re-throw the exception so that catch block sees it and the checkpoint is NOT
            // updated for this failed batch:
            throw new RuntimeException(".csv file export failed, aborting current batch.", exception);
        }
    }

    // Build a map for three sampling taking points, which is {moveMade, itsIndex} at three phases for each game
    // session, QUARTER(0.25), HALF(0.5) and THREE_QUARTER(0.75), see Sampling.java for details:
    private static Map<Integer, Integer> getSamplingTakenPoints(TrainingSampleDto dto) {

        // A Hashmap will help take care of the duplicate keys in case that totalMovesMade is quite small so that
        // (int) 0.25, 0.5 or 0.75 of the totalMovesMade might be the same, e.g. totalMovesMade is 2:
        Map<Integer, Integer> samplingPoints = new HashMap<>();

        int totalMovesMade = dto.getMoveMadeList().size() - 1;
        logger.debug("totalMovesMade of the current dto: {}", totalMovesMade);

        List<Integer> moveMadeList = dto.getMoveMadeList();

        // moveMadeList starts from moveMade 0, so in the map moveMade and itsIndex will be the same, e.g. {2, 2}:
        int moveMadeQuarter = (int) (totalMovesMade * Sampling.QUARTER.getSampling());
        samplingPoints.put(moveMadeQuarter, moveMadeList.indexOf(moveMadeQuarter));

        int moveMadeHalf = (int) (totalMovesMade * Sampling.HALF.getSampling());
        samplingPoints.put(moveMadeHalf, moveMadeList.indexOf(moveMadeHalf));

        int moveMadeThreeQuarter = (int) (totalMovesMade * Sampling.THREE_QUARTER.getSampling());
        samplingPoints.put(moveMadeThreeQuarter, moveMadeList.indexOf(moveMadeThreeQuarter));
        return samplingPoints;
    }

    // Below functions work for CRUD:

    // Save model in MongoDB:
    public TrainingSampleDto saveTrainingSample(TrainingSampleDto dtoBuilt) {
        TrainingSample modelBuilt = convertToTrainingSample(dtoBuilt);
        TrainingSample modelSaved = featureRepository.save(modelBuilt);
        return convertToTrainingSampleDto(modelSaved);
    }

    // Save models in MongoDB at one go:
    public List<TrainingSampleDto> saveTrainingSamples(List<TrainingSampleDto> dtosBuilt) {
        return dtosBuilt.stream().map(this::saveTrainingSample).collect(Collectors.toList());
    }

    public TrainingSampleDto getTrainingSampleByGameSessionId(String gameSessionId) {
        return featureRepository
                .findByGameSessionId(gameSessionId)
                .map(this::convertToTrainingSampleDto)
                .orElseThrow(() -> TrainingSampleNotFoundException.byGameSessionId(gameSessionId));
    }

    public TrainingSampleDto getTrainingSampleByLevel(int level) {
        return featureRepository
                .findByLevel(level)
                .map(this::convertToTrainingSampleDto)
                .orElseThrow(() -> TrainingSampleNotFoundException.byLevel(level));
    }

    public TrainingSampleDto convertToTrainingSampleDto(TrainingSample model) {
        return ImmutableTrainingSampleDto.builder()
                .gameSessionId(model.getGameSessionId())
                .playerId(model.getPlayerId())
                .level(model.getLevel())
                .levelType(model.getLevelType())
                .levelObjective(model.getLevelObjective())
                .moveLimit(model.getMoveLimit())
                .targetScoreToGainStar(model.getTargetScoreToGainStar())
                .hasBooster(model.isHasBooster())
                .hasBlocker(model.isHasBlocker())
                .startTime(model.getStartTime())
                .endTime(model.getEndTime())
                .totalMovesMade(model.getTotalMovesMade())
                .moveMadeList(model.getMoveMadeList())
                .timestampList(model.getTimestampList())
                .playerEventTypeList(model.getPlayerEventTypeList())
                .specialCandyMatchedList(model.getSpecialCandyMatchedList())
                .comboCombinedList(model.getComboCombinedList())
                .boosterUsedList(model.getBoosterUsedList())
                .score(model.getScore())
                .star(model.getStar())
                .objectiveProgressList(model.getObjectiveProgressList())
                .levelResult(model.getLevelResult())
                .features(model.getFeatures())
                .label(model.getLabel())
                .build();
    }

    public TrainingSample convertToTrainingSample(TrainingSampleDto dto) {
        return TrainingSample.Builder.newBuilder()
                .withGameSessionId(dto.getGameSessionId())
                .withPlayerId(dto.getPlayerId())
                .withLevel(dto.getLevel())
                .withLevelType(dto.getLevelType())
                .withLevelObjective(dto.getLevelObjective())
                .withMoveLimit(dto.getMoveLimit())
                .withTargetScoreToGainStar(dto.getTargetScoreToGainStar())
                .withHasBooster(dto.hasBooster())
                .withHasBlocker(dto.hasBlocker())
                .withStartTime(dto.getStartTime())
                .withEndTime(dto.getEndTime())
                .withTotalMovesMade(dto.getTotalMovesMade())
                .withMoveMadeList(dto.getMoveMadeList())
                .withTimestampList(dto.getTimestampList())
                .withPlayerEventTypeList(dto.getPlayerEventTypeList())
                .withSpecialCandyMatchedList(dto.getSpecialCandyMatchedList())
                .withComboCombinedList(dto.getComboCombinedList())
                .withBoosterUsedList(dto.getBoosterUsedList())
                .withScore(dto.getScore())
                .withStar(dto.getStar())
                .withObjectiveProgressList(dto.getObjectiveProgressList())
                .withLevelResult(dto.getLevelResult())
                .withFeatures(dto.getFeatures())
                .withLabel(dto.getLabel())
                .build();
    }
}
