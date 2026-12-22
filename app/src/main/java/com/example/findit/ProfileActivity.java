/*
 * Projet : FindIt
 * Fichier : ProfileActivity.java
 * Description: Affichage du profil utilisateur, gestion de ses annonces (restitution, suppression) et déconnexion
 * Responsable: Wissal Ennassiri
 */
package com.example.findit;

import android.content.Intent;
import android.database.Cursor;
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

    private DatabaseHelper dbHelper;
    private final List<Item> myItems = new ArrayList<>();
    private MyPostsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);

        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvUserPhone = findViewById(R.id.tvUserPhone);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvMyPosts = findViewById(R.id.rvMyPosts);
        btnLogout = findViewById(R.id.btnLogout);

        int userId = getIntent().getIntExtra("user_id", 1);
        chargerInfosUtilisateur(userId);

        myItems.addAll(dbHelper.getAnnoncesUtilisateur(userId));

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

    private void chargerInfosUtilisateur(int userId) {
        Cursor c = dbHelper.getUtilisateurParId(userId);
        if (c != null && c.moveToFirst()) {
            tvUserName.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NAME)));
            tvUserEmail.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_USER_EMAIL)));
            tvUserPhone.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_USER_PHONE)));
            c.close();
        } else {
            if (c != null) c.close();
            tvUserName.setText("Utilisateur FindIt");
            tvUserEmail.setText("contact@findit.ma");
            tvUserPhone.setText("06 00 00 00 00");
        }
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

    @Override
    public void onItemClick(Item item) {
        Intent intent = new Intent(this, ItemDetailActivity.class);
        intent.putExtra(ItemDetailActivity.EXTRA_ITEM_ID, String.valueOf(item.getId()));
        intent.putExtra(ItemDetailActivity.EXTRA_TITLE, item.getTitle());
        intent.putExtra(ItemDetailActivity.EXTRA_STATUS, item.isReturned() ? "Trouvé" : item.getStatus());
        intent.putExtra(ItemDetailActivity.EXTRA_DATE, item.getDate());
        startActivity(intent);
    }

    @Override
    public void onMarkFound(Item item, int position) {
        int rows = dbHelper.marquerRestitue(item.getId());
        if (rows > 0) {
            item.setReturned(true);
            adapter.notifyItemChanged(position);
            Toast.makeText(this, "Marqué comme retrouvé / restitué", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDelete(Item item, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer l'annonce")
                .setMessage("Voulez-vous vraiment supprimer \"" + item.getTitle() + "\" ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    int rows = dbHelper.supprimerObjet(item.getId());
                    if (rows > 0) {
                        myItems.remove(position);
                        adapter.notifyItemRemoved(position);
                        updateEmptyState();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) dbHelper.close();
        super.onDestroy();
    }
}