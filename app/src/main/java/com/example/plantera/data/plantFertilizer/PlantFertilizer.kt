package com.example.plantera.data.plantFertilizer

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.example.plantera.data.fertilizer.Fertilizer
import com.example.plantera.data.plant.Plant

@Entity(
    tableName = "plant_fertilizers",
    primaryKeys = ["plantId", "fertilizerId"],
    foreignKeys = [
        ForeignKey(
            entity = Plant::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Fertilizer::class,
            parentColumns = ["id"],
            childColumns = ["fertilizerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("plantId"), Index("fertilizerId")]
)
data class PlantFertilizer(
    val plantId: Int,
    val fertilizerId: Int
)