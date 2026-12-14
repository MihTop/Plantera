package com.example.plantera.data.timetable

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.plantera.data.bed.Bed
import com.example.plantera.data.bed.BedDao
import com.example.plantera.data.database.GardenDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TimetableDaoTest {

    private lateinit var db: GardenDatabase
    private lateinit var timetableDao: TimetableDao

    private lateinit var bedDao: BedDao
    private var bedId: Int = 0

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, GardenDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        timetableDao = db.timetableDao()
        bedDao = db.bedDao()

        runBlocking {
            bedDao.insert(Bed(id = 0, name = "Любимая", tilesX = 10, tilesY = 5))
            bedId = bedDao.getAllBeds().first().first().id
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun timetable(name: String, isDone: Boolean = false) = Timetable(
        id = 0,
        bedId = bedId,
        name = name,
        description = "Описание",
        typeOfWork = "Уборка",
        date = "2026-05-01",
        time = "14:22",
        isEveryday = false,
        isDone = isDone
    )

    @Test
    fun insert_itReturnedFromGetAllTimetables() = runTest {
        // given
        timetableDao.insert(timetable("Пропахать"))

        // when
        val all = timetableDao.getAllTimetables().first()

        // then
        assertEquals(1, all.size)
        assertEquals("Пропахать", all[0].name)
        assertTrue(all[0].id > 0) // autoGenerate проставил id
    }

    @Test
    fun getAllTimetables_sortedByIdDesc() = runTest {
        // given — вставляем по порядку
        timetableDao.insert(timetable("Пропахать"))
        timetableDao.insert(timetable("Первая грядка"))
        timetableDao.insert(timetable("Аккуратно"))

        // when
        val all = timetableDao.getAllTimetables().first()

        // then — ORDER BY id DESC: последний вставленный идёт первым
        assertEquals(3, all.size)
        assertEquals("Аккуратно", all[0].name)
        assertEquals("Пропахать", all[2].name)
    }

    @Test
    fun update_changesFields() = runTest {
        // given
        timetableDao.insert(timetable("Пропахать"))
        val original = timetableDao.getAllTimetables().first().first()

        // when
        val changed = original.copy(name = "Аккуратно")
        timetableDao.update(changed)

        // then
        val loaded = timetableDao.getAllTimetables().first()[0]
        assertEquals("Аккуратно", loaded.name)
    }

    @Test
    fun updateDone_changesOnlyTargetRow() = runTest {
        // given
        timetableDao.insert(timetable("Пропахать"))
        timetableDao.insert(timetable("Аккуратно"))

        val before = timetableDao.getAllTimetables().first()
        val toChange = before.first { it.name == "Аккуратно" }
        val other = before.first { it.id != toChange.id }

        // when
        timetableDao.updateDone(true, toChange.id)

        // then
        val after = timetableDao.getAllTimetables().first()
        val changed = after.first { it.id == toChange.id }
        val untouched = after.first { it.id == other.id }

        assertTrue(changed.isDone)         // целевая строка обновлена
        assertFalse(untouched.isDone)      // вторая — не тронута
    }

    @Test
    fun delete_removesTimetable() = runTest {
        // given
        timetableDao.insert(timetable("Пропахать"))
        timetableDao.insert(timetable("Первая грядка"))
        timetableDao.insert(timetable("Аккуратно"))
        val second = timetableDao.getAllTimetables().first()[1]

        // when
        timetableDao.delete(second)

        val all = timetableDao.getAllTimetables().first()
        assertEquals(2, all.size)
        assertTrue(all.none { it.id == second.id })
    }
}