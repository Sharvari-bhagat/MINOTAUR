package com.example.minotaur.ui.profile;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.minotaur.MainActivity;
import com.example.minotaur.R;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etName, etTagline, etPhone, etLinks;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_edit_profile);

        etName = findViewById(R.id.et_edit_name);
        etTagline = findViewById(R.id.et_stock_name);
        etPhone = findViewById(R.id.et_stock_symbol);
        etLinks = findViewById(R.id.et_stock_price);
        btnSave = findViewById(R.id.btn_save_profile);

        // Load saved values if available
        SharedPreferences prefs = getSharedPreferences("profile_local", Context.MODE_PRIVATE);
        etName.setText(prefs.getString("name", ""));
        etTagline.setText(prefs.getString("tagline", ""));
        etPhone.setText(prefs.getString("phone", ""));
        etLinks.setText(prefs.getString("links", ""));

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        String name = etName.getText().toString();
        String tagline = etTagline.getText().toString();
        String phone = etPhone.getText().toString();
        String links = etLinks.getText().toString();

        SharedPreferences prefs = getSharedPreferences("profile_local", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("name", name)
                .putString("tagline", tagline)
                .putString("phone", phone)
                .putString("links", links)
                .apply();

        Toast.makeText(this, "Profile updated ✅", Toast.LENGTH_SHORT).show();

        // Redirect to MainActivity → ProfileFragment
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("openFragment", "profile");
        startActivity(intent);

        finish(); // Close EditProfileActivity
    }
}
