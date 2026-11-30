package com.bgyato.tournament_soccer.services.scheduling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Round-robin fixture using the circle method: one team stays fixed while the rest rotate.
 * With an odd number of teams a "bye" slot is added, so one team rests each round.
 * Home/away alternates so every team gets a balanced share of home games.
 */
public final class RoundRobinScheduler {

    public record Pairing<T>(int round, T home, T away) {
    }

    private RoundRobinScheduler() {
    }

    public static <T> List<Pairing<T>> schedule(List<T> teams, boolean doubleRound, Random random) {
        if (teams.size() < 2) {
            throw new IllegalArgumentException("At least two teams are needed");
        }
        List<T> slots = new ArrayList<>(teams);
        Collections.shuffle(slots, random);
        if (slots.size() % 2 == 1) {
            slots.add(null); // bye
        }
        int n = slots.size();
        int rounds = n - 1;
        List<Pairing<T>> firstLeg = new ArrayList<>();

        for (int r = 0; r < rounds; r++) {
            for (int i = 0; i < n / 2; i++) {
                T a = slots.get(i);
                T b = slots.get(n - 1 - i);
                if (a == null || b == null) {
                    continue; // the other team rests
                }
                // Alternate the fixed team's venue every round; for the others alternate by position.
                boolean swap = i == 0 ? r % 2 == 1 : i % 2 == 1;
                firstLeg.add(swap ? new Pairing<>(r + 1, b, a) : new Pairing<>(r + 1, a, b));
            }
            // Rotate every slot except the first one.
            slots.add(1, slots.remove(n - 1));
        }

        List<Pairing<T>> all = new ArrayList<>(firstLeg);
        if (doubleRound) {
            for (Pairing<T> p : firstLeg) {
                all.add(new Pairing<>(p.round() + rounds, p.away(), p.home()));
            }
        }
        return all;
    }
}
