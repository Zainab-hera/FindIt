package com.example.findit;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddItemActivity extends AppCompatActivity {

    private RadioGroup rgStatut;
    private RadioButton rbPerdu, rbTrouve;
    private EditText etTitreObjet, etLieuObjet, etDateObjet, etDescriptionObjet;
    private Spinner spinnerCategorie;
    private Button btnEnregistrerObjet;

    private DatabaseHelper dbHelper;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        dbHelper = new DatabaseHelper(this);
        currentUserId = getIntent().getIntExtra("user_id", 1);

        rgStatut = findViewById(R.id.rgStatut);
        rbPerdu = findViewById(R.id.rbPerdu);
        rbTrouve = findViewById(R.id.rbTrouve);
        etTitreObjet = findViewById(R.id.etTitreObjet);
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        etLieuObjet = findViewById(R.id.etLieuObjet);
        etDateObjet = findViewById(R.id.etDateObjet);
        etDescriptionObjet = findViewById(R.id.etDescriptionObjet);
        btnEnregistrerObjet = findViewById(R.id.btnEnregistrerObjet);

        String[] categories = {"Clés", "Téléphone", "Sac", "Documents", "Autre"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(spinnerAdapter);

        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        etDateObjet.setText(today);

        btnEnregistrerObjet.setOnClickListener(v -> enregistrerObjet());
    }

    private void enregistrerObjet() {
        String titre = etTitreObjet.getText().toString().trim();
        String lieu = etLieuObjet.getText().toString().trim();
        String date = etDateObjet.getText().toString().trim();
        String description = etDescriptionObjet.getText().toString().trim();
        String categorie = spinnerCategorie.getSelectedItem().toString();
        String statut = rbTrouve.isChecked() ? "Trouvé" : "Perdu";

        if (titre.isEmpty() || lieu.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, getString(R.string.err_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        if (date.isEmpty()) {
            date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        }

        long id = dbHelper.ajouterObjet(currentUserId, titre, description, categorie, statut, lieu, date);
        if (id != -1) {
            Toast.makeText(this, "Annonce enregistrée dans SQLite", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) dbHelper.close();
        super.onDestroy();
    }
}