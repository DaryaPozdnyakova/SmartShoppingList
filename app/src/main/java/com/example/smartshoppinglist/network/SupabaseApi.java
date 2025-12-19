package com.example.smartshoppinglist.network;

import com.example.smartshoppinglist.models.*;
import java.util.List;

import retrofit2.Call;
import retrofit2.http.*;

public interface SupabaseApi {

    @GET("shopping_lists")
    Call<List<ShoppingList>> getLists(
            @Header("Authorization") String token,
            @Header("apikey") String apikey
    );

    @POST("shopping_lists")
    @Headers("Prefer: return=representation")
    Call<List<ShoppingList>> createList(
            @Header("Authorization") String token,
            @Header("apikey") String apikey,
            @Body ShoppingList list
    );


    @PATCH("shopping_lists")
    @Headers("Prefer: return=representation")
    Call<List<ShoppingList>> renameList(
            @Header("Authorization") String token,
            @Header("apikey") String apikey,
            @Query("id") String id,
            @Body ShoppingList updated
    );

    @DELETE("shopping_lists")
    Call<Void> deleteList(
            @Header("Authorization") String token,
            @Header("apikey") String apikey,
            @Query("id") String id
    );

    @GET("items")
    Call<List<Item>> getItems(
            @Header("Authorization") String token,
            @Header("apikey") String apikey,
            @Query("list_id") String listId
    );

    @POST("items")
    @Headers("Prefer: return=representation")
    Call<List<Item>> createItem(
            @Header("Authorization") String token,
            @Header("apikey") String apikey,
            @Body Item item
    );

    @PATCH("items")
    @Headers("Prefer: return=representation")
    Call<List<Item>> updateItem(
            @Header("Authorization") String token,
            @Header("apikey") String apikey,
            @Query(value = "id", encoded = true) String filter,
            @Body Item updated
    );

    @DELETE("items")
    Call<Void> deleteItem(
            @Header("Authorization") String token,
            @Header("apikey") String apikey,
            @Query("id") String id
    );
}


