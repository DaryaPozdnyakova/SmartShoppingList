from django.contrib import admin
from .models import Category, ShoppingList, Item


@admin.register(Category)
class CategoryAdmin(admin.ModelAdmin):
    list_display = ('id', 'name', 'user')
    list_filter = ('user',)


@admin.register(ShoppingList)
class ShoppingListAdmin(admin.ModelAdmin):
    list_display = ('id', 'name', 'owner', 'created_at', 'updated_at')
    list_filter = ('owner',)


@admin.register(Item)
class ItemAdmin(admin.ModelAdmin):
    list_display = (
        'id', 'name', 'shopping_list', 'category',
        'quantity', 'is_purchased', 'is_special', 'remind_at',
        'created_at', 'updated_at'
    )
    list_filter = ('is_purchased', 'is_special', 'category')

