/*
 * Projet : FindIt
 * Fichier : HomeActivity.java
 * Description:Gère l’affichage,la recherche et le filtrage des objets perdus et trouvés.
 * Responsable(s): Houda labladi
 */
package com.example.findit;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerViewObjets;
    private ObjetAdapter adapter;
    private SearchView searchViewObjets;
    private ChipGroup chipGroupStatut;
    private ChipGroup chipGroupCategorie;
    private TextView tvAucunResultat;
    private Button btnAjouterObjet, btnProfil;

    private DatabaseHelper dbHelper;
    private int currentUserId;

    private List<ObjetModel> listeCompleteObjets = new ArrayList<>();
    private List<ObjetModel> listeFiltreeObjets = new ArrayList<>();

    private String motCleActuel = "";
    private String statutActuel = "Tous";
    private String categorieActuelle = "Toutes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        dbHelper = new DatabaseHelper(this);
        currentUserId = getIntent().getIntExtra("user_id", 1);

        recyclerViewObjets = findViewById(R.id.recyclerViewObjets);
        searchViewObjets = findViewById(R.id.searchViewObjets);
        chipGroupStatut = findViewById(R.id.chipGroupStatut);
        chipGroupCategorie = findViewById(R.id.chipGroupCategorie);
        tvAucunResultat = findViewById(R.id.tvAucunResultat);
        btnAjouterObjet = findViewById(R.id.btnAjouterObjet);
        btnProfil = findViewById(R.id.btnProfil);

        listeCompleteObjets = dbHelper.getTousLesObjets();
        listeFiltreeObjets = new ArrayList<>(listeCompleteObjets);

        adapter = new ObjetAdapter(this, listeFiltreeObjets, this::ouvrirDetailsObjet);
        recyclerViewObjets.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewObjets.setAdapter(adapter);

        btnAjouterObjet.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AddItemActivity.class);
            intent.putExtra("user_id", currentUserId);
            startActivity(intent);
        });

        btnProfil.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.putExtra("user_id", currentUserId);
            startActivity(intent);
        });

        configurerRecherche();
        configurerFiltres();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            listeCompleteObjets = dbHelper.getTousLesObjets();
            appliquerFiltres();
        }
    }

    private void ouvrirDetailsObjet(ObjetModel objet) {
        int objId;
        try {
            objId = Integer.parseInt(objet.getId());
        } catch (NumberFormatException e) {
            objId = -1;
        }

        String ownerName = "Déclarant FindIt";
        String ownerPhone = "";
        String ownerEmail = "";

        if (objId != -1) {
            Cursor c = dbHelper.getObjetAvecDeclarant(objId);
            if (c != null && c.moveToFirst()) {
                ownerName = c.getString(c.getColumnIndexOrThrow("owner_name"));
                ownerPhone = c.getString(c.getColumnIndexOrThrow("owner_phone"));
                ownerEmail = c.getString(c.getColumnIndexOrThrow("owner_email"));
                c.close();
            } else if (c != null) {
                c.close();
            }
        }

        Intent intent = new Intent(HomeActivity.this, ItemDetailActivity.class);
        intent.putExtra(ItemDetailActivity.EXTRA_ITEM_ID, objet.getId());
        intent.putExtra(ItemDetailActivity.EXTRA_TITLE, objet.getTitre());
        intent.putExtra(ItemDetailActivity.EXTRA_DESCRIPTION, objet.getDescription());
        intent.putExtra(ItemDetailActivity.EXTRA_CATEGORY, objet.getCategorie());
        intent.putExtra(ItemDetailActivity.EXTRA_STATUS, objet.getStatut());
        intent.putExtra(ItemDetailActivity.EXTRA_LOCATION, objet.getLieu());
        intent.putExtra(ItemDetailActivity.EXTRA_DATE, objet.getDate());
        intent.putExtra(ItemDetailActivity.EXTRA_OWNER_NAME, ownerName);
        intent.putExtra(ItemDetailActivity.EXTRA_OWNER_PHONE, ownerPhone);
        intent.putExtra(ItemDetailActivity.EXTRA_OWNER_EMAIL, ownerEmail);
        startActivity(intent);
    }

    private void configurerRecherche() {
        searchViewObjets.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                motCleActuel = query != null ? query : "";
                appliquerFiltres();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                motCleActuel = newText != null ? newText : "";
                appliquerFiltres();
                return true;
            }
        });
    }

    private void configurerFiltres() {
        chipGroupStatut.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != View.NO_ID) {
                Chip chipSelectionne = findViewById(checkedId);
                if (chipSelectionne != null) {
                    statutActuel = chipSelectionne.getText().toString();
                    appliquerFiltres();
                }
            }
        });

        chipGroupCategorie.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != View.NO_ID) {
                Chip chipSelectionne = findViewById(checkedId);
                if (chipSelectionne != null) {
                    categorieActuelle = chipSelectionne.getText().toString();
                    appliquerFiltres();
                }
            }
        });
    }

    private void appliquerFiltres() {
        listeFiltreeObjets.clear();
        String rechercheMin = motCleActuel.toLowerCase().trim();

        for (ObjetModel objet : listeCompleteObjets) {
            boolean correspondMotCle = rechercheMin.isEmpty()
                    || (objet.getTitre() != null && objet.getTitre().toLowerCase().contains(rechercheMin))
                    || (objet.getDescription() != null && objet.getDescription().toLowerCase().contains(rechercheMin))
                    || (objet.getLieu() != null && objet.getLieu().toLowerCase().contains(rechercheMin));

            boolean correspondStatut = statutActuel.equalsIgnoreCase("Tous")
                    || (objet.getStatut() != null && objet.getStatut().equalsIgnoreCase(statutActuel));

            boolean correspondCategorie = categorieActuelle.equalsIgnoreCase("Toutes")
                    || (objet.getCategorie() != null && objet.getCategorie().equalsIgnoreCase(categorieActuelle));

            if (correspondMotCle && correspondStatut && correspondCategorie) {
                listeFiltreeObjets.add(objet);
            }
        }

        adapter.notifyDataSetChanged();

        if (listeFiltreeObjets.isEmpty()) {
            tvAucunResultat.setVisibility(View.VISIBLE);
            recyclerViewObjets.setVisibility(View.GONE);
        } else {
            tvAucunResultat.setVisibility(View.GONE);
            recyclerViewObjets.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) dbHelper.close();
        super.onDestroy();
    }
}