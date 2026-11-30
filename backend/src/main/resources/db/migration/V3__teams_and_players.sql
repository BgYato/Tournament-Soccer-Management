CREATE TABLE teams (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    tournament_id  BIGINT       NOT NULL,
    name           VARCHAR(80)  NOT NULL,
    short_name     VARCHAR(4)   NOT NULL,
    color          VARCHAR(7),
    delegate_name  VARCHAR(120),
    delegate_phone VARCHAR(30),
    created_at     TIMESTAMP(6) NOT NULL,
    updated_at     TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_teams PRIMARY KEY (id),
    CONSTRAINT uk_teams_tournament_name UNIQUE (tournament_id, name),
    CONSTRAINT fk_teams_tournament FOREIGN KEY (tournament_id) REFERENCES tournaments (id) ON DELETE CASCADE
);

CREATE TABLE players (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    team_id         BIGINT       NOT NULL,
    first_name      VARCHAR(60)  NOT NULL,
    last_name       VARCHAR(60)  NOT NULL,
    document_number VARCHAR(20)  NOT NULL,
    shirt_number    INT          NOT NULL,
    position        VARCHAR(20),
    birth_date      DATE,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP(6) NOT NULL,
    updated_at      TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_players PRIMARY KEY (id),
    CONSTRAINT uk_players_team_shirt UNIQUE (team_id, shirt_number),
    CONSTRAINT fk_players_team FOREIGN KEY (team_id) REFERENCES teams (id) ON DELETE CASCADE
);

CREATE INDEX ix_players_document ON players (document_number);
