package com.example.smartshoppinglist.models;

import com.google.gson.annotations.SerializedName;

public class Item {
    public String id;

    @SerializedName("list_id")
    public String listId;

    @SerializedName("category_id")
    public String categoryId;

    public String name;
    public int qty;
    public String note;

    @SerializedName("isBought")
    public boolean isBought = false;

    @SerializedName("isImportant")
    public boolean isSpecial;

    @SerializedName("special_date")
    public String specialDate;
}

