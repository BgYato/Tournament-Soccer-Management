package com.bgyato.tournament_soccer.models.enums;

public enum MatchEventType {
    GOAL,
    /** Scored by a player into their own goal: counts for the opponent. */
    OWN_GOAL,
    YELLOW_CARD,
    RED_CARD
}
