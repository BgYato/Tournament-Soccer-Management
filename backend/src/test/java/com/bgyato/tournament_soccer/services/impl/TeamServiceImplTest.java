package com.bgyato.tournament_soccer.services.impl;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TeamServiceImplTest {

    @Test
    void derivesShortNameFromInitialsOrFirstLetters() {
        assertThat(TeamServiceImpl.deriveShortName("Rayo del Sur")).isEqualTo("RDS");
        assertThat(TeamServiceImpl.deriveShortName("Atlético")).isEqualTo("ATL");
        assertThat(TeamServiceImpl.deriveShortName("Real Ñandú FC Unidos")).isEqualTo("RNF");
        assertThat(TeamServiceImpl.deriveShortName("Z")).isEqualTo("ZX");
        assertThat(TeamServiceImpl.deriveShortName("!!")).isEqualTo("XX");
    }
}
