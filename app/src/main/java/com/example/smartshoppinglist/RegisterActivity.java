package com.example.smartshoppinglist;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.*;
import android.content.Intent;
import okhttp3.*;
import org.json.JSONObject;
import java.io.IOException;
import android.util.Patterns;


public class RegisterActivity extends AppCompatActivity {

    EditText emailInput, passInput;
    Button registerBtn, toLoginBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        emailInput = findViewById(R.id.email);
        passInput = findViewById(R.id.password);
        registerBtn = findViewById(R.id.registerBtn);
        toLoginBtn = findViewById(R.id.toLoginBtn);

        registerBtn.setOnClickListener(v -> registerUser());

        toLoginBtn.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class))
        );
    }

    void registerUser() {
        String email = emailInput.getText().toString();
        String pass = passInput.getText().toString();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Введите корректный email", Toast.LENGTH_SHORT).show();
            return;
        }


        OkHttpClient client = new OkHttpClient();
        JSONObject json = new JSONObject();
        try {
            json.put("email", email);
            json.put("password", pass);
        } catch (Exception e) {
            e.printStackTrace();
        }

        RequestBody body = RequestBody.create(
                json.toString(),
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url("https://lhyqedywfpbwcqfolowt.supabase.co/auth/v1/signup")
                .post(body)
                .addHeader("apikey", "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImxoeXFlZHl3ZnBid2NxZm9sb3d0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjUzMTUxNTcsImV4cCI6MjA4MDg5MTE1N30.aWhusGUMc9kAwj0Bis54zOWTlxphDIVYamRPLJt8pO8")
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onResponse(Call call, Response resp) {
                try {
                    String res = resp.body().string();
                    System.out.println("Supabase response: " + res);

                    JSONObject obj = new JSONObject(res);

                    if (obj.has("user")) {
                        String token = obj.getString("access_token");
                        String userId = obj.getJSONObject("user").getString("id");

                        getSharedPreferences("app", MODE_PRIVATE)
                                .edit()
                                .putString("token", token)
                                .putString("userId", userId)
                                .apply();

                        runOnUiThread(() -> {
                            Toast.makeText(RegisterActivity.this,
                                    "Регистрация успешна!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                            finish();
                        });

                    } else {
                        runOnUiThread(() -> {
                            new androidx.appcompat.app.AlertDialog.Builder(RegisterActivity.this)
                                    .setTitle("Ошибка регистрации")
                                    .setMessage(res)
                                    .setPositiveButton("ОК", null)
                                    .show();
                        });
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        new androidx.appcompat.app.AlertDialog.Builder(RegisterActivity.this)
                                .setTitle("Ошибка")
                                .setMessage(e.getMessage())
                                .setPositiveButton("ОК", null)
                                .show();
                    });
                }
            }

            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    new androidx.appcompat.app.AlertDialog.Builder(RegisterActivity.this)
                            .setTitle("Ошибка сети")
                            .setMessage(e.getMessage())
                            .setPositiveButton("ОК", null)
                            .show();
                });
            }
        });
    }
}



