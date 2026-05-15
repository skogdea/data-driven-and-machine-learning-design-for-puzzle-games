package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
@EnableScheduling
public class DataDrivenAndMachineLearningDesignForPuzzleGamesApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataDrivenAndMachineLearningDesignForPuzzleGamesApplication.class, args);
    }
}
