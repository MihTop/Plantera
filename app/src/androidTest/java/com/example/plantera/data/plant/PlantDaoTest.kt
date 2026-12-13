package com.example.plantera.data.plant

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.plantera.data.database.GardenDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlantDaoTest {

    private lateinit var db: GardenDatabase
    private lateinit var plantDao: PlantDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, GardenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        plantDao = db.plantDao()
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
    fun insert_itReturnedFromGetAllPlants() = runTest {
        // given
        plantDao.insert(plant("Капуста"))

        // when
        val all = plantDao.getAllPlants().first()

        // then
        assertEquals(1, all.size)
        assertEquals("Капуста", all[0].name)
        assertTrue(all[0].id > 0) // autoGenerate проставил id
    }

    @Test
    fun getAllPlants_sortedByIdDesc() = runTest {
        // given — вставляем по порядку
        plantDao.insert(plant("Первый"))
        plantDao.insert(plant("Второй"))
        plantDao.insert(plant("Третий"))

        // when
        val all = plantDao.getAllPlants().first()

        // then — ORDER BY id DESC: последний вставленный идёт первым
        assertEquals(3, all.size)
        assertEquals("Третий", all[0].name)
        assertEquals("Первый", all[2].name)
    }

    @Test
    fun getPlantById_existing_returnsCorrectPlant() = runTest {
        // given
        plantDao.insert(plant("Томат"))
        val id = plantDao.getAllPlants().first().first().id

        // when
        val loaded = plantDao.getPlantById(id).first()

        // then
        assertEquals(id, loaded.id)
        assertEquals("Томат", loaded.name)
        assertEquals("Род тестовый", loaded.genus)
        assertEquals(100, loaded.daysToMaturity)
    }

    @Test
    fun update_changesFields() = runTest {
        // given
        plantDao.insert(plant("Перец"))
        val original = plantDao.getAllPlants().first().first()

        // when
        val changed = original.copy(name = "Перец острый", daysToMaturity = 130)
        plantDao.update(changed)

        // then
        val loaded = plantDao.getPlantById(original.id).first()
        assertEquals("Перец острый", loaded.name)
        assertEquals(130, loaded.daysToMaturity)
    }

    @Test
    fun delete_removesPlant() = runTest {
        // given
        plantDao.insert(plant("Огурец"))
        plantDao.insert(plant("Клубника"))
        val first = plantDao.getAllPlants().first().first() // последний вставленный (id DESC)

        // when
        plantDao.delete(first)

        // then — осталась одна запись, удалённого id больше нет
        val all = plantDao.getAllPlants().first()
        assertEquals(1, all.size)
        assertTrue(all.none { it.id == first.id })
    }

    @Test
    fun insert_nullableImageUrl_storedAsNull() = runTest {
        // given
        plantDao.insert(plant("Лук"))

        // when
        val loaded = plantDao.getAllPlants().first().first()

        // then
        assertEquals(null, loaded.imageUrl)
    }
}