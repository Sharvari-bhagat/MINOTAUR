package com.example.minotaur.network;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class supabaseClient {

    private static final String TAG = "SupabaseClient";

    private static final String SUPABASE_URL = "https://isyqqrqenckcjeyryixe.supabase.co";
    private static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImlzeXFxcnFlbmNrY2pleXJ5aXhlIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTg4MTcyMTIsImV4cCI6MjA3NDM5MzIxMn0.xUTL_M-TFe9AjWH7mUHJBGwog3rG0Sa_ZGwEwefoekA"; // ⚠️ replace with env-safe key

    public static class SupabaseResponse {
        public boolean success;
        public JSONObject data;
        public JSONArray dataArray;
        public String error;

        public SupabaseResponse(boolean success, JSONObject data, JSONArray dataArray, String error) {
            this.success = success;
            this.data = data;
            this.dataArray = dataArray;
            this.error = error;
        }
    }

    public static SupabaseResponse signup(String email, String password) {
        try {
            URL url = new URL(SUPABASE_URL + "/auth/v1/signup");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("apikey", SUPABASE_ANON_KEY);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            JSONObject body = new JSONObject();
            body.put("email", email);
            body.put("password", password);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.toString().getBytes());
            }

            return parseResponse(conn);

        } catch (Exception e) {
            Log.e(TAG, "Signup Error", e);
            return new SupabaseResponse(false, null, null, "Signup Error: " + e.getMessage());
        }
    }
    public static SupabaseResponse login(String email, String password) {
        try {
            URL url = new URL(SUPABASE_URL + "/auth/v1/token?grant_type=password");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("apikey", SUPABASE_ANON_KEY);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            JSONObject body = new JSONObject();
            body.put("email", email);
            body.put("password", password);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.toString().getBytes());
            }

            return parseResponse(conn);

        } catch (Exception e) {
            Log.e(TAG, "Login Error", e);
            return new SupabaseResponse(false, null, null, "Login Error: " + e.getMessage());
        }
    }

    public static SupabaseResponse getCurrentUser(String accessToken) {
        try {
            URL url = new URL(SUPABASE_URL + "/auth/v1/user");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("apikey", SUPABASE_ANON_KEY);
            conn.setRequestProperty("Authorization", "Bearer " + accessToken);

            return parseResponse(conn);

        } catch (Exception e) {
            Log.e(TAG, "GetCurrentUser Error", e);
            return new SupabaseResponse(false, null, null, "GetCurrentUser Error: " + e.getMessage());
        }
    }

    public static SupabaseResponse createProfile(String userId, String email, String fullName,
                                                 double walletBalance, String accessToken) {
        try {
            URL url = new URL(SUPABASE_URL + "/rest/v1/profiles");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("apikey", SUPABASE_ANON_KEY);
            conn.setRequestProperty("Authorization", "Bearer " + accessToken);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Prefer", "return=representation");
            conn.setDoOutput(true);

            JSONObject body = new JSONObject();
            body.put("id", userId);
            body.put("email", email);
            body.put("full_name", fullName);
            body.put("wallet_balance", walletBalance);
            body.put("stocks", new JSONArray()); // start with empty list

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.toString().getBytes());
            }

            return parseResponse(conn);

        } catch (Exception e) {
            Log.e(TAG, "CreateProfile Error", e);
            return new SupabaseResponse(false, null, null, "CreateProfile Error: " + e.getMessage());
        }
    }

    public static SupabaseResponse getProfile(String accessToken, String userId) {
        try {
            URL url = new URL(SUPABASE_URL + "/rest/v1/profiles?id=eq." + userId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("apikey", SUPABASE_ANON_KEY);
            conn.setRequestProperty("Authorization", "Bearer " + accessToken);
            conn.setRequestProperty("Accept", "application/json");

            return parseResponse(conn);

        } catch (Exception e) {
            Log.e(TAG, "GetProfile Error", e);
            return new SupabaseResponse(false, null, null, "GetProfile Error: " + e.getMessage());
        }
    }

    public static SupabaseResponse updateProfile(String userId, String accessToken,
                                                 String fullName, String avatarUrl,
                                                 JSONArray stocks, Double walletBalance) {
        try {
            URL url = new URL(SUPABASE_URL + "/rest/v1/profiles?id=eq." + userId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("PATCH");
            conn.setRequestProperty("apikey", SUPABASE_ANON_KEY);
            conn.setRequestProperty("Authorization", "Bearer " + accessToken);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Prefer", "return=representation");
            conn.setDoOutput(true);

            JSONObject body = new JSONObject();
            if (fullName != null) body.put("full_name", fullName);
            if (avatarUrl != null) body.put("avatar_url", avatarUrl);
            if (stocks != null) body.put("stocks", stocks);
            if (walletBalance != null) body.put("wallet_balance", walletBalance);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.toString().getBytes());
            }

            return parseResponse(conn);

        } catch (Exception e) {
            Log.e(TAG, "UpdateProfile Error", e);
            return new SupabaseResponse(false, null, null, "UpdateProfile Error: " + e.getMessage());
        }
    }

    private static SupabaseResponse parseResponse(HttpURLConnection conn) {
        try {
            int responseCode = conn.getResponseCode();
            BufferedReader reader;
            if (responseCode >= 200 && responseCode < 300) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            } else {
                reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
            }

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            Log.d(TAG, "HTTP " + responseCode + " → " + response);

            if (responseCode >= 200 && responseCode < 300) {
                String resStr = response.toString().trim();
                if (resStr.startsWith("[")) {
                    return new SupabaseResponse(true, null, new JSONArray(resStr), null);
                } else if (resStr.startsWith("{")) {
                    return new SupabaseResponse(true, new JSONObject(resStr), null, null);
                } else {
                    return new SupabaseResponse(true, null, null, null);
                }
            } else {
                return new SupabaseResponse(false, null, null, "HTTP " + responseCode + ": " + response);
            }

        } catch (Exception e) {
            Log.e(TAG, "ParseResponse Error", e);
            return new SupabaseResponse(false, null, null, "ParseResponse Error: " + e.getMessage());
        }
    }
}
