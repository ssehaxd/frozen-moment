package com.example.frozenmoment.command;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CommandFilterTest {
	@ParameterizedTest
	@ValueSource(strings = {"frozenmoment end", "frozenmoment", "/frozenmoment end", "  frozenmoment end  "})
	void allowsTheEndCommand(String command) {
		assertTrue(CommandFilter.isAllowedWhileFrozen(command));
	}

	@ParameterizedTest
	@ValueSource(strings = {"tp @s 0 100 0", "gamemode creative", "kill", "effect give @s instant_health", "frozenmomentx end", "", "say frozenmoment"})
	void blocksEverythingElse(String command) {
		assertFalse(CommandFilter.isAllowedWhileFrozen(command));
	}

	@Test
	void isCaseSensitiveLikeBrigadier() {
		assertFalse(CommandFilter.isAllowedWhileFrozen("FrozenMoment end"));
	}
}
