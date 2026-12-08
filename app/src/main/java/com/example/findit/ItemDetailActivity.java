/*
 * Projet : FindIt
 * Fichier : ItemDetailActivity.java
 * Description: Affichage des détails d'un objet (perdu/trouvé) et prise de contact avec le déclarant (appel, SMS, e-mail).
 * Responsable: Salma Belgadi
 */
package com.example.findit;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ItemDetailActivity extends AppCompatActivity {
    public static final String EXTRA_ITEM_ID = "item_id";
    public static final String EXTRA_TITLE = "item_title";
    public static final String EXTRA_DESCRIPTION = "item_description";
    public static final String EXTRA_CATEGORY = "item_category";
    public static final String EXTRA_STATUS = "item_status";
    public static final String EXTRA_LOCATION = "item_location";
    public static final String EXTRA_DATE = "item_date";
    public static final String EXTRA_OWNER_NAME = "owner_name";
    public static final String EXTRA_OWNER_PHONE = "owner_phone";
    public static final String EXTRA_OWNER_EMAIL = "owner_email";

    private String ownerPhone;
    private String ownerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Détails de l'objet");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        TextView tvDescription = findViewById(R.id.tvDetailDescription);
        TextView tvLocation = findViewById(R.id.tvDetailLocation);
        TextView tvDate = findViewById(R.id.tvDetailDate);
        TextView tvOwner = findViewById(R.id.tvDetailOwner);
        Button btnCall = findViewById(R.id.btnCallOwner);
        Button btnSms = findViewById(R.id.btnSmsOwner);
        Button btnEmail = findViewById(R.id.btnEmailOwner);

        Intent data = getIntent();
        tvTitle.setText(valueOrDefault(data.getStringExtra(EXTRA_TITLE), "Objet sans titre"));
        tvCategory.setText("Catégorie : " + valueOrDefault(data.getStringExtra(EXTRA_CATEGORY), "Non précisée"));
        String status = valueOrDefault(data.getStringExtra(EXTRA_STATUS), "Non précisé");
        tvStatus.setText(status.toUpperCase());
        tvDescription.setText(valueOrDefault(data.getStringExtra(EXTRA_DESCRIPTION), "Aucune description disponible."));
        tvLocation.setText(valueOrDefault(data.getStringExtra(EXTRA_LOCATION), "Lieu non précisé"));
        tvDate.setText(valueOrDefault(data.getStringExtra(EXTRA_DATE), "Date non précisée"));
        tvOwner.setText(valueOrDefault(data.getStringExtra(EXTRA_OWNER_NAME), "Déclarant FindIt"));
        ownerPhone = data.getStringExtra(EXTRA_OWNER_PHONE);
        ownerEmail = data.getStringExtra(EXTRA_OWNER_EMAIL);

        if ("Perdu".equalsIgnoreCase(status)) {
            tvStatus.setBackgroundResource(R.drawable.bg_status_lost);
        } else if ("Trouvé".equalsIgnoreCase(status) || "Trouve".equalsIgnoreCase(status)) {
            tvStatus.setBackgroundResource(R.drawable.bg_status_found);
        }

        btnCall.setOnClickListener(v -> callOwner());
        btnSms.setOnClickListener(v -> sendSms());
        btnEmail.setOnClickListener(v -> sendEmail());

        // Masquer les actions dont les coordonnées ne sont pas disponibles.
        if (isEmpty(ownerPhone)) {
            btnCall.setEnabled(false);
            btnSms.setEnabled(false);
            btnCall.setAlpha(0.45f);
            btnSms.setAlpha(0.45f);
        }
        if (isEmpty(ownerEmail)) {
            btnEmail.setEnabled(false);
            btnEmail.setAlpha(0.45f);
        }
    }

    private String valueOrDefault(String value, String fallback) {
        return isEmpty(value) ? fallback : value;
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void callOwner() {
        if (isEmpty(ownerPhone)) return;
        openExternalIntent(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(ownerPhone))));
    }

    private void sendSms() {
        if (isEmpty(ownerPhone)) return;
        openExternalIntent(new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(ownerPhone))));
    }

    private void sendEmail() {
        if (isEmpty(ownerEmail)) return;
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + Uri.encode(ownerEmail)));
        intent.putExtra(Intent.EXTRA_SUBJECT, "À propos de votre annonce sur FindIt");
        openExternalIntent(intent);
    }

    private void openExternalIntent(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Aucune application compatible n'est installée.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
