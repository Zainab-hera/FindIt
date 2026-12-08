/*
 * Projet : FindIt
 * Fichier : MyPostsAdapter.java
 * Description: Adaptateur RecyclerView affichant les annonces de l'utilisateur et gérant les actions de consultation, restitution et suppression.
 * Responsable: Wissal Ennassiri
 */
package com.example.findit;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MyPostsAdapter extends RecyclerView.Adapter<MyPostsAdapter.ViewHolder> {

    public interface OnItemActionListener {
        void onItemClick(Item item);
        void onMarkFound(Item item, int position);
        void onDelete(Item item, int position);
    }

    private final List<Item> items;
    private final OnItemActionListener listener;

    public MyPostsAdapter(List<Item> items, OnItemActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_post, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Item item = items.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvDate.setText(item.getDate());

        if (item.isReturned()) {
            holder.tvStatus.setText("Retrouvé / Restitué");
            holder.btnFound.setEnabled(false);
        } else {
            holder.tvStatus.setText(item.getStatus());
            holder.btnFound.setEnabled(true);
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
        holder.btnFound.setOnClickListener(v ->
                listener.onMarkFound(item, holder.getAdapterPosition()));
        holder.btnDelete.setOnClickListener(v ->
                listener.onDelete(item, holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvStatus, tvDate;
        Button btnFound, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnFound = itemView.findViewById(R.id.btnFound);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
