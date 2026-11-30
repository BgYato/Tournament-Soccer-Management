package com.bgyato.tournament_soccer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TournamentSoccerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TournamentSoccerApplication.class, args);
    }
}
