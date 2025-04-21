package com.example.projetfinal

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

/**
 * Classe DAO (Data Access Object) pour gérer les opérations CRUD des cultures (Crop)
 * dans une base de données SQLite et dans Firebase Realtime Database.
 */
class CropDAO(private val db: SQLiteDatabase) {
    // Référence à la base de données Firebase pour la synchronisation
    private val firebaseDatabase: DatabaseReference =
        FirebaseDatabase.getInstance().getReference("crops")

    /**
     * Insère une culture dans la base de données locale et Firebase.
     * @param crop La culture à insérer
     * @return L'identifiant de la culture insérée
     */
    fun insertCrop(crop: Crop): Long {
        val values = ContentValues().apply {
            put(CropDatabaseHelper.COLUMN_NAME, crop.name)
            put(CropDatabaseHelper.COLUMN_TYPE, crop.type.code)
            put(CropDatabaseHelper.COLUMN_MIN_TEMPERATURE, crop.minTemperature)
            put(CropDatabaseHelper.COLUMN_MAX_TEMPERATURE, crop.maxTemperature)
            put(CropDatabaseHelper.COLUMN_MIN_HUMIDITY, crop.minHumidity)
            put(CropDatabaseHelper.COLUMN_MAX_HUMIDITY, crop.maxHumidity)
            put(CropDatabaseHelper.COLUMN_LATITUDE, crop.latitude)
            put(CropDatabaseHelper.COLUMN_LONGITUDE, crop.longitude)
            put(CropDatabaseHelper.COLUMN_DATE_CHOICE, crop.plantingDate)
            put(CropDatabaseHelper.COLUMN_ADDRESS, crop.address)
            put(CropDatabaseHelper.COLUMN_COMMENTS, crop.comments)
        }

        // Insertion dans SQLite
        val id = db.insert(CropDatabaseHelper.TABLE_CROPS, null, values)

        // Synchronisation avec Firebase si succès
        if (id != -1L) {
            crop.id = id.toInt()
            firebaseDatabase.child(crop.id.toString()).setValue(crop)
        }
        return id
    }

    /**
     * Met à jour une culture existante dans SQLite et Firebase.
     * @param crop La culture à mettre à jour
     * @return Le nombre de lignes affectées
     */
    fun updateCrop(crop: Crop): Int {
        val values = ContentValues().apply {
            put(CropDatabaseHelper.COLUMN_NAME, crop.name)
            put(CropDatabaseHelper.COLUMN_TYPE, crop.type.code)
            put(CropDatabaseHelper.COLUMN_MIN_TEMPERATURE, crop.minTemperature)
            put(CropDatabaseHelper.COLUMN_MAX_TEMPERATURE, crop.maxTemperature)
            put(CropDatabaseHelper.COLUMN_MIN_HUMIDITY, crop.minHumidity)
            put(CropDatabaseHelper.COLUMN_MAX_HUMIDITY, crop.maxHumidity)
            put(CropDatabaseHelper.COLUMN_LATITUDE, crop.latitude)
            put(CropDatabaseHelper.COLUMN_LONGITUDE, crop.longitude)
            put(CropDatabaseHelper.COLUMN_DATE_CHOICE, crop.plantingDate)
            put(CropDatabaseHelper.COLUMN_ADDRESS, crop.address)
            put(CropDatabaseHelper.COLUMN_COMMENTS, crop.comments)
        }

        // Mise à jour dans SQLite
        val rowsAffected = db.update(
            CropDatabaseHelper.TABLE_CROPS,
            values,
            "${CropDatabaseHelper.COLUMN_ID} = ?",
            arrayOf(crop.id.toString())
        )

        // Mise à jour dans Firebase si succès
        if (rowsAffected > 0) {
            firebaseDatabase.child(crop.id.toString()).setValue(crop)
        }
        return rowsAffected
    }

    /**
     * Récupère toutes les cultures enregistrées dans la base de données locale.
     * @return Une liste de cultures
     */
    fun getAllCrops(): List<Crop> {
        val crops = mutableListOf<Crop>()
        val cursor: Cursor = db.query(
            CropDatabaseHelper.TABLE_CROPS,
            null, null, null, null, null, null
        )

        // Parcours des résultats et construction des objets Crop
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_ID))
                val name =
                    cursor.getString(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_NAME))
                val type =
                    cursor.getString(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_TYPE))
                val minTemperature =
                    cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_MIN_TEMPERATURE))
                val maxTemperature =
                    cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_MAX_TEMPERATURE))
                val minHumidity =
                    cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_MIN_HUMIDITY))
                val maxHumidity =
                    cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_MAX_HUMIDITY))
                val latitude =
                    cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_LATITUDE))
                val longitude =
                    cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_LONGITUDE))
                val dateChoice =
                    cursor.getString(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_DATE_CHOICE))
                val address =
                    cursor.getString(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_ADDRESS))
                val comments =
                    cursor.getString(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_COMMENTS))

                // Création de l'objet Crop
                val crop = Crop(
                    id,
                    name,
                    CropType.fromCode(type),
                    minTemperature,
                    maxTemperature,
                    minHumidity,
                    maxHumidity,
                    latitude,
                    longitude,
                    dateChoice,
                    address,
                    comments
                )
                crops.add(crop)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return crops
    }

    /**
     * Récupère une culture par son identifiant.
     * @param id L'identifiant de la culture
     * @return La culture trouvée ou null
     */
    fun getCropById(id: Int): Crop? {
        val cursor: Cursor = db.query(
            CropDatabaseHelper.TABLE_CROPS,
            null,
            "${CropDatabaseHelper.COLUMN_ID} = ?",
            arrayOf(id.toString()),
            null, null, null
        )

        // Si une ligne correspondante est trouvée
        if (cursor.moveToFirst()) {
            val name =
                cursor.getString(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_NAME))
            val type =
                cursor.getString(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_TYPE))
            val minTemperature =
                cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_MIN_TEMPERATURE))
            val maxTemperature =
                cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_MAX_TEMPERATURE))
            val minHumidity =
                cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_MIN_HUMIDITY))
            val maxHumidity =
                cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_MAX_HUMIDITY))
            val latitude =
                cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_LATITUDE))
            val longitude =
                cursor.getDouble(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_LONGITUDE))
            val dateChoice =
                cursor.getString(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_DATE_CHOICE))
            val address =
                cursor.getString(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_ADDRESS))
            val comments =
                cursor.getString(cursor.getColumnIndexOrThrow(CropDatabaseHelper.COLUMN_COMMENTS))
            val crop = Crop(
                id,
                name,
                CropType.fromCode(type),
                minTemperature,
                maxTemperature,
                minHumidity,
                maxHumidity,
                latitude,
                longitude,
                dateChoice,
                address,
                comments
            )
            cursor.close()
            return crop
        }
        cursor.close()
        return null
    }

    /**
     * Supprime une culture de la base de données locale et de Firebase.
     * @param id L'identifiant de la culture à supprimer
     * @return Le nombre de lignes supprimées
     */
    fun deleteCrop(id: Int): Int {
        val rowsDeleted = db.delete(
            CropDatabaseHelper.TABLE_CROPS,
            "${CropDatabaseHelper.COLUMN_ID} = ?",
            arrayOf(id.toString())
        )
        if (rowsDeleted > 0) {
            firebaseDatabase.child(id.toString()).removeValue()
        }
        return rowsDeleted
    }
}
