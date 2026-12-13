package com.example.plantera.data.bedPlant

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.plantera.data.bed.Bed
import com.example.plantera.data.bed.BedDao
import com.example.plantera.data.database.GardenDatabase
import com.example.plantera.data.plant.Plant
import com.example.plantera.data.plant.PlantDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BedPlantDaoTest {

    private lateinit var db: GardenDatabase
    private lateinit var bedPlantDao: BedPlantDao
    private lateinit var bedDao: BedDao
    private lateinit var plantDao: PlantDao

    private var bedId: Int = 0
    private var plantId: Int = 0

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, GardenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        bedPlantDao = db.bedPlantDao()
        bedDao = db.bedDao()
        plantDao = db.plantDao()

        runBlocking {
            bedDao.insert(Bed(id = 0, name = "Любимая", tilesX = 10, tilesY = 5))
            plantDao.insert(
                Plant(
                    id = 0,
                    name = "Томат",
                    genus = "Паслёновые",
                    description = "Описание",
                    tips = "Советы",
                    soilTypeAndPh = "Суглинок, pH 6.5",
                    daysToMaturity = 110,
                    daysToSproutForTransplant = 55,
                    imageUrl = null
                )
            )
            bedId = bedDao.getAllBeds().first().first().id
            plantId = plantDao.getAllPlants().first().first().id
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    // Хелпер: строка посадки в текущей грядке/растении
    private fun bedPlant(posX: Int? = null, posY: Int? = null, date: String = "") =
        BedPlant(id = 0, bedId = bedId, plantId = plantId, plantingDate = date, posX = posX, posY = posY)

    @Test
    fun insertPlanted_appearsInPlantedList() = runTest {
        // given
        val id = bedPlantDao.insert(bedPlant(posX = 1, posY = 2))

        // when
        val planted = bedPlantDao.getPlantedPlantsWithId(bedId).first()

        // then
        assertEquals(1, planted.size)
        assertEquals(id.toInt(), planted[0].bedPlant.id)
        assertEquals(1, planted[0].bedPlant.posX)
        assertEquals(2, planted[0].bedPlant.posY)

        assertEquals("Томат", planted[0].plantName)
    }

    @Test
    fun insertUnplanted_appearsInUnplantedList() = runTest {
        // given — без позиции
        val id = bedPlantDao.insert(bedPlant())

        // when
        val unplanted = bedPlantDao.getUnplantedPlantsWithId(bedId).first()

        // then
        assertEquals(1, unplanted.size)
        assertEquals(id.toInt(), unplanted[0].bedPlant.id)
        assertNull(unplanted[0].bedPlant.posX)
        assertNull(unplanted[0].bedPlant.posY)
    }

    @Test
    fun plantedAndUnplanted_splitCorrectly() = runTest {
        // given
        bedPlantDao.insert(bedPlant())
        bedPlantDao.insert(bedPlant())
        bedPlantDao.insert(bedPlant(1, 3))

        // when
        val planted = bedPlantDao.getPlantedPlantsWithId(bedId).first()
        val unplanted = bedPlantDao.getUnplantedPlantsWithId(bedId).first()

        // then
        assertEquals(1, planted.size)
        assertEquals(2, unplanted.size)
        assertEquals(1, planted[0].bedPlant.posX)
        assertEquals(3, planted[0].bedPlant.posY)
    }

    @Test
    fun updatePosition_movesToPlanted() = runTest {
        // given — изначально непосаженное
        val id = bedPlantDao.insert(bedPlant()).toInt()
        assertTrue(bedPlantDao.getUnplantedPlantsWithId(bedId).first().any { it.bedPlant.id == id })

        // when
        bedPlantDao.updatePosition(id, posX = 4, posY = 5)

        // then — переехало в посаженные, позиции проставлены
        val planted = bedPlantDao.getPlantedPlantsWithId(bedId).first()
        assertEquals(1, planted.size)
        assertEquals(4, planted[0].bedPlant.posX)
        assertEquals(5, planted[0].bedPlant.posY)
    }

    @Test
    fun updatePlantingDate_changesDate() = runTest {
        // given
        val id = bedPlantDao.insert(bedPlant(date = "")).toInt()

        // when
        bedPlantDao.updatePlantingDate(id, "2026-05-01")

        // then
        val unplanted = bedPlantDao.getUnplantedPlantsWithId(bedId).first()
        assertEquals("2026-05-01", unplanted[0].bedPlant.plantingDate)
    }

    @Test
    fun removePosition_returnsToUnplanted() = runTest {
        // given — посаженное
        val id = bedPlantDao.insert(bedPlant(2, 2)).toInt()
        assertEquals(1, bedPlantDao.getPlantedPlantsWithId(bedId).first().size)

        // when
        bedPlantDao.removePosition(id)

        // then — снова непосаженное, позиции null
        val unplanted = bedPlantDao.getUnplantedPlantsWithId(bedId).first()
        assertEquals(1, unplanted.size)
        assertNull(unplanted[0].bedPlant.posX)
        assertNull(unplanted[0].bedPlant.posY)
    }

    @Test
    fun deleteById_removesOnlyThatRow() = runTest {
        // given
        val keep = bedPlantDao.insert(bedPlant(1, 1)).toInt()
        val remove = bedPlantDao.insert(bedPlant(2, 2)).toInt()

        // when
        bedPlantDao.deleteById(remove)

        // then
        val planted = bedPlantDao.getPlantedPlantsWithId(bedId).first()
        assertEquals(1, planted.size)
        assertEquals(keep, planted[0].bedPlant.id)
    }

    @Test
    fun deleteAllBedPlantsByBed_removesAllForBed() = runTest {
        // given
        bedPlantDao.insert(bedPlant(1, 1))
        bedPlantDao.insert(bedPlant())
        bedPlantDao.insert(bedPlant(3, 3))

        // when
        bedPlantDao.deleteAllBedPlantsByBed(bedId)

        // then
        assertEquals(0, bedPlantDao.getPlantedPlantsWithId(bedId).first().size)
        assertEquals(0, bedPlantDao.getUnplantedPlantsWithId(bedId).first().size)
    }

    @Test
    fun removeResizedPosition_resetsOnlyOutsideNewSize() = runTest {
        // given — две посаженные: внутри новых границ и за ними
        val inside = bedPlantDao.insert(bedPlant(1, 1)).toInt()
        val outside = bedPlantDao.insert(bedPlant(9, 9)).toInt()

        // when — «уменьшили» грядку до 5x5
        bedPlantDao.removeResizedPosition(bedId, posX = 5, posY = 5)

        // then — сброшена только вышедшая за границы
        val planted = bedPlantDao.getPlantedPlantsWithId(bedId).first()
        val unplanted = bedPlantDao.getUnplantedPlantsWithId(bedId).first()
        assertEquals(1, planted.size)
        assertEquals(inside, planted[0].bedPlant.id)
        assertEquals(1, unplanted.size)
        assertEquals(outside, unplanted[0].bedPlant.id)
    }
}