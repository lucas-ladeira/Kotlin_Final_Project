package com.example.projetfinal

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

/**
 * Adaptateur personnalisé pour afficher une liste de cultures (Crop) dans une ListView.
 */
class CropAdapter(
    private val context: Context,
    private var crops: MutableList<Crop>
) : BaseAdapter() {
    // Retourne le nombre total d'éléments dans la liste
    override fun getCount(): Int = crops.size

    // Retourne l'objet Crop à une position donnée
    override fun getItem(position: Int): Crop = crops[position]

    // Retourne l'identifiant de l'élément (ici, la position)
    override fun getItemId(position: Int): Long = position.toLong()

    // Retourne la vue d'un élément de la liste
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.crop_list_item, parent, false)
        val crop = getItem(position)

        // Références aux éléments de la vue
        val imageView = view.findViewById<ImageView>(R.id.img_item)
        val txtViewCropName = view.findViewById<TextView>(R.id.txtViewCropName)
        val txtViewCropType = view.findViewById<TextView>(R.id.txtViewCropType)
        val txtViewCropTemperatures = view.findViewById<TextView>(R.id.txtViewCropTemperatures)
        val txtViewCropHumidities = view.findViewById<TextView>(R.id.txtViewCropHumidities)
        val txtViewCropPlantingDate = view.findViewById<TextView>(R.id.txtViewCropPlantingDate)
        val txtViewCropAddress = view.findViewById<TextView>(R.id.txtViewCropAddress)

        // Remplissage des champs avec les données de la culture
        txtViewCropName.text = crop.name
        txtViewCropTemperatures.text =
            "${"%.1f".format(crop.minTemperature)}°C / ${"%.1f".format(crop.maxTemperature)}°C"
        txtViewCropHumidities.text =
            "${"%.1f".format(crop.minHumidity)}% / ${"%.1f".format(crop.maxHumidity)}%"
        txtViewCropPlantingDate.text = crop.plantingDate
        txtViewCropAddress.text = crop.address

        // Définition de l'image et du texte selon le type de culture
        when (crop.type) {
            CropType.CEREAL -> {
                imageView.setImageResource(R.drawable.cereals)
                txtViewCropType.text = context.getString(R.string.cereal_text)
            }

            CropType.VEGETABLE -> {
                imageView.setImageResource(R.drawable.vegetables)
                txtViewCropType.text = context.getString(R.string.vegetable_text)
            }

            CropType.FRUIT -> {
                imageView.setImageResource(R.drawable.fruits)
                txtViewCropType.text = context.getString(R.string.fruit_text)
            }

            else -> {
                imageView.setImageResource(R.drawable.logo)
                txtViewCropType.text = context.getString(R.string.unknown_type)
            }
        }

        return view
    }

    /**
     * Met à jour la liste des cultures et notifie l'adaptateur.
     */
    fun updateCrops(newCrops: MutableList<Crop>) {
        crops = newCrops
        notifyDataSetChanged()
    }
}