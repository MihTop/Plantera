package com.example.plantera.data.plantFertilizer

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.plantera.data.fertilizer.Fertilizer
import com.example.plantera.data.plant.Plant
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantFertilizerDao {

    @Insert
    suspend fun insert(plantFertilizer: PlantFertilizer)

    @Query("""
    SELECT fertilizers.* FROM fertilizers
    INNER JOIN plant_fertilizers ON fertilizers.id = plant_fertilizers.fertilizerId
    WHERE plant_fertilizers.plantId = :plantId
    """)
    fun getFertilizersByPlant(plantId: Int): Flow<List<Fertilizer>>

    @Query("""
    SELECT plants.* FROM plants
    INNER JOIN plant_fertilizers ON plants.id = plant_fertilizers.plantId
    WHERE plant_fertilizers.fertilizerId = :fertilizerId
    """)
    fun getPlantsByFertilizer(fertilizerId: Int): Flow<List<Plant>>
}