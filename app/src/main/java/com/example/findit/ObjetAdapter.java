/*
 * Projet : FindIt
 * Fichier : ObjetAdapter.java
 * Description:Affiche les objets perdus et trouvés et gère les clics.
 * Responsable(s): Houda labladi
 */
package com.example.findit;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ObjetAdapter extends RecyclerView.Adapter<ObjetAdapter.ObjetViewHolder> {

    private Context context;
    private List<ObjetModel> listeObjets;
    private OnObjetClickListener listener;

    public interface OnObjetClickListener {
        void onObjetClick(ObjetModel objet);
    }

    public ObjetAdapter(Context context, List<ObjetModel> listeObjets) {
        this.context = context;
        this.listeObjets = listeObjets;
    }

    public ObjetAdapter(Context context, List<ObjetModel> listeObjets, OnObjetClickListener listener) {
        this.context = context;
        this.listeObjets = listeObjets;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ObjetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_objet, parent, false);
        return new ObjetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObjetViewHolder holder, int position) {
        ObjetModel objet = listeObjets.get(position);

        holder.tvTitre.setText(objet.getTitre());
        holder.tvCategorie.setText("Catégorie : " + objet.getCategorie());
        holder.tvDescription.setText(objet.getDescription());
        holder.tvLieuDate.setText(objet.getLieu() + " • " + objet.getDate());
        holder.tvStatut.setText(objet.getStatut().toUpperCase());

        if ("Perdu".equalsIgnoreCase(objet.getStatut())) {
            holder.tvStatut.setBackgroundColor(Color.parseColor("#FEE2E2"));
            holder.tvStatut.setTextColor(Color.parseColor("#DC2626"));
        } else {
            holder.tvStatut.setBackgroundColor(Color.parseColor("#DCFCE7"));
            holder.tvStatut.setTextColor(Color.parseColor("#16A34A"));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onObjetClick(objet);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listeObjets != null ? listeObjets.size() : 0;
    }

    public static class ObjetViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitre, tvStatut, tvCategorie, tvDescription, tvLieuDate;

        public ObjetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitre = itemView.findViewById(R.id.tvTitreObjet);
            tvStatut = itemView.findViewById(R.id.tvStatutObjet);
            tvCategorie = itemView.findViewById(R.id.tvCategorieObjet);
            tvDescription = itemView.findViewById(R.id.tvDescriptionObjet);
            tvLieuDate = itemView.findViewById(R.id.tvLieuDateObjet);
        }
    }
}