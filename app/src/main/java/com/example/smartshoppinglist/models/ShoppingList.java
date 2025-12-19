package com.example.smartshoppinglist.models;

import com.google.gson.annotations.SerializedName;

public class ShoppingList {
    public String id;

    @SerializedName("user_id")
    public String userId;

    public String title;

    @SerializedName("description")
    public String description;

    @SerializedName("created_at")
    public String createdAt;

    @SerializedName("updated_at")
    public String updatedAt;
}

