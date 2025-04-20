package com.example.projetfinal

enum class CropType(val code: String) {
    CEREAL("cereal"),
    VEGETABLE("vegetable"),
    FRUIT("fruit");

    companion object {
        fun fromCode(code: String): CropType {
            return values().firstOrNull { it.code == code } ?: CEREAL
        }
    }
}