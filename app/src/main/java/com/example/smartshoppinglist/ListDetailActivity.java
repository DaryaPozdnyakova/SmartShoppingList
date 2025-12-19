package com.example.smartshoppinglist;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.recyclerview.widget.*;

import com.example.smartshoppinglist.adapters.ItemsAdapter;
import com.example.smartshoppinglist.models.Item;
import com.example.smartshoppinglist.network.*;
import com.example.smartshoppinglist.utils.AlarmReceiver;

import java.util.List;
import java.util.ArrayList;
import java.util.Calendar;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;

import retrofit2.*;

public class ListDetailActivity extends AppCompatActivity {

    RecyclerView recycler;
    Button addItem;
    ItemsAdapter adapter;

    SupabaseApi api;
    String token, apikey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImxoeXFlZHl3ZnBid2NxZm9sb3d0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjUzMTUxNTcsImV4cCI6MjA4MDg5MTE1N30.aWhusGUMc9kAwj0Bis54zOWTlxphDIVYamRPLJt8pO8";
    String listId;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_list_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_arrow_back);
        }



        listId = getIntent().getStringExtra("listId");
        token = "Bearer " + getSharedPreferences("app", MODE_PRIVATE).getString("token", "");

        recycler = findViewById(R.id.recycler);
        addItem = findViewById(R.id.addItemBtn);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        api = ApiClient.getClient().create(SupabaseApi.class);

        adapter = new ItemsAdapter(new ArrayList<>(), new ItemsAdapter.ItemActions() {

            @Override public void onDelete(Item item) { deleteItem(item); }

            @Override public void onRename(Item item, String newName) { renameItem(item, newName); }

            @Override public void onToggleBought(Item item, boolean value) {
                item.isBought = value;
                toggleItem(item);
            }

            @Override
            public void onToggleImportant(Item item, boolean value) {

                if (value) {
                    showDateTimePicker(item);
                } else {
                    cancelNotification(item);

                    item.isSpecial = false;
                    api.updateItem(token, apikey, "eq." + item.id, item)
                            .enqueue(new Callback<List<Item>>() {
                                @Override
                                public void onResponse(Call<List<Item>> call, Response<List<Item>> response) {
                                    if (response.isSuccessful() && response.body() != null) {
                                        adapter.notifyItemChanged(adapter.getItemPosition(item));
                                        Toast.makeText(ListDetailActivity.this, "Напоминание отменено", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Log.d("DEBUG_UPDATE", "Ошибка Supabase: " + response.code() + " " + response.message());
                                        Toast.makeText(ListDetailActivity.this, "Ошибка при обновлении базы", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<List<Item>> call, Throwable t) {
                                    t.printStackTrace();
                                    Toast.makeText(ListDetailActivity.this, "Ошибка при обновлении базы", Toast.LENGTH_SHORT).show();
                                }
                            });

                }
            }
        });

        recycler.setAdapter(adapter);

        loadItems();

        addItem.setOnClickListener(v -> createItem());
    }



    void showDateTimePicker(Item item) {

        Calendar now = Calendar.getInstance();

        DatePickerDialog dateDialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    TimePickerDialog timeDialog = new TimePickerDialog(
                            this,
                            (timeView, hour, minute) -> {

                                item.isSpecial = true;

                                api.updateItem(token, apikey, item.id, item)
                                        .enqueue(new Callback<List<Item>>() {
                                            @Override
                                            public void onResponse(Call<List<Item>> call, Response<List<Item>> response) {
                                                scheduleNotification(item, year, month, day, hour, minute);

                                                adapter.notifyItemChanged(
                                                        adapter.getItemPosition(item)
                                                );
                                            }

                                            @Override
                                            public void onFailure(Call<List<Item>> call, Throwable t) {
                                                t.printStackTrace();
                                            }
                                        });
                            },
                            now.get(Calendar.HOUR_OF_DAY),
                            now.get(Calendar.MINUTE),
                            true
                    );

                    timeDialog.setTitle("Выберите время");
                    timeDialog.show();
                },
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        );

        dateDialog.setTitle("Выберите дату");
        dateDialog.show();
    }



    void loadItems() {
        api.getItems(token, apikey, "eq." + listId).enqueue(new Callback<List<Item>>() {
            @Override
            public void onResponse(Call<List<Item>> call, Response<List<Item>> resp) {
                if (resp.isSuccessful() && resp.body() != null) {
                    adapter.setItems(resp.body());
                }
            }
            @Override public void onFailure(Call<List<Item>> call, Throwable t) { t.printStackTrace(); }
        });
    }


    void createItem() {
        Item item = new Item();
        item.listId = listId;
        item.name = "Новый товар";

        api.createItem(token, apikey, item).enqueue(new Callback<List<Item>>() {
            @Override
            public void onResponse(Call<List<Item>> call, Response<List<Item>> resp) {
                if (resp.isSuccessful() && resp.body() != null && !resp.body().isEmpty()) {
                    adapter.addItem(resp.body().get(0));
                }
            }
            @Override public void onFailure(Call<List<Item>> call, Throwable t) { t.printStackTrace(); }
        });
    }


    void deleteItem(Item item) {
        api.deleteItem(token, apikey, "eq." + item.id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> resp) {
                if (resp.isSuccessful()) loadItems();
            }
            @Override public void onFailure(Call<Void> call, Throwable t) { t.printStackTrace(); }
        });
    }


    void renameItem(Item item, String newName) {
        Item updated = new Item();
        updated.name = newName;

        api.updateItem(token, apikey, "eq." + item.id, updated).enqueue(new Callback<List<Item>>() {
            @Override
            public void onResponse(Call<List<Item>> call, Response<List<Item>> resp) {
                if (resp.isSuccessful() && resp.body() != null && !resp.body().isEmpty()) {
                    Item newItem = resp.body().get(0);
                    int pos = adapter.getItemPosition(item);
                    if (pos >= 0) adapter.updateItem(pos, newItem);
                }
            }
            @Override public void onFailure(Call<List<Item>> call, Throwable t) { t.printStackTrace(); }
        });
    }


    void toggleItem(Item item) {
        api.updateItem(token, apikey, "eq." + item.id, item)
                .enqueue(new Callback<List<Item>>() {
                    @Override public void onResponse(Call<List<Item>> call, Response<List<Item>> resp) {}
                    @Override public void onFailure(Call<List<Item>> call, Throwable t) { t.printStackTrace(); }
                });
    }


    void scheduleNotification(Item item, int year, int month, int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month);
        calendar.set(Calendar.DAY_OF_MONTH, day);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            Toast.makeText(this, "Выбрано время в прошлом!", Toast.LENGTH_SHORT).show();
            return;
        }

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        // Проверяем возможность ставить точные будильники (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Toast.makeText(this, "Точные уведомления запрещены настройками устройства", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("itemName", item.name);
        intent.putExtra("itemId", item.id);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                item.id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        try {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            Toast.makeText(this, "Напоминание установлено", Toast.LENGTH_SHORT).show();
        } catch (SecurityException e) {
            e.printStackTrace();
            Toast.makeText(this, "Нельзя установить точное уведомление", Toast.LENGTH_SHORT).show();
        }
    }




    void cancelNotification(Item item) {
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("itemId", item.id);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                item.id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        alarmManager.cancel(pendingIntent);

        Toast.makeText(this, "Напоминание отменено", Toast.LENGTH_SHORT).show();
    }


    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}









