package com.niko.cit.config;

/**
 * Global configuration for Niko's CIT.
 * Future versions may load settings from a config file; for beta 1
 * sensible defaults are hard-coded.
 */
public final class CITConfig {
	private CITConfig() {
	}

	/** Whether name matching ignores case by default when not specified. */
	public static boolean defaultIgnoreCase = true;

	/** Whether to log every successful CIT match (debug only). */
	public static boolean logMatches = false;

	/** Maximum number of rules to keep in the match cache. */
	public static int matchCacheSize = 1024;
}
