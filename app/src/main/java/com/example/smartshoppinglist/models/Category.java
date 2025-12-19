package com.example.smartshoppinglist.models;

import com.google.gson.annotations.SerializedName;

public class Category {
    public String id;

    @SerializedName("user_id")
    public String userId;

    public String name;
}
