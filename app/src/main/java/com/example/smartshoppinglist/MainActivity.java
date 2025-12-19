package com.example.smartshoppinglist;

import android.widget.Button;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.smartshoppinglist.network.ApiClient;
import com.example.smartshoppinglist.network.SupabaseApi;
import com.example.smartshoppinglist.adapters.ListsAdapter;
import com.example.smartshoppinglist.models.ShoppingList;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    RecyclerView recycler;
    Button addBtn;
    SupabaseApi api;
    ListsAdapter adapter;
    String token, apikey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImxoeXFlZHl3ZnBid2NxZm9sb3d0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjUzMTUxNTcsImV4cCI6MjA4MDg5MTE1N30.aWhusGUMc9kAwj0Bis54zOWTlxphDIVYamRPLJt8pO8";
    String userId;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        token = "Bearer " + getSharedPreferences("app", MODE_PRIVATE)
                .getString("token", "");
        userId = getSharedPreferences("app", MODE_PRIVATE)
                .getString("userId", "");

        recycler = findViewById(R.id.recycler);
        addBtn = findViewById(R.id.addListBtn);

        recycler.setLayoutManager(new LinearLayoutManager(this));

        api = ApiClient.getClient().create(SupabaseApi.class);

        adapter = new ListsAdapter(new java.util.ArrayList<>(), this);
        recycler.setAdapter(adapter);

        loadLists();

        addBtn.setOnClickListener(v -> createList());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    void loadLists() {
        api.getLists(token, apikey).enqueue(new Callback<List<ShoppingList>>() {
            @Override
            public void onResponse(Call<List<ShoppingList>> call, Response<List<ShoppingList>> resp) {
                List<ShoppingList> data = resp.body();
                if (data != null) {
                    adapter.updateData(data);
                }
                System.out.println("API response: " + resp.body());
            }

            @Override
            public void onFailure(Call<List<ShoppingList>> call, Throwable t) {
                t.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    void createList() {
        ShoppingList list = new ShoppingList();
        list.title = "Новый список";
        list.userId = userId;

        api.createList(token, apikey, list).enqueue(new Callback<List<ShoppingList>>() {
            @Override
            public void onResponse(Call<List<ShoppingList>> call, Response<List<ShoppingList>> resp) {
                if (resp.isSuccessful() && resp.body() != null && !resp.body().isEmpty()) {
                    ShoppingList created = resp.body().get(0);
                    runOnUiThread(() -> adapter.addItem(created));
                } else {
                    runOnUiThread(() ->
                            Toast.makeText(MainActivity.this, "Ошибка создания списка: " + resp.code(), Toast.LENGTH_SHORT).show()
                    );
                }
            }

            @Override
            public void onFailure(Call<List<ShoppingList>> call, Throwable t) {
                t.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    public void renameList(String listId, String newTitle) {
        ShoppingList updated = new ShoppingList();
        updated.title = newTitle;

        api.renameList(token, apikey, "eq." + listId, updated)
                .enqueue(new Callback<List<ShoppingList>>() {
                    @Override
                    public void onResponse(Call<List<ShoppingList>> call, Response<List<ShoppingList>> resp) {
                        if (resp.isSuccessful() && resp.body() != null && !resp.body().isEmpty()) {
                            runOnUiThread(() -> {
                                loadLists();
                                Toast.makeText(MainActivity.this, "Список переименован", Toast.LENGTH_SHORT).show();
                            });
                        }
                    }

                    @Override
                    public void onFailure(Call<List<ShoppingList>> call, Throwable t) {
                        t.printStackTrace();
                    }
                });
    }

    public void deleteList(String listId) {
        api.deleteList(token, apikey, "eq." + listId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> resp) {
                runOnUiThread(() -> loadLists());
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                t.printStackTrace();
            }
        });
    }

    void logout() {
        getSharedPreferences("app", MODE_PRIVATE)
                .edit()
                .remove("token")
                .remove("userId")
                .apply();

        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }
}






