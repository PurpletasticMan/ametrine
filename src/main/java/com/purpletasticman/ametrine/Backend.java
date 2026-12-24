package com.purpletasticman.ametrine;

// Fill these in from your Supabase project (Project Settings > API).
// This is the publishable key, it is meant to be public. Never put a secret key here.
public final class Backend {
	public static final String URL = "https://ezzggkyeatrtkcwignom.supabase.co";
	public static final String ANON_KEY = "sb_publishable_dnCE4xof6Jf2b_TD79ks0Q_aatcCqPu";

	// invite link of your Discord server, shown next to the link code (leave empty to hide it)
	public static final String DISCORD_INVITE = "https://discord.gg/f43fdajm4w";

	private Backend() {
	}

	public static boolean configured() {
		return !URL.isBlank() && !ANON_KEY.isBlank();
	}
}
