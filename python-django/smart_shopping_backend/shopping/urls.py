from django.urls import path, include
from rest_framework.routers import DefaultRouter
from rest_framework.authtoken import views as drf_auth_views

from .views import (
    ShoppingListViewSet,
    ItemViewSet,
    CategoryViewSet,
    RegisterView,
    ProfileView,
)

router = DefaultRouter()
router.register(r'lists', ShoppingListViewSet, basename='lists')
router.register(r'items', ItemViewSet, basename='items')
router.register(r'categories', CategoryViewSet, basename='categories')

urlpatterns = [
    # CRUD-endpoints
    path('', include(router.urls)),

    # регистрация
    path('auth/register/', RegisterView.as_view(), name='register'),

    # логин по токену (DRF встроенный)
    path('auth/login/', drf_auth_views.obtain_auth_token, name='login'),

    # профиль (пример)
    path('auth/profile/', ProfileView.as_view(), name='profile'),
]
