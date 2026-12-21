package com.dustclient.seed;

import java.util.OptionalLong;

public final class SeedManager {
	private static volatile Long activeSeed;

	private SeedManager() {
	}

	public static void setSeed(long seed) {
		activeSeed = seed;
		SeedChat.send("Active world seed set to " + seed + ".");
	}

	public static OptionalLong getSeed() {
		Long seed = activeSeed;
		return seed == null ? OptionalLong.empty() : OptionalLong.of(seed);
	}
}
