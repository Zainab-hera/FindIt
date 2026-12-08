/*
 * Projet : FindIt
 * Fichier : ProfileActivity.java
 * Description: Affichage du profil utilisateur, gestion de ses annonces (restitution, suppression) et déconnexion
 * Responsable: Wissal Ennassiri
 */
package com.example.findit;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity
        implements MyPostsAdapter.OnItemActionListener {

    private TextView tvUserName, tvUserEmail, tvUserPhone, tvEmpty;
    private RecyclerView rvMyPosts;
    private Button btnLogout;

    private final List<Item> myItems = new ArrayList<>();
    private MyPostsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvUserPhone = findViewById(R.id.tvUserPhone);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvMyPosts = findViewById(R.id.rvMyPosts);
        btnLogout = findViewById(R.id.btnLogout);

        // Donnees recues de la navigation (user_id)
        int userId = getIntent().getIntExtra("user_id", -1);

        // TODO: remplacer par les vraies donnees (base de donnees) du groupe
        tvUserName.setText("Wissal Ennassiri");
        tvUserEmail.setText("wissal@example.com");
        tvUserPhone.setText("06 00 00 00 00");
        // Donnees de test
        myItems.add(new Item(1, "Clés de voiture", "Perdu", "28/11/2026", false));
        myItems.add(new Item(2, "Téléphone Samsung", "Trouvé", "30/11/2026", false));
        myItems.add(new Item(3, "Sac à dos noir", "Perdu", "25/11/2026", true));

        adapter = new MyPostsAdapter(myItems, this);
        rvMyPosts.setLayoutManager(new LinearLayoutManager(this));
        rvMyPosts.setAdapter(adapter);
        updateEmptyState();

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void updateEmptyState() {
        if (myItems.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvMyPosts.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvMyPosts.setVisibility(View.VISIBLE);
        }
    }

    // Clic sur une annonce -> ItemDetailActivity (a creer par un autre membre)
    @Override
    public void onItemClick(Item item) {
        Toast.makeText(this, "Detail : " + item.getTitle(), Toast.LENGTH_SHORT).show();
        // Quand ItemDetailActivity existera :
        // Intent intent = new Intent(this, ItemDetailActivity.class);
        // intent.putExtra("item_id", item.getId());
        // intent.putExtra("is_owner", true);
        // startActivity(intent);
    }

    // Bouton "Retrouve"
    @Override
    public void onMarkFound(Item item, int position) {
        item.setReturned(true);
        adapter.notifyItemChanged(position);
        Toast.makeText(this, "Marque comme retrouve / restitue", Toast.LENGTH_SHORT).show();
    }

    // Bouton "Supprimer" avec confirmation
    @Override
    public void onDelete(Item item, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer l'annonce")
                .setMessage("Voulez-vous vraiment supprimer \"" + item.getTitle() + "\" ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    myItems.remove(position);
                    adapter.notifyItemRemoved(position);
                    updateEmptyState();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}