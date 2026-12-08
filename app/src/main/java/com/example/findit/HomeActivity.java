/*
 * Projet : FindIt
 * Fichier : HomeActivity.java
 * Description:Gère l’affichage,la recherche et le filtrage des objets perdus et trouvés.
 * Responsable(s): Houda labladi
 */
package com.example.findit;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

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

    private List<ObjetModel> listeCompleteObjets;
    private List<ObjetModel> listeFiltreeObjets;

    private String motCleActuel = "";
    private String statutActuel = "Tous";
    private String categorieActuelle = "Toutes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerViewObjets = findViewById(R.id.recyclerViewObjets);
        searchViewObjets = findViewById(R.id.searchViewObjets);
        chipGroupStatut = findViewById(R.id.chipGroupStatut);
        chipGroupCategorie = findViewById(R.id.chipGroupCategorie);
        tvAucunResultat = findViewById(R.id.tvAucunResultat);

        chargerDonneesExemple();

        listeFiltreeObjets = new ArrayList<>(listeCompleteObjets);
        adapter = new ObjetAdapter(this, listeFiltreeObjets, objet ->
                Toast.makeText(HomeActivity.this, objet.getTitre() + " (" + objet.getStatut() + ")", Toast.LENGTH_SHORT).show()
        );

        recyclerViewObjets.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewObjets.setAdapter(adapter);

        configurerRecherche();
        configurerFiltres();
    }

    private void chargerDonneesExemple() {
        listeCompleteObjets = new ArrayList<>();
        listeCompleteObjets.add(new ObjetModel("1", "iPhone 14 Noir", "Trouvé près de la bibliothèque universitaire", "Téléphone", "Trouvé", "Bibliothèque", "01/12/2026"));
        listeCompleteObjets.add(new ObjetModel("2", "Trousseau de clés maison", "Porte-clés bleu avec 3 clés", "Clés", "Perdu", "Cafétéria", "30/11/2026"));
        listeCompleteObjets.add(new ObjetModel("3", "Sac à dos Eastpak gris", "Contient des cahiers de cours", "Sac", "Perdu", "Amphi B", "29/11/2026"));
        listeCompleteObjets.add(new ObjetModel("4", "Carte d'identité nationale", "Au nom de Youssef Alami", "Documents", "Trouvé", "Accueil", "01/12/2026"));
        listeCompleteObjets.add(new ObjetModel("5", "Samsung Galaxy S23", "Coque transparente", "Téléphone", "Perdu", "Parking Nord", "28/11/2026"));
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
}