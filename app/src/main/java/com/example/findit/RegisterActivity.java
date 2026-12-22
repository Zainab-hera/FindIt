/*
 * Projet : FindIt
 * Fichier : RegisterActivity.java
 * Description: Création de compte utilisateur et retour vers LoginActivity
 * Responsable: Zainab El Houbaibi
 */
package com.example.findit;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName;
    private EditText etRegisterEmail;
    private EditText etPhone;
    private EditText etRegisterPassword;
    private Button btnRegister;
    private TextView tvBackToLogin;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        etFullName = findViewById(R.id.etFullName);
        etRegisterEmail = findViewById(R.id.etRegisterEmail);
        etPhone = findViewById(R.id.etPhone);
        etRegisterPassword = findViewById(R.id.etRegisterPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnRegister.setOnClickListener(v -> {
            String fullName = etFullName.getText().toString().trim();
            String email = etRegisterEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String password = etRegisterPassword.getText().toString().trim();

            if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, getString(R.string.err_empty_fields), Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, getString(R.string.err_invalid_email), Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(this, getString(R.string.err_short_password), Toast.LENGTH_SHORT).show();
                return;
            }

            long insertedId = dbHelper.inscrireUtilisateur(fullName, email, phone, password);
            if (insertedId == -1) {
                Toast.makeText(this, "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, getString(R.string.msg_register_success), Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.putExtra("user_email", email);
            startActivity(intent);
            finish();
        });

        tvBackToLogin.setOnClickListener(v -> finish());
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) dbHelper.close();
        super.onDestroy();
    }
}