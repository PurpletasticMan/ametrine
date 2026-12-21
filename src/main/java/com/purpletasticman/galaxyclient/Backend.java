package com.purpletasticman.galaxyclient;

// Fill these in from your Supabase project (Project Settings > API).
// The anon key is meant to be public. Never put the service_role key here.
public final class Backend {
	public static final String URL = "";
	public static final String ANON_KEY = "";

	private Backend() {
	}

	public static boolean configured() {
		return !URL.isBlank() && !ANON_KEY.isBlank();
	}
}
