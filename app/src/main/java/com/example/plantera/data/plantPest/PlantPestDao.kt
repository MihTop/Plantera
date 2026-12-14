package com.example.plantera.data.plantPest

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.plantera.data.plant.Plant
import com.example.plantera.data.pest.Pest
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantPestDao {

    @Insert
    suspend fun insert(plantPest: PlantPest)

    @Query("SELECT * FROM plant_pests WHERE plantId = :plantId")
    fun getByPlantId(plantId: Int): Flow<List<PlantPest>>

    @Query("""
        SELECT pests.* FROM pests
        INNER JOIN plant_pests ON pests.id = plant_pests.pestId
        WHERE plant_pests.plantId = :plantId
    """)
    fun getPestsByPlant(plantId: Int): Flow<List<Pest>>

    @Query("""
        SELECT plants.* FROM plants
        INNER JOIN plant_pests ON plants.id = plant_pests.plantId
        WHERE plant_pests.pestId = :pestId
    """)
    fun getPlantsByPest(pestId: Int): Flow<List<Plant>>
}