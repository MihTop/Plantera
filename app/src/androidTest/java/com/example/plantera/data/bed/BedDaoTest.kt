package com.example.plantera.data.bed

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
class BedDaoTest {

    private lateinit var db: GardenDatabase
    private lateinit var bedDao: BedDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, GardenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        bedDao = db.bedDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun bed(name: String) = Bed(
        id = 0,
        name = name,
        tilesX = 5,
        tilesY = 5
    )

    @Test
    fun insert_itReturnedFromGetAllBeds() = runTest {
        // given
        bedDao.insert(bed("Любимая"))

        // when
        val all = bedDao.getAllBeds().first()

        // then
        assertEquals(1, all.size)
        assertEquals("Любимая", all[0].name)
        assertTrue(all[0].id > 0)
    }

    @Test
    fun getAllBeds_sortedByIdDesc() = runTest {
        // given — вставляем по порядку
        bedDao.insert(bed("Первый"))
        bedDao.insert(bed("Второй"))
        bedDao.insert(bed("Третий"))

        // when
        val all = bedDao.getAllBeds().first()

        // then — ORDER BY id DESC: последний вставленный идёт первым
        assertEquals(3, all.size)
        assertEquals("Третий", all[0].name)
        assertEquals("Первый", all[2].name)
    }

    @Test
    fun getAllBedsAsList_sortedByIdDesc() = runTest {
        // given — вставляем по порядку
        bedDao.insert(bed("Первый"))
        bedDao.insert(bed("Второй"))
        bedDao.insert(bed("Третий"))

        // when
        val all = bedDao.getAllBedsList()

        // then — ORDER BY id DESC: последний вставленный идёт первым
        assertEquals(3, all.size)
        assertEquals("Третий", all[0].name)
        assertEquals("Первый", all[2].name)
    }

    @Test
    fun getBedById_existing_returnsCorrectBed() = runTest {
        // given
        bedDao.insert(bed("Любимая"))
        val id = bedDao.getAllBeds().first().first().id

        // when
        val loaded = bedDao.getBedById(id).first()

        // then
        assertEquals(id, loaded?.id)
        assertEquals("Любимая", loaded?.name)
        assertEquals(5, loaded?.tilesX)
    }

    @Test
    fun update_changesFields() = runTest {
        // given
        bedDao.insert(bed("Любимая"))
        val original = bedDao.getAllBeds().first().first()

        // when
        val changed = original.copy(name = "НеЛюбимая")
        bedDao.update(changed)

        // then
        val loaded = bedDao.getBedById(original.id).first()
        assertEquals("НеЛюбимая", loaded?.name)
        assertEquals(5, loaded?.tilesX)
    }

    @Test
    fun delete_removesBed() = runTest {
        // given
        bedDao.insert(bed("Первая"))
        bedDao.insert(bed("Вторая"))
        val first = bedDao.getAllBeds().first().first()

        // when
        bedDao.delete(first)

        val all = bedDao.getAllBeds().first()
        assertEquals(1, all.size)
        assertTrue(all.none { it.id == first.id })
    }
}