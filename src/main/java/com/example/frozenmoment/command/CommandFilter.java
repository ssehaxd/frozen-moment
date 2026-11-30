package com.example.frozenmoment.command;

public final class CommandFilter {
	private CommandFilter() {
	}

	public static boolean isAllowedWhileFrozen(String command) {
		String trimmed = command.strip();
		if (trimmed.startsWith("/")) {
			trimmed = trimmed.substring(1);
		}

		int end = trimmed.indexOf(' ');
		String root = end < 0 ? trimmed : trimmed.substring(0, end);
		return root.equals(FrozenMomentCommands.ROOT);
	}
}
