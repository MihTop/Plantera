package com.example.plantera.data.plantPest

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.plantera.data.database.GardenDatabase
import com.example.plantera.data.pest.Pest
import com.example.plantera.data.pest.PestDao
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
class PlantPestDaoTest {

    private lateinit var db: GardenDatabase
    private lateinit var plantDao: PlantDao
    private lateinit var pestDao: PestDao
    private lateinit var plantPestDao: PlantPestDao

    private var plantA = 0
    private var plantB = 0
    private var pestA = 0
    private var pestB = 0

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, GardenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        plantDao = db.plantDao()
        pestDao = db.pestDao()
        plantPestDao = db.plantPestDao()

        // Родители для внешних ключей — реальные строки в БД
        runBlocking {
            plantA = plantDao.insert(plant("Томат")).toInt()
            plantB = plantDao.insert(plant("Огурец")).toInt()
            pestA = pestDao.insert(pest("Тля")).toInt()
            pestB = pestDao.insert(pest("Гниение")).toInt()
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

    private fun pest(name: String) = Pest(
        id = 0,
        name = name,
        description = "Описание вредителя",
        prevention = "Меры профилактики",
        image = "https://example.com/pest.png"
    )

    @Test
    fun insert_linkStoredInGetByPlantId() = runTest {
        // given
        plantPestDao.insert(PlantPest(plantA, pestA))

        // when
        val links = plantPestDao.getByPlantId(plantA).first()

        // then
        assertEquals(1, links.size)
        assertEquals(plantA, links[0].plantId)
        assertEquals(pestA, links[0].pestId)
    }

    @Test
    fun getPestsByPlant_returnsPestEntities() = runTest {
        // given
        plantPestDao.insert(PlantPest(plantA, pestA))
        plantPestDao.insert(PlantPest(plantA, pestB))

        // when
        val pests = plantPestDao.getPestsByPlant(plantA).first()

        // then — возвращаются сущности Pest, а не связи
        assertEquals(2, pests.size)
        assertEquals(setOf("Тля", "Гниение"), pests.map { it.name }.toSet())
    }

    @Test
    fun getPestsByPlant_returnsOnlyOwnPests() = runTest {
        // given — у plantA свой вредитель, у plantB другой
        plantPestDao.insert(PlantPest(plantA, pestA))
        plantPestDao.insert(PlantPest(plantB, pestB))

        // when
        val pests = plantPestDao.getPestsByPlant(plantA).first()

        // then — изоляция по plantId
        assertEquals(1, pests.size)
        assertEquals("Тля", pests[0].name)
    }

    @Test
    fun getPlantsByPest_returnsPlantEntities() = runTest {
        // given — один вредитель у двух растений
        plantPestDao.insert(PlantPest(plantA, pestA))
        plantPestDao.insert(PlantPest(plantB, pestA))

        // when
        val plants = plantPestDao.getPlantsByPest(pestA).first()

        // then — возвращаются сущности Plant
        assertEquals(2, plants.size)
        assertEquals(setOf("Томат", "Огурец"), plants.map { it.name }.toSet())
    }

    @Test
    fun getPlantsByPest_returnsOnlyOwnPlants() = runTest {
        // given — у plantA связь с pestA и pestB
        plantPestDao.insert(PlantPest(plantA, pestA))
        plantPestDao.insert(PlantPest(plantA, pestB))

        // when
        val plants = plantPestDao.getPlantsByPest(pestA).first()

        // then — только plantA, и ровно один раз
        assertEquals(1, plants.size)
        assertEquals(plantA, plants[0].id)
    }

    @Test
    fun getPestsByPlant_noLinks_returnsEmpty() = runTest {
        assertTrue(plantPestDao.getPestsByPlant(plantB).first().isEmpty())
    }

    @Test
    fun deletePest_cascadesToLinks() = runTest {
        // given
        plantPestDao.insert(PlantPest(plantA, pestA))
        plantPestDao.insert(PlantPest(plantA, pestB))
        val pestToDelete = pestDao.getPestById(pestA).first()!!

        // when
        pestDao.delete(pestToDelete)

        // then — связь с удалённым вредителем исчезла по CASCADE
        val links = plantPestDao.getByPlantId(plantA).first()
        assertEquals(1, links.size)
        assertEquals(pestB, links[0].pestId)
    }
}