package com.example.smartshoppinglist.adapters;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartshoppinglist.ListDetailActivity;
import com.example.smartshoppinglist.R;
import com.example.smartshoppinglist.models.Item;

import java.util.List;

public class ItemsAdapter extends RecyclerView.Adapter<ItemsAdapter.ViewHolder> {

    public interface ItemActions {
        void onDelete(Item item);
        void onRename(Item item, String newName);
        void onToggleBought(Item item, boolean value);
        void onToggleImportant(Item item, boolean value);
    }

    private final List<Item> items;
    private final ItemActions listener;

    public ItemsAdapter(List<Item> items, ItemActions listener) {
        this.items = items;
        this.listener = listener;
    }

    public void addItem(Item i) {
        items.add(i);
        notifyItemInserted(items.size() - 1);
    }

    public void updateItem(int pos, Item updated) {
        items.set(pos, updated);
        notifyItemChanged(pos);
    }

    public void removeItem(Item i) {
        int pos = items.indexOf(i);
        if (pos >= 0) {
            items.remove(pos);
            notifyItemRemoved(pos);
        }
    }

    public void setItems(List<Item> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    public int getItemPosition(Item item) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id.equals(item.id)) return i;
        }
        return -1;
    }

    // RecyclerView
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Item item = items.get(pos);

        h.itemName.setText(item.name);

        if (item.isBought) {
            h.itemName.setPaintFlags(h.itemName.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            h.itemName.setPaintFlags(h.itemName.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
        }

        h.checkBought.setOnCheckedChangeListener(null);
        h.checkBought.setChecked(item.isBought);

        h.checkBought.setOnCheckedChangeListener((cb, checked) -> {
            listener.onToggleBought(item, checked);
        });

        h.checkImportant.setImageResource(
                item.isSpecial ? R.drawable.ic_like_on : R.drawable.ic_like_off
        );

        h.checkImportant.setOnClickListener(v -> {
            boolean newValue = !item.isSpecial;
            listener.onToggleImportant(item, newValue);
        });



        h.btnDelete.setOnClickListener(v -> listener.onDelete(item));

        h.btnRename.setOnClickListener(v -> {
            EditText input = new EditText(v.getContext());
            input.setText(item.name);

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Переименовать")
                    .setView(input)
                    .setPositiveButton("OK", (d, w) -> {
                        String newName = input.getText().toString().trim();
                        if (!newName.isEmpty()) {
                            listener.onRename(item, newName);
                        }
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });
    }




    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView itemName;
        CheckBox checkBought;
        ImageButton btnDelete, btnRename;
        ImageButton checkImportant;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.itemName);
            checkBought = itemView.findViewById(R.id.checkBought);
            checkImportant = itemView.findViewById(R.id.checkImportant);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnRename = itemView.findViewById(R.id.btnRename);
        }
    }
}




