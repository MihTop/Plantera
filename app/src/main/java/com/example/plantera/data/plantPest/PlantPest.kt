package com.example.plantera.data.plantPest

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.example.plantera.data.pest.Pest
import com.example.plantera.data.plant.Plant

@Entity(
    tableName = "plant_pests",
    primaryKeys = ["plantId", "pestId"],
    foreignKeys = [
        ForeignKey(
            entity = Plant::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Pest::class,
            parentColumns = ["id"],
            childColumns = ["pestId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("plantId"), Index("pestId")]
)
data class PlantPest(
    val plantId: Int,
    val pestId: Int
)