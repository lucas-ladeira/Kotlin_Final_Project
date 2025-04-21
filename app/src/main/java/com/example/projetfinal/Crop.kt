package com.example.projetfinal

/**
 * Classe de données représentant une culture agricole.
 */
data class Crop(
    var id: Int = 0,                        // Identifiant unique de la culture
    var name: String = "",                  // Nom de la culture
    var type: CropType = CropType.CEREAL,   // Type de culture (CÉRÉALE, LÉGUME, FRUIT)
    var minTemperature: Double = 0.0,       // Température minimale recommandée (en °C)
    var maxTemperature: Double = 0.0,       // Température maximale tolérée (en °C)
    var minHumidity: Double = 0.0,          // Humidité minimale recommandée (en %)
    var maxHumidity: Double = 0.0,          // Humidité maximale tolérée (en %)
    var latitude: Double = 0.0,             // Latitude de l'emplacement de la culture
    var longitude: Double = 0.0,            // Longitude de l'emplacement de la culture
    var plantingDate: String = "",          // Date de plantation (format : jj/MM/aaaa)
    var address: String = "",               // Adresse visible de l'emplacement
    var comments: String = ""               // Commentaires ou notes supplémentaires
)