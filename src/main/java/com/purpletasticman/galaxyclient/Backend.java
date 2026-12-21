package com.purpletasticman.galaxyclient;

// Fill these in from your Supabase project (Project Settings > API).
// The anon key is meant to be public. Never put the service_role key here.
public final class Backend {
	public static final String URL = "https://ezzggkyeatrtkcwignom.supabase.co";
	public static final String ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImV6emdna3llYXRydGtjd2lnbm9tIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTc4MDM4MzgsImV4cCI6MjExMzM3OTgzOH0.gy6xJIBqVaGUJ2jnGiNcNG7EsJ8IEm7W3PESK1ZBH1s";

	private Backend() {
	}

	public static boolean configured() {
		return !URL.isBlank() && !ANON_KEY.isBlank();
	}
}
