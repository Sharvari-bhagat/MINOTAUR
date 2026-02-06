package com.example.minotaur.ui.signup;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.minotaur.R;
import com.example.minotaur.network.supabaseClient;

public class signupFragment extends Fragment {

    private EditText etName, etEmail, etPassword;
    private Button btnSignup;
    private TextView loginRedirect;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_signup, container, false);

        etName = view.findViewById(R.id.et_username);
        etEmail = view.findViewById(R.id.et_email);
        etPassword = view.findViewById(R.id.et_password);
        btnSignup = view.findViewById(R.id.btn_signup);
        loginRedirect = view.findViewById(R.id.tv_login);

        btnSignup.setOnClickListener(v -> signupUser());
        loginRedirect.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_signupFragment_to_loginFragment)
        );

        return view;
    }

    private void signupUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            supabaseClient.SupabaseResponse res = supabaseClient.signup(email, password);

            if (res.success) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(),
                            "Signup successful! Please check your email to confirm before logging in.",
                            Toast.LENGTH_LONG).show();

                    // Navigate back to login
                    Navigation.findNavController(requireView())
                            .navigate(R.id.action_signupFragment_to_loginFragment);
                });
            } else {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Signup Failed: " + res.error, Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }
}
