package com.bgyato.tournament_soccer.services.scheduling;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

import com.bgyato.tournament_soccer.services.scheduling.RoundRobinScheduler.Pairing;

class RoundRobinSchedulerTest {

    private static List<Integer> teams(int n) {
        return IntStream.rangeClosed(1, n).boxed().toList();
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 4, 5, 6, 7, 8, 11, 16})
    void everyPairMeetsExactlyOnceAndNobodyPlaysTwicePerRound(int n) {
        List<Pairing<Integer>> fixture = RoundRobinScheduler.schedule(teams(n), false, new Random(n));

        assertThat(fixture).hasSize(n * (n - 1) / 2);
        Set<Set<Integer>> pairs = new HashSet<>();
        Map<Integer, Set<Integer>> playingByRound = new HashMap<>();
        for (Pairing<Integer> p : fixture) {
            assertThat(p.home()).isNotEqualTo(p.away());
            assertThat(pairs.add(Set.of(p.home(), p.away()))).as("repeated pair").isTrue();
            Set<Integer> playing = playingByRound.computeIfAbsent(p.round(), r -> new HashSet<>());
            assertThat(playing.add(p.home()) && playing.add(p.away())).as("team twice in a round").isTrue();
        }
        int expectedRounds = n % 2 == 0 ? n - 1 : n;
        assertThat(playingByRound).hasSize(expectedRounds);
    }

    @Test
    void homeGamesAreBalanced() {
        List<Pairing<Integer>> fixture = RoundRobinScheduler.schedule(teams(8), false, new Random(1));
        Map<Integer, Integer> home = new HashMap<>();
        fixture.forEach(p -> home.merge(p.home(), 1, Integer::sum));
        // 7 games each: 3 or 4 at home.
        assertThat(home.values()).allSatisfy(h -> assertThat(h).isBetween(3, 4));
    }

    @Test
    void doubleRoundMirrorsTheFirstLeg() {
        List<Pairing<Integer>> fixture = RoundRobinScheduler.schedule(teams(4), true, new Random(3));
        assertThat(fixture).hasSize(12);
        Set<List<Integer>> directed = new HashSet<>();
        fixture.forEach(p -> assertThat(directed.add(List.of(p.home(), p.away()))).isTrue());
        assertThat(fixture.stream().mapToInt(Pairing::round).max().orElseThrow()).isEqualTo(6);
    }

    @Test
    void needsTwoTeams() {
        assertThatThrownBy(() -> RoundRobinScheduler.schedule(teams(1), false, new Random()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
