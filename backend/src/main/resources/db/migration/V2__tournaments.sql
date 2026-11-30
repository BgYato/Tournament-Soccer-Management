CREATE TABLE tournaments (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    organizer_id BIGINT       NOT NULL,
    name         VARCHAR(120) NOT NULL,
    slug         VARCHAR(140) NOT NULL,
    modality     VARCHAR(20)  NOT NULL,
    format       VARCHAR(30)  NOT NULL,
    status       VARCHAR(20)  NOT NULL,
    venue        VARCHAR(160),
    start_date   DATE,
    created_at   TIMESTAMP(6) NOT NULL,
    updated_at   TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_tournaments PRIMARY KEY (id),
    CONSTRAINT uk_tournaments_slug UNIQUE (slug),
    CONSTRAINT fk_tournaments_organizer FOREIGN KEY (organizer_id) REFERENCES users (id)
);

CREATE INDEX ix_tournaments_organizer ON tournaments (organizer_id);
