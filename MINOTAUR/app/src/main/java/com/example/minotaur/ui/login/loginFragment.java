package com.example.minotaur.ui.login;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;

import com.example.minotaur.R;
import com.example.minotaur.network.supabaseClient;

import org.json.JSONObject;

public class loginFragment extends Fragment {

    private EditText etEmail, etPassword;
    private CheckBox chkRemember;
    private Button btnLogin;
    private TextView tvSignupRedirect, tvForgotPassword;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etEmail = view.findViewById(R.id.Email);
        etPassword = view.findViewById(R.id.Password);
        chkRemember = view.findViewById(R.id.checkRemember);
        btnLogin = view.findViewById(R.id.btLogin);
        tvSignupRedirect = view.findViewById(R.id.SignupRedirect);
        tvForgotPassword = view.findViewById(R.id.ForgotPassword);

        btnLogin.setOnClickListener(v -> loginUser());
        tvSignupRedirect.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_loginFragment_to_signupFragment)
        );
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return;
        }

        new Thread(() -> {
            supabaseClient.SupabaseResponse res = supabaseClient.login(email, password);

            if (res.success && res.data != null) {
                try {
                    String accessToken = res.data.getString("access_token");
                    JSONObject user = res.data.getJSONObject("user");
                    String userId = user.getString("id");
                    String userEmail = user.getString("email");

                    // Save tokens for later
                    SharedPreferences prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE);
                    prefs.edit()
                            .putString("access_token", accessToken)
                            .putString("user_id", userId)
                            .apply();

                    // 🔹 Now check if profile exists
                    supabaseClient.SupabaseResponse profileRes =
                            supabaseClient.getProfile(accessToken, userId);

                    if (profileRes.success && profileRes.dataArray != null && profileRes.dataArray.length() > 0) {
                        // Profile exists → go to profile
                        requireActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Login Successful 🎉", Toast.LENGTH_SHORT).show();
                            Toast.makeText(getContext(), "Login Successful 🎉", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(requireContext(), com.example.minotaur.ui.profile.EditProfileActivity.class);
                            startActivity(intent);
                            requireActivity().finish();                        });
                    } else {
                        // Profile not found → create it
                        supabaseClient.SupabaseResponse createRes =
                                supabaseClient.createProfile(userId, userEmail, "New User", 0.0, accessToken);

                        requireActivity().runOnUiThread(() -> {
                            if (createRes.success) {
                                Toast.makeText(getContext(), "Profile created ✅", Toast.LENGTH_SHORT).show();
                                Toast.makeText(getContext(), "Login Successful 🎉", Toast.LENGTH_SHORT).show();
                                NavHostFragment.findNavController(this).navigate(R.id.nav_profile);
                            } else {
                                Toast.makeText(getContext(), "Profile creation failed: " + createRes.error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                } catch (Exception e) {
                    requireActivity().runOnUiThread(() ->
                            Toast.makeText(getContext(), "Parse Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
                }
            } else {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Login Failed: " + res.error, Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }
}
