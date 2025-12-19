from django.contrib import admin
from django.urls import path, include

urlpatterns = [
    path('admin/', admin.site.urls),

    # все API под /api/
    path('api/', include('shopping.urls')),
]
