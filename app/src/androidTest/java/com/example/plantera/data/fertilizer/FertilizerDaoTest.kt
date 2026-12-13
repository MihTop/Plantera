package com.example.plantera.data.fertilizer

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
class FertilizerDaoTest {

    private lateinit var db: GardenDatabase
    private lateinit var fertilizerDao: FertilizerDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, GardenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        fertilizerDao = db.fertilizerDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun fertilizer(name: String) = Fertilizer(
        id = 0,
        name = name
    )

    @Test
    fun insert_itReturnedFromGetAllFertilizers() = runTest {
        // given
        fertilizerDao.insert(fertilizer("Лимонная кислота"))

        // when
        val all = fertilizerDao.getAllFertilizers().first()

        // then
        assertEquals(1, all.size)
        assertEquals("Лимонная кислота", all[0].name)
        assertTrue(all[0].id > 0)
    }

    @Test
    fun getAllFertilizers_sortedByIdDesc() = runTest {
        // given — вставляем по порядку
        fertilizerDao.insert(fertilizer("Лимонная кислота"))
        fertilizerDao.insert(fertilizer("Навоз"))
        fertilizerDao.insert(fertilizer("Калий"))

        // when
        val all = fertilizerDao.getAllFertilizers().first()

        // then — ORDER BY id DESC: последний вставленный идёт первым
        assertEquals(3, all.size)
        assertEquals("Калий", all[0].name)
        assertEquals("Лимонная кислота", all[2].name)
    }

    @Test
    fun update_changesFields() = runTest {
        // given
        fertilizerDao.insert(fertilizer("Калий"))
        val original = fertilizerDao.getAllFertilizers().first().first()

        // when
        val changed = original.copy(name = "Лимонная кислота")
        fertilizerDao.update(changed)

        // then
        val loaded = fertilizerDao.getAllFertilizers().first()[0]
        assertEquals("Лимонная кислота", loaded.name)
    }

    @Test
    fun delete_removesFertilizer() = runTest {
        // given
        fertilizerDao.insert(fertilizer("Лимонная кислота"))
        fertilizerDao.insert(fertilizer("Навоз"))
        fertilizerDao.insert(fertilizer("Калий"))
        val second = fertilizerDao.getAllFertilizers().first()[1]

        // when
        fertilizerDao.delete(second)

        val all = fertilizerDao.getAllFertilizers().first()
        assertEquals(2, all.size)
        assertTrue(all.none { it.id == second.id })
    }
}