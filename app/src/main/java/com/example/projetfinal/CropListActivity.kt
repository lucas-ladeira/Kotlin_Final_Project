package com.example.projetfinal

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteDatabase
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.widget.ListView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * Activité principale affichant la liste des cultures.
 * Elle intègre des capteurs pour surveiller la température et l'humidité,
 * et permet d'ajouter, modifier ou supprimer des cultures.
 */
class CropListActivity : AppCompatActivity() {
    private lateinit var listViewCrops: ListView
    private lateinit var adapter: CropAdapter
    private lateinit var dbHelper: CropDatabaseHelper
    private lateinit var db: SQLiteDatabase
    private lateinit var cropDAO: CropDAO
    private lateinit var addButton: FloatingActionButton
    private lateinit var txtViewCurrentTemp: TextView
    private lateinit var txtViewCurrentHum: TextView

    // Variables pour stocker les valeurs actuelles des capteurs
    private var currentTemperature: Double = 0.0
    private var currentHumidity: Double = 0.0

    private lateinit var notificationHelper: NotificationHelper

    // Permet de gérer le retour d'une activité (ajout ou modification d'une culture)
    private val startForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                refreshCrops()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crop_list)

        // Initialisation de la base de données
        dbHelper = CropDatabaseHelper(this)
        db = dbHelper.writableDatabase
        cropDAO = CropDAO(db)

        notificationHelper = NotificationHelper(this)

        // Demande de permission de notification pour Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }

        // Initialisation des éléments de l'interface
        listViewCrops = findViewById(R.id.listViewCrops)
        adapter = CropAdapter(this, mutableListOf())
        listViewCrops.adapter = adapter
        refreshCrops()

        addButton = findViewById(R.id.addButton)
        txtViewCurrentTemp = findViewById(R.id.txtViewCurrentTemperature)
        txtViewCurrentHum = findViewById(R.id.txtViewCurrentHumidity)

        txtViewCurrentTemp.text = "-°C"
        txtViewCurrentHum.text = "-%"

        // Clic court : ouvrir une culture pour la modifier
        listViewCrops.setOnItemClickListener { _, _, position, _ ->
            val crop = adapter.getItem(position)
            val intent = Intent(this, ManageCropActivity::class.java)
            intent.putExtra("crop_id", crop.id)
            startForResult.launch(intent)
        }

        // Clic long : supprimer une culture après confirmation
        listViewCrops.setOnItemLongClickListener { _, _, position, _ ->
            val crop = adapter.getItem(position)
            AlertDialog.Builder(this)
                .setTitle("Delete crop")
                .setMessage("Are you sure you want to delete ${crop.name}?")
                .setPositiveButton("Yes") { _, _ ->
                    cropDAO.deleteCrop(crop.id)
                    refreshCrops()
                }
                .setNegativeButton("No", null)
                .show()
            true
        }

        // Bouton flottant : ajouter une nouvelle culture
        addButton.setOnClickListener {
            val intent = Intent(this, ManageCropActivity::class.java)
            startForResult.launch(intent)
        }

        // Gestion des capteurs : température et humidité
        val sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val temperatureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)
        val humiditySensor = sensorManager.getDefaultSensor(Sensor.TYPE_RELATIVE_HUMIDITY)

        // Température ambiante
        if (temperatureSensor == null) {
            txtViewCurrentTemp.text = getString(R.string.unavailable_temperature)
        } else {
            sensorManager.registerListener(
                object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent?) {
                        event ?: return
                        if (event.sensor.type != Sensor.TYPE_AMBIENT_TEMPERATURE) return

                        val temp = event.values[0].toDouble()

                        // Filtrage des valeurs non réalistes
                        if (temp in -273.1..100.0) {
                            currentTemperature = temp
                            txtViewCurrentTemp.text = "%.1f°C".format(currentTemperature)
                            checkTemperatureLimits()
                        }
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                },
                temperatureSensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        // Humidité relative
        if (humiditySensor == null) {
            txtViewCurrentHum.text = getString(R.string.unavailable_humidity)
        } else {
            sensorManager.registerListener(
                object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent?) {
                        event ?: return
                        if (event.sensor.type != Sensor.TYPE_RELATIVE_HUMIDITY) return
                        val humid = event.values[0].toDouble()

                        if (humid in 0.0..100.0) {
                            currentHumidity = humid
                            txtViewCurrentHum.text = "%.1f%%".format(currentHumidity)
                            checkHumidityLimits()
                        }
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                },
                humiditySensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    /**
     * Recharge la liste des cultures à partir de la base locale.
     */
    private fun refreshCrops() {
        val crops = cropDAO.getAllCrops()
        adapter.updateCrops(crops.toMutableList())
    }

    /**
     * Vérifie si la température actuelle dépasse les limites des cultures.
     */
    private fun checkTemperatureLimits() {
        val crops = cropDAO.getAllCrops()

        for (crop in crops) {
            if (currentTemperature > crop.maxTemperature) {
                notificationHelper.showTemperatureAlert(crop, true)
            }
            if (currentTemperature < crop.minTemperature) {
                notificationHelper.showTemperatureAlert(crop, false)
            }
        }
    }

    /**
     * Vérifie si l'humidité actuelle dépasse les limites des cultures.
     */
    private fun checkHumidityLimits() {
        val crops = cropDAO.getAllCrops()

        for (crop in crops) {
            if (currentHumidity > crop.maxHumidity) {
                notificationHelper.showHumidityAlert(crop, true)
            }
            if (currentHumidity < crop.minHumidity) {
                notificationHelper.showHumidityAlert(crop, false)
            }
        }
    }
}