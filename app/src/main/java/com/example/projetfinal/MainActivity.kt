package com.example.projetfinal

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

/**
 * Activité principale qui permet à l'utilisateur de choisir la langue de l'application.
 * Deux boutons permettent de sélectionner l'anglais ou le français.
 */
class MainActivity : AppCompatActivity() {
    private lateinit var englishButton: Button
    private lateinit var frenchButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Récupération des boutons depuis le layout
        englishButton = findViewById(R.id.englishButton)
        frenchButton = findViewById(R.id.frenchButton)

        // Définir l'action à effectuer lors du clic sur le bouton anglais
        englishButton.setOnClickListener {
            setLocale("en") // Changer la langue en anglais
        }

        // Définir l'action à effectuer lors du clic sur le bouton français
        frenchButton.setOnClickListener {
            setLocale("fr") // Changer la langue en français
        }
    }

    /**
     * Change la langue de l'application et redirige vers l'activité de liste des cultures.
     *
     * @param languageCode Le code de langue (ex : "en", "fr").
     */
    private fun setLocale(languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        // Met à jour la configuration avec la nouvelle langue
        val config = Configuration()
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)

        // Lance l'activité principale de gestion des cultures
        val intent = Intent(this, CropListActivity::class.java)
        startActivity(intent)
    }
}