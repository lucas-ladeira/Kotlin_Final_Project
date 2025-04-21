package com.example.projetfinal

/**
 * Enumération représentant les types de cultures disponibles.
 * Chaque type est associé à un code string pour le stockage en base de données.
 */
enum class CropType(val code: String) {
    CEREAL("cereal"),
    VEGETABLE("vegetable"),
    FRUIT("fruit");

    companion object {
        /**
         * Retourne l'instance CropType correspondant à un code donné.
         * Si le code n'est pas reconnu, retourne par défaut CEREAL.
         *
         * @param code Le code string à convertir en CropType.
         * @return Le CropType correspondant.
         */
        fun fromCode(code: String): CropType {
            return values().firstOrNull { it.code == code } ?: CEREAL
        }
    }
}