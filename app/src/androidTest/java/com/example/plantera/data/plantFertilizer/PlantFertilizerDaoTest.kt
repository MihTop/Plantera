package com.example.plantera.data.plantFertilizer

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.plantera.data.database.GardenDatabase
import com.example.plantera.data.fertilizer.Fertilizer
import com.example.plantera.data.fertilizer.FertilizerDao
import com.example.plantera.data.plant.Plant
import com.example.plantera.data.plant.PlantDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlantFertilizerDaoTest {

    private lateinit var db: GardenDatabase
    private lateinit var plantDao: PlantDao
    private lateinit var fertilizerDao: FertilizerDao
    private lateinit var plantFertilizerDao: PlantFertilizerDao

    private var plantA = 0
    private var plantB = 0
    private var fertA = 0
    private var fertB = 0

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, GardenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        plantDao = db.plantDao()
        fertilizerDao = db.fertilizerDao()
        plantFertilizerDao = db.plantFertilizerDao()

        // Родители для внешних ключей — реальные строки в БД
        runBlocking {
            plantA = plantDao.insert(plant("Томат")).toInt()
            plantB = plantDao.insert(plant("Огурец")).toInt()
            fertA = fertilizerDao.insert(Fertilizer(0, "Сода")).toInt()
            fertB = fertilizerDao.insert(Fertilizer(0, "Сера")).toInt()
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun plant(name: String) = Plant(
        id = 0,
        name = name,
        genus = "Род тестовый",
        description = "Описание",
        tips = "Советы",
        soilTypeAndPh = "Суглинок, pH 6.5",
        daysToMaturity = 100,
        daysToSproutForTransplant = 20,
        imageUrl = null
    )

    @Test
    fun insert_linkStoredInGetFertilizersByPlant() = runTest {
        // given
        plantFertilizerDao.insert(PlantFertilizer(plantA, fertA))

        // when
        val fertilizers = plantFertilizerDao.getFertilizersByPlant(plantA).first()

        // then
        assertEquals(1, fertilizers.size)
        assertEquals("Сода", fertilizers[0].name)
    }

    @Test
    fun getFertilizersByPlant_returnsFertilizerEntities() = runTest {
        // given
        plantFertilizerDao.insert(PlantFertilizer(plantA, fertA))
        plantFertilizerDao.insert(PlantFertilizer(plantA, fertB))

        // when
        val fertilizers = plantFertilizerDao.getFertilizersByPlant(plantA).first()

        // then — возвращаются сущности Fertilizer
        assertEquals(2, fertilizers.size)
        assertEquals(setOf("Сода", "Сера"), fertilizers.map { it.name }.toSet())
    }

    @Test
    fun getFertilizersByPlant_returnsOnlyOwn() = runTest {
        // given — у plantA своё удобрение, у plantB другое
        plantFertilizerDao.insert(PlantFertilizer(plantA, fertA))
        plantFertilizerDao.insert(PlantFertilizer(plantB, fertB))

        // when
        val fertilizers = plantFertilizerDao.getFertilizersByPlant(plantA).first()

        // then — изоляция по plantId
        assertEquals(1, fertilizers.size)
        assertEquals("Сода", fertilizers[0].name)
    }

    @Test
    fun getPlantsByFertilizer_returnsPlantEntities() = runTest {
        // given — одно удобрение у двух растений
        plantFertilizerDao.insert(PlantFertilizer(plantA, fertA))
        plantFertilizerDao.insert(PlantFertilizer(plantB, fertA))

        // when
        val plants = plantFertilizerDao.getPlantsByFertilizer(fertA).first()

        // then — возвращаются сущности Plant
        assertEquals(2, plants.size)
        assertEquals(setOf("Томат", "Огурец"), plants.map { it.name }.toSet())
    }

    @Test
    fun getPlantsByFertilizer_returnsOnlyOwn() = runTest {
        // given — у plantA связи с двумя удобрениями
        plantFertilizerDao.insert(PlantFertilizer(plantA, fertA))
        plantFertilizerDao.insert(PlantFertilizer(plantA, fertB))

        // when
        val plants = plantFertilizerDao.getPlantsByFertilizer(fertA).first()

        // then — только plantA, ровно один раз
        assertEquals(1, plants.size)
        assertEquals(plantA, plants[0].id)
    }

    @Test
    fun getFertilizersByPlant_noLinks_returnsEmpty() = runTest {
        assertTrue(plantFertilizerDao.getFertilizersByPlant(plantB).first().isEmpty())
    }

    @Test
    fun deleteFertilizer_cascadesToLinks() = runTest {
        // given
        plantFertilizerDao.insert(PlantFertilizer(plantA, fertA))
        plantFertilizerDao.insert(PlantFertilizer(plantA, fertB))
        val fertToDelete = fertilizerDao.getAllFertilizers().first().first { it.id == fertA }

        // when
        fertilizerDao.delete(fertToDelete)

        // then — связь с удалённым удобрением исчезла по CASCADE
        val fertilizers = plantFertilizerDao.getFertilizersByPlant(plantA).first()
        assertEquals(1, fertilizers.size)
        assertEquals("Сера", fertilizers[0].name)
    }
}