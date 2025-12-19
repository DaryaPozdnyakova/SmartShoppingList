package com.example.smartshoppinglist;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;
import android.content.Intent;
import okhttp3.*;
import org.json.JSONObject;
import java.io.IOException;

public class LoginActivity extends AppCompatActivity {

    EditText emailInput, passInput;
    Button loginBtn, toRegisterBtn;
    CheckBox rememberMe;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.email);
        passInput = findViewById(R.id.password);
        loginBtn = findViewById(R.id.loginBtn);
        toRegisterBtn = findViewById(R.id.toRegisterBtn);
        rememberMe = findViewById(R.id.rememberMe);

        String savedToken = getSharedPreferences("app", MODE_PRIVATE).getString("token", null);
        if (savedToken != null) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        }

        loginBtn.setOnClickListener(v -> loginUser());
        toRegisterBtn.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    void loginUser() {
        String email = emailInput.getText().toString();
        String pass = passInput.getText().toString();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        OkHttpClient client = new OkHttpClient();
        JSONObject json = new JSONObject();
        try {
            json.put("email", email);
            json.put("password", pass);
        } catch (Exception e) { e.printStackTrace(); }

        RequestBody body = RequestBody.create(
                json.toString(),
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url("https://lhyqedywfpbwcqfolowt.supabase.co/auth/v1/token?grant_type=password")
                .post(body)
                .addHeader("apikey", "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImxoeXFlZHl3ZnBid2NxZm9sb3d0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjUzMTUxNTcsImV4cCI6MjA4MDg5MTE1N30.aWhusGUMc9kAwj0Bis54zOWTlxphDIVYamRPLJt8pO8")
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onResponse(Call call, Response resp) {
                try {
                    String res = resp.body().string();
                    System.out.println("Supabase login response: " + res);

                    if (resp.isSuccessful()) {
                        JSONObject obj = new JSONObject(res);
                        String token = obj.getString("access_token");
                        String userId = obj.getJSONObject("user").getString("id");

                        if (rememberMe.isChecked()) {
                            getSharedPreferences("app", MODE_PRIVATE)
                                    .edit()
                                    .putString("token", token)
                                    .putString("userId", userId)
                                    .apply();
                        }

                        runOnUiThread(() -> {
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        });

                    } else {
                        runOnUiThread(() ->
                                new androidx.appcompat.app.AlertDialog.Builder(LoginActivity.this)
                                        .setTitle("Ошибка входа")
                                        .setMessage(res)
                                        .setPositiveButton("OK", null)
                                        .show());
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(LoginActivity.this,
                        "Ошибка сети: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }
}



