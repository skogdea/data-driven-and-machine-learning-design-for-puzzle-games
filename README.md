# data-driven-and-machine-learning-design-for-puzzle-games

## Why This Project Matters
Modern mobile games operate as online services evolving through LiveOps analytics, fundamentally, which is to leverage real gameplay data and machine learning to validate design decisions in order to iteratively optimize live games after launch. Game revenue is directly tied to how well you analyse and act on LiveOps data, with a robust data infrastructure as the cornerstone. This project architects such an infrastructure, demonstrating how to integrate between a Java-based game backend and a dedicated ML service for real-time inference in a scalable way, which translates gameplay data into actionable win-prediction metrics for validating level design.
 
## Key Features
- Gameplay data generation
- Win prediction
- API for querying gameplay telemetry
- Feature Importance Visualization: heatmap

## Technical Stack and Language
- Framework: Spring Boot
- Database: Spring Data MongoDB
- Spring-Kafka, FlaskAPI, Docker, sklearn, xgboost, pandas, matplotlib and GitHub Actions
- Java, Python

## Architecture and Data Flow
![Module Architecture](docs/module-architecture.png "Module Architecture")
![Data Flow](docs/data-flow.png "Data Flow")

## Data Modelling
Raw Gameplay Data:
- Entities: Level, Player, GameSession, PlayerEvent, BoardSnapshot
- Generation Pipeline: Level & Player → GameSession → PlayerEvent → BoardSnapshot
- Contract: Schema of Above Entities:
  - Used for: both sides validation
    - Kafka Producer validates raw gameplay data before send it to Topic
    - Kafka Consumer validates before persistence

Feature Pipeline:
- Entity: TrainingSample
    - Used for Feature generation for ML
- Contract: FeatureSchema.json
  - Used as Feature Store

## Machine Learning
- Model Type: XGBoost
- Input Features: 
  - Raw Input Features: level, levelType, levelObjectiveAmount, hasBooster, hasBlocker, moveLimit, moveMade, specialCandyMatchedAmount, comboCombinedAmount, boosterUsedAmount, objectiveProgressAmount
  - Synthetic Features: moveProgress, objectiveProgressRatio
- Model Output:
  - Win Prediction, Win Probability, Feature Version, Model Version
- Showcase:
  - Before, the following points need to be clarified:
    - Model_v1 showed a “too good to be true” result in the several rounds of the training, unusually high performance (Accuracy ≈ 0.99).
    - Further analysis revealed data leakage. This project is intentionally for integrating end-to-end ML service with backend. Model accuracy will be improved in the future.

![Model Evaluation Showcase](docs/model-evaluation-showcase.png "Model Evaluation Showcase")
image1: Model Evaluation

![Classification Report Showcase](docs/classification-report-showcase.png "Classification Report Showcase")
image2: Classification Report

![Feature Importance Showcase](docs/feature-importance-showcase.png "Feature Importance Showcase")
image3: Feature Importance

![Feature Importance Heatmap Showcase](docs/feature-importance-heatmap-showcase.png "Feature Importance Heatmap Showcase")
image4: Feature Importance Heatmap

![Online Inference Showcase](docs/online-inference-showcase.png "Online Inference Showcase")
image5: Online Inference

## 🐣 Getting Started
### Prerequisites
- JDK 17
- Python 3.13

### Setup
- Clone the Repository
```bash
> git clone https://github.com/skogdea/data-driven-and-machine-learning-design-for-puzzle-games.git
```  
- Use Docker to Deploy Mongodb and Kafka
```bash
> docker-compose up -d 
```
- Prepare the Python environment:
  - Install dependencies and set up environment variables
```bash
> sudo apt-get update
> python3 -m pip install -r ml_service/requirements.txt
> cp .env.example .env
```
- edit your .env file with your specific information, like IP address and etc

## Project Contribution
Feel free to submit issues and pull requests to help improve this project.
