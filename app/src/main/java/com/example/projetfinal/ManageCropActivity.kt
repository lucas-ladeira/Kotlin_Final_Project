package com.example.projetfinal

import android.app.DatePickerDialog
import android.database.sqlite.SQLiteDatabase
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Activité permettant à l'utilisateur d'ajouter ou de modifier une culture.
 */
class ManageCropActivity : AppCompatActivity() {
    // Déclaration des champs de saisie
    private lateinit var editTxtCropName: EditText
    private lateinit var editTxtMaxTemp: EditText
    private lateinit var editTxtMinTemp: EditText
    private lateinit var editTxtMinHum: EditText
    private lateinit var editTxtMaxHum: EditText
    private lateinit var editTxtLatitude: EditText
    private lateinit var editTxtLongitude: EditText
    private lateinit var editTxtComments: EditText
    private lateinit var editTxtPlantingDate: EditText
    private lateinit var rdGroupCropType: RadioGroup
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button

    private var cropId: Int = -1
    private var plantingDate: String = ""

    private lateinit var dbHelper: CropDatabaseHelper
    private lateinit var db: SQLiteDatabase
    private lateinit var cropDAO: CropDAO

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_crop)

        // Initialisation de la base de données
        dbHelper = CropDatabaseHelper(this)
        db = dbHelper.writableDatabase
        cropDAO = CropDAO(db)

        // Liaison des composants UI
        editTxtCropName = findViewById(R.id.editTxtCropName)
        editTxtMaxTemp = findViewById(R.id.editTxtMaxTemp)
        editTxtMinTemp = findViewById(R.id.editTxtMinTemp)
        editTxtMinHum = findViewById(R.id.editTxtMinHum)
        editTxtMaxHum = findViewById(R.id.editTxtMaxHum)
        editTxtLatitude = findViewById(R.id.editTxtLatitude)
        editTxtLongitude = findViewById(R.id.editTxtLongitude)
        editTxtComments = findViewById(R.id.editTxtComments)
        editTxtPlantingDate = findViewById(R.id.editTxtPlantingDate)
        rdGroupCropType = findViewById(R.id.rdGroupCropType)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)

        // Vérifie si l'on modifie une culture existante
        cropId = intent.getIntExtra("crop_id", -1)

        if (cropId != -1) {
            val crop = cropDAO.getCropById(cropId)
            if (crop != null) {
                // Remplir les champs avec les données existantes
                editTxtCropName.setText(crop.name)
                editTxtMaxTemp.setText(crop.maxTemperature.toString())
                editTxtMinTemp.setText(crop.minTemperature.toString())
                editTxtMinHum.setText(crop.minHumidity.toString())
                editTxtMaxHum.setText(crop.maxHumidity.toString())
                editTxtLatitude.setText(crop.latitude.toString())
                editTxtLongitude.setText(crop.longitude.toString())
                editTxtComments.setText(crop.comments)
                editTxtPlantingDate.setText(crop.plantingDate)
                when (crop.type) {
                    CropType.CEREAL -> rdGroupCropType.check(R.id.rdBtnCereal)
                    CropType.VEGETABLE -> rdGroupCropType.check(R.id.rdBtnVegetable)
                    CropType.FRUIT -> rdGroupCropType.check(R.id.rdBtnFruit)
                }
            }
        }

        // Affiche le sélecteur de date lorsqu'on clique sur le champ date
        editTxtPlantingDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, dayOfMonth)
                    plantingDate = SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.getDefault()
                    ).format(selectedDate.time)
                    editTxtPlantingDate.setText(plantingDate)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        }

        // Sauvegarder les données entrées par l'utilisateur
        btnSave.setOnClickListener {
            val name = editTxtCropName.text.toString()
            val minTemp = editTxtMinTemp.text.toString().toDoubleOrNull() ?: 0.0
            val maxTemp = editTxtMaxTemp.text.toString().toDoubleOrNull() ?: 0.0
            val minHum = editTxtMinHum.text.toString().toDoubleOrNull() ?: 0.0
            val maxHum = editTxtMaxHum.text.toString().toDoubleOrNull() ?: 0.0
            val latitude = editTxtLatitude.text.toString().toDoubleOrNull() ?: 0.0
            val longitude = editTxtLongitude.text.toString().toDoubleOrNull() ?: 0.0
            val plantingDate = editTxtPlantingDate.text.toString()
            val comments = if (editTxtComments.text.toString()
                    .isBlank()
            ) null else editTxtComments.text.toString()

            // Déterminer le type de culture sélectionné
            val selectedType: CropType = when (rdGroupCropType.checkedRadioButtonId) {
                R.id.rdBtnCereal -> CropType.CEREAL
                R.id.rdBtnVegetable -> CropType.VEGETABLE
                R.id.rdBtnFruit -> CropType.FRUIT
                else -> CropType.CEREAL
            }

            // Récupère l'adresse à partir des coordonnées GPS
            getAddressFromCoordinates(latitude, longitude) { visibleAddress ->
                val crop = Crop(
                    cropId,
                    name,
                    selectedType,
                    minTemp,
                    maxTemp,
                    minHum,
                    maxHum,
                    latitude,
                    longitude,
                    plantingDate,
                    visibleAddress,
                    comments.toString()
                )

                // Insère ou met à jour la culture dans la base de données
                if (cropId == -1) {
                    cropDAO.insertCrop(crop)
                } else {
                    cropDAO.updateCrop(crop)
                }

                setResult(RESULT_OK)
                finish()
            }
        }

        // Annuler l'action
        btnCancel.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }

    /**
     * Utilise le service Geocoder pour convertir les coordonnées GPS en adresse lisible.
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun getAddressFromCoordinates(
        latitude: Double,
        longitude: Double,
        callback: (String) -> Unit
    ) {
        val geocoder = Geocoder(this, Locale.getDefault())

        geocoder.getFromLocation(
            latitude, longitude, 1, @RequiresApi(Build.VERSION_CODES.TIRAMISU)
            object : Geocoder.GeocodeListener {
                override fun onGeocode(addresses: MutableList<Address>) {
                    if (addresses.isNotEmpty()) {
                        // Récupérer la première adresse de la liste
                        val address = addresses[0]
                        // Extraire la première ligne de l'adresse (généralement l'adresse complète)
                        val visibleAddress = address.getAddressLine(0) ?: "Adresse inconnue"
                        // Retourner l'adresse visible via le callback
                        callback(visibleAddress)
                    } else {
                        // Aucune adresse trouvée, retourner un message par défaut
                        callback("Unknown address")
                    }
                }

                /*
                 * Méthode appelée en cas d'erreur lors de la requête Geocoder.
                 * Elle reçoit un message d'erreur qui peut être utilisé pour le débogage.
                 */
                override fun onError(errorMessage: String?) {
                    errorMessage?.let {
                        // Enregistrer l'erreur dans les logs pour le débogage
                        Log.e("Geocoder", "Error when retrieving address : $it")
                    }
                    // Retourner un message d'erreur via le callback
                    callback("Error when retrieving address")
                }
            })
    }
}