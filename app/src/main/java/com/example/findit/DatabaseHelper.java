package com.example.findit;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "findit.db";
    private static final int DB_VERSION = 1;

    // Table utilisateurs
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "full_name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PHONE = "phone";
    public static final String COL_USER_PASSWORD = "password";

    // Table objets perdus / trouvés
    public static final String TABLE_OBJETS = "objets";
    public static final String COL_OBJ_ID = "id";
    public static final String COL_OBJ_USER_ID = "user_id";
    public static final String COL_OBJ_TITRE = "titre";
    public static final String COL_OBJ_DESCRIPTION = "description";
    public static final String COL_OBJ_CATEGORIE = "categorie";
    public static final String COL_OBJ_STATUT = "statut";       // "Perdu" ou "Trouvé"
    public static final String COL_OBJ_LIEU = "lieu";
    public static final String COL_OBJ_DATE = "date_obj";
    public static final String COL_OBJ_RETURNED = "returned";   // 0 = non restitué, 1 = restitué

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersSql = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_NAME + " TEXT NOT NULL, "
                + COL_USER_EMAIL + " TEXT NOT NULL UNIQUE, "
                + COL_USER_PHONE + " TEXT NOT NULL, "
                + COL_USER_PASSWORD + " TEXT NOT NULL)";
        db.execSQL(createUsersSql);

        String createObjetsSql = "CREATE TABLE " + TABLE_OBJETS + " ("
                + COL_OBJ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_OBJ_USER_ID + " INTEGER NOT NULL, "
                + COL_OBJ_TITRE + " TEXT NOT NULL, "
                + COL_OBJ_DESCRIPTION + " TEXT NOT NULL, "
                + COL_OBJ_CATEGORIE + " TEXT NOT NULL, "
                + COL_OBJ_STATUT + " TEXT NOT NULL, "
                + COL_OBJ_LIEU + " TEXT NOT NULL, "
                + COL_OBJ_DATE + " TEXT NOT NULL, "
                + COL_OBJ_RETURNED + " INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(" + COL_OBJ_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "))";
        db.execSQL(createObjetsSql);

        insererDonneesInitiales(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBJETS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void insererDonneesInitiales(SQLiteDatabase db) {
        ContentValues u1 = new ContentValues();
        u1.put(COL_USER_NAME, "Youssef Alami");
        u1.put(COL_USER_EMAIL, "youssef@emsi.ma");
        u1.put(COL_USER_PHONE, "0661000001");
        u1.put(COL_USER_PASSWORD, "123456");
        long id1 = db.insert(TABLE_USERS, null, u1);

        ContentValues u2 = new ContentValues();
        u2.put(COL_USER_NAME, "Salma Bennani");
        u2.put(COL_USER_EMAIL, "salma@emsi.ma");
        u2.put(COL_USER_PHONE, "0661000002");
        u2.put(COL_USER_PASSWORD, "123456");
        long id2 = db.insert(TABLE_USERS, null, u2);

        insererObjetDirect(db, id1, "iPhone 14 Noir", "Trouvé près de la bibliothèque universitaire", "Téléphone", "Trouvé", "Bibliothèque", "01/12/2026", 0);
        insererObjetDirect(db, id1, "Trousseau de clés maison", "Porte-clés bleu avec 3 clés", "Clés", "Perdu", "Cafétéria", "30/11/2026", 0);
        insererObjetDirect(db, id2, "Sac à dos Eastpak gris", "Contient des cahiers de cours", "Sac", "Perdu", "Amphi B", "29/11/2026", 0);
        insererObjetDirect(db, id2, "Carte d'identité nationale", "Au nom de Youssef Alami", "Documents", "Trouvé", "Accueil", "01/12/2026", 0);
        insererObjetDirect(db, id1, "Samsung Galaxy S23", "Coque transparente", "Téléphone", "Perdu", "Parking Nord", "28/11/2026", 0);
    }

    private void insererObjetDirect(SQLiteDatabase db, long userId, String titre, String description,
                                    String categorie, String statut, String lieu, String date, int returned) {
        ContentValues v = new ContentValues();
        v.put(COL_OBJ_USER_ID, userId);
        v.put(COL_OBJ_TITRE, titre);
        v.put(COL_OBJ_DESCRIPTION, description);
        v.put(COL_OBJ_CATEGORIE, categorie);
        v.put(COL_OBJ_STATUT, statut);
        v.put(COL_OBJ_LIEU, lieu);
        v.put(COL_OBJ_DATE, date);
        v.put(COL_OBJ_RETURNED, returned);
        db.insert(TABLE_OBJETS, null, v);
    }

    // ================= UTILISATEURS =================

    public long inscrireUtilisateur(String fullName, String email, String phone, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, fullName);
        values.put(COL_USER_EMAIL, email.toLowerCase().trim());
        values.put(COL_USER_PHONE, phone);
        values.put(COL_USER_PASSWORD, password);
        return db.insert(TABLE_USERS, null, values);
    }

    public Cursor verifierConnexion(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT " + COL_USER_ID + ", " + COL_USER_NAME + ", " + COL_USER_EMAIL + ", " + COL_USER_PHONE
                        + " FROM " + TABLE_USERS
                        + " WHERE LOWER(" + COL_USER_EMAIL + ") = ? AND " + COL_USER_PASSWORD + " = ?",
                new String[]{email.toLowerCase().trim(), password}
        );
    }

    public Cursor getUtilisateurParId(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT " + COL_USER_ID + ", " + COL_USER_NAME + ", " + COL_USER_EMAIL + ", " + COL_USER_PHONE
                        + " FROM " + TABLE_USERS + " WHERE " + COL_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );
    }

    // ================= OBJETS =================

    public long ajouterObjet(int userId, String titre, String description, String categorie,
                             String statut, String lieu, String date) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_OBJ_USER_ID, userId);
        values.put(COL_OBJ_TITRE, titre);
        values.put(COL_OBJ_DESCRIPTION, description);
        values.put(COL_OBJ_CATEGORIE, categorie);
        values.put(COL_OBJ_STATUT, statut);
        values.put(COL_OBJ_LIEU, lieu);
        values.put(COL_OBJ_DATE, date);
        values.put(COL_OBJ_RETURNED, 0);
        return db.insert(TABLE_OBJETS, null, values);
    }

    public List<ObjetModel> getTousLesObjets() {
        List<ObjetModel> liste = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_OBJ_ID + ", " + COL_OBJ_TITRE + ", " + COL_OBJ_DESCRIPTION + ", "
                        + COL_OBJ_CATEGORIE + ", " + COL_OBJ_STATUT + ", " + COL_OBJ_LIEU + ", " + COL_OBJ_DATE
                        + " FROM " + TABLE_OBJETS + " ORDER BY " + COL_OBJ_ID + " DESC",
                null
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                ObjetModel obj = new ObjetModel(
                        String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_OBJ_ID))),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_OBJ_TITRE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_OBJ_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_OBJ_CATEGORIE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_OBJ_STATUT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_OBJ_LIEU)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_OBJ_DATE))
                );
                liste.add(obj);
            }
            cursor.close();
        }
        return liste;
    }

    public Cursor getObjetAvecDeclarant(int objetId) {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT o." + COL_OBJ_ID + ", o." + COL_OBJ_TITRE + ", o." + COL_OBJ_DESCRIPTION + ", "
                + "o." + COL_OBJ_CATEGORIE + ", o." + COL_OBJ_STATUT + ", o." + COL_OBJ_LIEU + ", o." + COL_OBJ_DATE + ", "
                + "u." + COL_USER_NAME + " AS owner_name, u." + COL_USER_PHONE + " AS owner_phone, u." + COL_USER_EMAIL + " AS owner_email "
                + "FROM " + TABLE_OBJETS + " o "
                + "LEFT JOIN " + TABLE_USERS + " u ON o." + COL_OBJ_USER_ID + " = u." + COL_USER_ID + " "
                + "WHERE o." + COL_OBJ_ID + " = ?";
        return db.rawQuery(sql, new String[]{String.valueOf(objetId)});
    }

    public List<Item> getAnnoncesUtilisateur(int userId) {
        List<Item> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_OBJ_ID + ", " + COL_OBJ_TITRE + ", " + COL_OBJ_STATUT + ", "
                        + COL_OBJ_DATE + ", " + COL_OBJ_RETURNED
                        + " FROM " + TABLE_OBJETS
                        + " WHERE " + COL_OBJ_USER_ID + " = ? ORDER BY " + COL_OBJ_ID + " DESC",
                new String[]{String.valueOf(userId)}
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_OBJ_ID));
                String titre = cursor.getString(cursor.getColumnIndexOrThrow(COL_OBJ_TITRE));
                String statut = cursor.getString(cursor.getColumnIndexOrThrow(COL_OBJ_STATUT));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_OBJ_DATE));
                boolean returned = cursor.getInt(cursor.getColumnIndexOrThrow(COL_OBJ_RETURNED)) == 1;
                items.add(new Item(id, titre, statut, date, returned));
            }
            cursor.close();
        }
        return items;
    }

    public int marquerRestitue(int objetId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_OBJ_RETURNED, 1);
        values.put(COL_OBJ_STATUT, "Trouvé");
        return db.update(TABLE_OBJETS, values, COL_OBJ_ID + " = ?", new String[]{String.valueOf(objetId)});
    }

    public int supprimerObjet(int objetId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_OBJETS, COL_OBJ_ID + " = ?", new String[]{String.valueOf(objetId)});
    }
}