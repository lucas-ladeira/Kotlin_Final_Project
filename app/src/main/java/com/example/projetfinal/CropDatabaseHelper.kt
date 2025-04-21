package com.example.projetfinal

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Classe responsable de la création et de la gestion de la base de données locale SQLite.
 */
class CropDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        // Nom du fichier de base de données
        const val DATABASE_NAME = "crop_database.db"

        // Version de la base de données (utile pour les mises à jour)
        const val DATABASE_VERSION = 1

        // Nom de la table principale
        const val TABLE_CROPS = "crops"

        // Colonnes de la table
        const val COLUMN_ID = "id"
        const val COLUMN_NAME = "name"
        const val COLUMN_TYPE = "type"
        const val COLUMN_MIN_TEMPERATURE = "min_temperature"
        const val COLUMN_MAX_TEMPERATURE = "max_temperature"
        const val COLUMN_MIN_HUMIDITY = "min_humidity"
        const val COLUMN_MAX_HUMIDITY = "max_humidity"
        const val COLUMN_LATITUDE = "latitude"
        const val COLUMN_LONGITUDE = "longitude"
        const val COLUMN_DATE_CHOICE = "date_choice"
        const val COLUMN_ADDRESS = "address"
        const val COLUMN_COMMENTS = "comments"
    }

    /**
     * Méthode appelée lors de la première création de la base de données.
     * Elle crée la table "crops" avec toutes les colonnes nécessaires.
     */
    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = """
            CREATE TABLE $TABLE_CROPS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_TYPE TEXT NOT NULL,
                $COLUMN_MIN_TEMPERATURE REAL NOT NULL,
                $COLUMN_MAX_TEMPERATURE REAL NOT NULL,
                $COLUMN_MIN_HUMIDITY REAL NOT NULL,
                $COLUMN_MAX_HUMIDITY REAL NOT NULL,
                $COLUMN_LATITUDE REAL NOT NULL,
                $COLUMN_LONGITUDE REAL NOT NULL,
                $COLUMN_DATE_CHOICE TEXT NOT NULL,
                $COLUMN_ADDRESS TEXT NOT NULL,
                $COLUMN_COMMENTS TEXT
            )
        """.trimIndent()

        // Exécution de la requête SQL de création de la table
        db?.execSQL(createTableQuery)
    }

    /**
     * Méthode appelée lorsqu'une mise à jour de version de la base de données est nécessaire.
     * Elle supprime l'ancienne table et la recrée (perte de données si non sauvegardées ailleurs).
     */
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // Suppression de la table existante si elle existe
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_CROPS")

        // Récréation de la base
        onCreate(db)
    }
}