package com.example.smartshoppinglist.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.widget.EditText;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshoppinglist.MainActivity;
import com.example.smartshoppinglist.ListDetailActivity;
import com.example.smartshoppinglist.R;
import com.example.smartshoppinglist.models.ShoppingList;

import java.util.List;

public class ListsAdapter extends RecyclerView.Adapter<ListsAdapter.ViewHolder> {

    private List<ShoppingList> lists;
    private Context context;

    public ListsAdapter(List<ShoppingList> lists, Context context) {
        this.lists = lists;
        this.context = context;
    }


    public void updateData(List<ShoppingList> newLists) {
        this.lists.clear();
        this.lists.addAll(newLists);
        notifyDataSetChanged();
    }

    public void addItem(ShoppingList list) {
        lists.add(list);
        notifyItemInserted(lists.size() - 1);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_list, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShoppingList list = lists.get(position);

        holder.title.setText(list.title);

        holder.itemView.setOnClickListener(v -> {
            if (list.id != null) {
                Intent i = new Intent(context, ListDetailActivity.class);
                i.putExtra("listId", list.id);
                context.startActivity(i);
            } else {
                Toast.makeText(context, "Ошибка: ID списка отсутствует", Toast.LENGTH_SHORT).show();
            }
        });


        // Кнопка "Переименовать"
        holder.renameBtn.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            EditText input = new EditText(context);
            input.setText(list.title);
            builder.setView(input);
            builder.setTitle("Переименовать список");

            builder.setPositiveButton("Сохранить", (dialog, which) -> {
                String newTitle = input.getText().toString().trim();
                if (!newTitle.isEmpty() && context instanceof MainActivity) {
                    ((MainActivity) context).renameList(list.id, newTitle);
                }
            });

            builder.setNegativeButton("Отмена", null);
            builder.show();
        });

        holder.deleteBtn.setOnClickListener(v -> {
            if (context instanceof MainActivity) {
                ((MainActivity) context).deleteList(list.id);
            }
        });
    }

    @Override
    public int getItemCount() {
        return lists.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView title;
        ImageButton renameBtn, deleteBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.listTitle);
            renameBtn = itemView.findViewById(R.id.renameBtn);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
        }
    }
}


