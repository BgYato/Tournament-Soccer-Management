CREATE TABLE matches (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    tournament_id BIGINT       NOT NULL,
    round_number  INT          NOT NULL,
    home_team_id  BIGINT       NOT NULL,
    away_team_id  BIGINT       NOT NULL,
    scheduled_at  DATETIME,
    venue         VARCHAR(160),
    status        VARCHAR(20)  NOT NULL,
    home_score    INT,
    away_score    INT,
    created_at    TIMESTAMP(6) NOT NULL,
    updated_at    TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_matches PRIMARY KEY (id),
    CONSTRAINT fk_matches_tournament FOREIGN KEY (tournament_id) REFERENCES tournaments (id) ON DELETE CASCADE,
    CONSTRAINT fk_matches_home_team FOREIGN KEY (home_team_id) REFERENCES teams (id),
    CONSTRAINT fk_matches_away_team FOREIGN KEY (away_team_id) REFERENCES teams (id)
);

CREATE INDEX ix_matches_tournament_round ON matches (tournament_id, round_number);

CREATE TABLE match_events (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    match_id  BIGINT      NOT NULL,
    player_id BIGINT      NOT NULL,
    team_id   BIGINT      NOT NULL,
    type      VARCHAR(20) NOT NULL,
    event_minute INT,
    CONSTRAINT pk_match_events PRIMARY KEY (id),
    CONSTRAINT fk_match_events_match FOREIGN KEY (match_id) REFERENCES matches (id) ON DELETE CASCADE,
    CONSTRAINT fk_match_events_player FOREIGN KEY (player_id) REFERENCES players (id),
    CONSTRAINT fk_match_events_team FOREIGN KEY (team_id) REFERENCES teams (id)
);

CREATE INDEX ix_match_events_match ON match_events (match_id);
