package com.example.plantera.data.pest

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
class PestDaoTest {

    private lateinit var db: GardenDatabase
    private lateinit var pestDao: PestDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, GardenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        pestDao = db.pestDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun pest(name: String) = Pest(
        id = 0,
        name = name,
        description = "Растенее ед",
        affectedPlants = "Крапуста, дортошка",
        prevention = "Поливать тем-то",
        image = "empty.png"
    )

    @Test
    fun insert_itReturnedFromGetAllPests() = runTest {
        // given
        pestDao.insert(pest("Жук"))

        // when
        val all = pestDao.getAllPests().first()

        // then
        assertEquals(1, all.size)
        assertEquals("Жук", all[0].name)
        assertTrue(all[0].id > 0)
    }

    @Test
    fun getAllPests_sortedByIdDesc() = runTest {
        // given — вставляем по порядку
        pestDao.insert(pest("Жук"))
        pestDao.insert(pest("Червь"))
        pestDao.insert(pest("Слон"))

        // when
        val all = pestDao.getAllPests().first()

        // then — ORDER BY id DESC: последний вставленный идёт первым
        assertEquals(3, all.size)
        assertEquals("Слон", all[0].name)
        assertEquals("Жук", all[2].name)
    }

    @Test
    fun getPestById_existing_returnsCorrectPest() = runTest {
        // given
        pestDao.insert(pest("Жук"))
        val id = pestDao.getAllPests().first().first().id

        // when
        val loaded = pestDao.getPestById(id).first()

        // then
        assertEquals(id, loaded?.id)
        assertEquals("Жук", loaded?.name)
    }

    @Test
    fun update_changesFields() = runTest {
        // given
        pestDao.insert(pest("Жук"))
        val original = pestDao.getAllPests().first().first()

        // when
        val changed = original.copy(name = "Червь")
        pestDao.update(changed)

        // then
        val loaded = pestDao.getPestById(original.id).first()
        assertEquals("Червь", loaded?.name)
    }

    @Test
    fun delete_removesPest() = runTest {
        // given
        pestDao.insert(pest("Жук"))
        pestDao.insert(pest("Червь"))
        pestDao.insert(pest("Слон"))
        val second = pestDao.getAllPests().first()[1]

        // when
        pestDao.delete(second)

        val all = pestDao.getAllPests().first()
        assertEquals(2, all.size)
        assertTrue(all.none { it.id == second.id })
    }
}