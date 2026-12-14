package com.example.plantera.data.repository

import com.example.plantera.data.bed.Bed
import com.example.plantera.data.bed.BedDao
import com.example.plantera.data.bedPlant.BedPlant
import com.example.plantera.data.bedPlant.BedPlantDao
import com.example.plantera.data.bedPlant.BedPlantWithInfo
import com.example.plantera.data.fertilizer.Fertilizer
import com.example.plantera.data.fertilizer.FertilizerDao
import com.example.plantera.data.pest.Pest
import com.example.plantera.data.pest.PestDao
import com.example.plantera.data.plant.Plant
import com.example.plantera.data.plant.PlantDao
import com.example.plantera.data.plantFertilizer.PlantFertilizer
import com.example.plantera.data.plantFertilizer.PlantFertilizerDao
import com.example.plantera.data.plantPest.PlantPest
import com.example.plantera.data.plantPest.PlantPestDao
import com.example.plantera.data.timetable.Timetable
import com.example.plantera.data.timetable.TimetableDao
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlin.Int

@Singleton
class GardenRepository @Inject constructor(
    private val bedDao: BedDao,
    private val plantDao: PlantDao,
    private val pestDao: PestDao,
    private val fertilizerDao: FertilizerDao,
    private val bedPlantDao: BedPlantDao,
    private val timetableDao: TimetableDao,
    private val plantPestDao: PlantPestDao,
    private val plantFertilizerDao: PlantFertilizerDao
) {
    // Методы грядок
    suspend fun insertBed(bed: Bed) = bedDao.insert(bed)
    suspend fun updateBed(bed: Bed) = bedDao.update(bed)
    suspend fun deleteBed(bed: Bed) = bedDao.delete(bed)
    fun getAllBeds(): Flow<List<Bed>> = bedDao.getAllBeds()
    suspend fun getAllBedsList(): List<Bed> = bedDao.getAllBedsList()
    fun getBedById(bedId: Int): Flow<Bed?> = bedDao.getBedById(bedId)

    // Методы растений
    suspend fun insertPlant(plant: Plant): Long = plantDao.insert(plant)
    suspend fun updatePlant(plant: Plant) = plantDao.update(plant)
    suspend fun deletePlant(plant: Plant) = plantDao.delete(plant)
    fun getAllPlants(): Flow<List<Plant>> = plantDao.getAllPlants()
    fun getPlantById(plantId: Int): Flow<Plant?> = plantDao.getPlantById(plantId)

    // Методы вредителей
    suspend fun insertPest(pest: Pest): Long = pestDao.insert(pest)
    suspend fun updatePest(pest: Pest) = pestDao.update(pest)
    suspend fun deletePest(pest: Pest) = pestDao.delete(pest)
    fun getAllPests(): Flow<List<Pest>> = pestDao.getAllPests()
    fun getPestById(pestId: Int): Flow<Pest?> = pestDao.getPestById(pestId)

    // Методы удобрений
    suspend fun insertFertilizer(fertilizer: Fertilizer): Long = fertilizerDao.insert(fertilizer)
    suspend fun updateFertilizer(fertilizer: Fertilizer) = fertilizerDao.update(fertilizer)
    suspend fun deleteFertilizer(fertilizer: Fertilizer) = fertilizerDao.delete(fertilizer)
    fun getAllFertilizers(): Flow<List<Fertilizer>> = fertilizerDao.getAllFertilizers()

    // Методы растений на грядках
    suspend fun insertBedPlant(bedPlant: BedPlant) = bedPlantDao.insert(bedPlant)
    suspend fun updateBedPlantPosition(bedId: Int, posX: Int, posY: Int) = bedPlantDao.updatePosition(bedId,posX,posY)
    suspend fun updateBedPlantPlantingDate(bedId: Int, date: String) = bedPlantDao.updatePlantingDate(bedId,date)
    suspend fun removeBedPlantPosition(bedPlantId: Int) = bedPlantDao.removePosition(bedPlantId)
    suspend fun deleteBedPlant(bedPlantId: Int) = bedPlantDao.deleteById(bedPlantId)
    suspend fun removeResizedBedPlantPosition(bedId: Int, posX: Int, posY: Int) = bedPlantDao.removeResizedPosition(bedId,posX,posY)
    fun getUnplantedPlantWithId(bedId: Int): Flow<List<BedPlantWithInfo>> = bedPlantDao.getUnplantedPlantsWithId(bedId)
    fun getPlantedPlantWithId(bedId: Int): Flow<List<BedPlantWithInfo>> = bedPlantDao.getPlantedPlantsWithId(bedId)

    // Методы расписания на грядках
    suspend fun insertTimetable(timetable: Timetable) = timetableDao.insert(timetable)
    suspend fun updateDone(done: Boolean, id:Int) = timetableDao.updateDone(done,id)
    fun getAllTimetables(): Flow<List<Timetable>> = timetableDao.getAllTimetables()

    // Связи растение — вредитель
    suspend fun insertPlantPest(plantPest: PlantPest) = plantPestDao.insert(plantPest)
    fun getPestsByPlant(plantId: Int): Flow<List<Pest>> = plantPestDao.getPestsByPlant(plantId)
    fun getPlantByPests(pestId: Int): Flow<List<Plant>> = plantPestDao.getPlantsByPest(pestId)

    // Связи растение — удобрение
    suspend fun insertPlantFertilizer(plantFertilizer: PlantFertilizer) = plantFertilizerDao.insert(plantFertilizer)
    fun getFertilizerByPlant(plantId: Int): Flow<List<Fertilizer>> = plantFertilizerDao.getFertilizersByPlant(plantId)
    fun getPlantByFertilizer(fertilizerId: Int): Flow<List<Plant>> = plantFertilizerDao.getPlantsByFertilizer(fertilizerId)

    // Заполнение БД тестовыми данными
    suspend fun populateBD() {
        // Грядки
        insertBed(Bed(0, "Один", 12, 12))
        insertBed(Bed(0, "Два", 3, 2))
        insertBed(Bed(0, "Три", 5, 5))

        // Растения (insert возвращает id — сохраняем его для связей)
        val cabbage = insertPlant(Plant(
            name = "Капуста",
            genus = "Капустные (Brassicaceae)",
            description = "Овощная культура, богатая витаминами C и K, клетчаткой.",
            tips = "Поливать 2-3 раза в неделю, предпочитает солнечные места.",
            soilTypeAndPh = "Суглинистая почва, pH 6.0-7.0.",
            daysToMaturity = 120,
            daysToSproutForTransplant = 45,
            imageUrl = "https://example.com/plants/cabbage.png"
        ))
        val tomato = insertPlant(Plant(
            name = "Томат",
            genus = "Паслёновые (Solanaceae)",
            description = "Теплолюбивая культура с сочными плодами.",
            tips = "Поливать под корень, пасынковать и подвязывать стебли.",
            soilTypeAndPh = "Лёгкая плодородная почва, pH 6.0-6.8.",
            daysToMaturity = 110,
            daysToSproutForTransplant = 55,
            imageUrl = "https://example.com/plants/tomato.png"
        ))
        val cucumber = insertPlant(Plant(
            name = "Огурец",
            genus = "Тыквенные (Cucurbitaceae)",
            description = "Скороспелая овощная культура, плоды используют в свежем виде.",
            tips = "Регулярный полив тёплой водой, подвязка к шпалере.",
            soilTypeAndPh = "Плодородная почва, pH 6.0-7.0.",
            daysToMaturity = 60,
            daysToSproutForTransplant = 25,
            imageUrl = "https://example.com/plants/cucumber.png"
        ))
        val pepper = insertPlant(Plant(
            name = "Перец",
            genus = "Паслёновые (Solanaceae)",
            description = "Овощная культура с плодами разной степени остроты.",
            tips = "Тепло и свет, полив без пересушивания.",
            soilTypeAndPh = "Лёгкая почва, pH 6.0-6.8.",
            daysToMaturity = 100,
            daysToSproutForTransplant = 50,
            imageUrl = "https://example.com/plants/pepper.png"
        ))
        val strawberry = insertPlant(Plant(
            name = "Клубника",
            genus = "Розовые (Rosaceae)",
            description = "Ягодная культура, плодоносит с конца весны.",
            tips = "Мульчирование, удаление усов, полив в засуху.",
            soilTypeAndPh = "Суглинок, pH 5.5-6.5.",
            daysToMaturity = 90,
            daysToSproutForTransplant = 30,
            imageUrl = "https://example.com/plants/strawberry.png"
        ))
        val carrot = insertPlant(Plant(
            name = "Морковь",
            genus = "Зонтичные (Apiaceae)",
            description = "Корнеплод, богатый каротином.",
            tips = "Прореживание всходов, рыхлая почва без камней.",
            soilTypeAndPh = "Песчаная/супесчаная почва, pH 6.0-6.8.",
            daysToMaturity = 80,
            daysToSproutForTransplant = 20,
            imageUrl = "https://example.com/plants/carrot.png"
        ))
        val onion = insertPlant(Plant(
            name = "Лук",
            genus = "Амариллисовые (Amaryllidaceae)",
            description = "Луковичная культура, используют в кулинарии.",
            tips = "Умеренный полив, рыхление междурядий.",
            soilTypeAndPh = "Нейтральная почва, pH 6.0-7.0.",
            daysToMaturity = 90,
            daysToSproutForTransplant = 25,
            imageUrl = "https://example.com/plants/onion.png"
        ))

        // Вредители и болезни
        val potatoEater = insertPest(Pest(0, "Картофелеед", "Объедает листья картофеля", "Собирать вручную, инсектициды", "https://example.com/pests/potato.png"))
        val rot = insertPest(Pest(0, "Гниение", "Поражает корни и плоды", "Не переувлажнять, проветривать", "https://example.com/pests/rot.png"))
        val aphid = insertPest(Pest(0, "Тля", "Высасывает соки из листьев", "Мыльный раствор, божьи коровки", "https://example.com/pests/aphid.png"))
        val colorado = insertPest(Pest(0, "Колорадский жук", "Поедает листья паслёновых", "Сбор вручную, обработка", "https://example.com/pests/colorado.png"))
        val mildew = insertPest(Pest(0, "Мучнистая роса", "Белый налёт на листьях", "Проветривание, фунгициды", "https://example.com/pests/mildew.png"))

        // Удобрения
        val soda = insertFertilizer(Fertilizer(0, "Сода"))
        val sulfur = insertFertilizer(Fertilizer(0, "Сера"))
        val manure = insertFertilizer(Fertilizer(0, "Навоз"))
        val potassium = insertFertilizer(Fertilizer(0, "Калий"))
        val azofoska = insertFertilizer(Fertilizer(0, "Азофоска"))

        // Связи растение — вредитель (id уже Long, приводим к Int)
        insertPlantPest(PlantPest(cabbage.toInt(), rot.toInt()))
        insertPlantPest(PlantPest(cabbage.toInt(), aphid.toInt()))
        insertPlantPest(PlantPest(cabbage.toInt(), mildew.toInt()))
        insertPlantPest(PlantPest(tomato.toInt(), colorado.toInt()))
        insertPlantPest(PlantPest(tomato.toInt(), mildew.toInt()))
        insertPlantPest(PlantPest(cucumber.toInt(), aphid.toInt()))
        insertPlantPest(PlantPest(cucumber.toInt(), mildew.toInt()))
        insertPlantPest(PlantPest(pepper.toInt(), aphid.toInt()))
        insertPlantPest(PlantPest(strawberry.toInt(), aphid.toInt()))
        insertPlantPest(PlantPest(strawberry.toInt(), rot.toInt()))
        insertPlantPest(PlantPest(carrot.toInt(), aphid.toInt()))
        insertPlantPest(PlantPest(onion.toInt(), mildew.toInt()))

        // Связи растение — удобрение
        insertPlantFertilizer(PlantFertilizer(cabbage.toInt(), manure.toInt()))
        insertPlantFertilizer(PlantFertilizer(cabbage.toInt(), soda.toInt()))
        insertPlantFertilizer(PlantFertilizer(tomato.toInt(), sulfur.toInt()))
        insertPlantFertilizer(PlantFertilizer(tomato.toInt(), azofoska.toInt()))
        insertPlantFertilizer(PlantFertilizer(cucumber.toInt(), manure.toInt()))
        insertPlantFertilizer(PlantFertilizer(cucumber.toInt(), potassium.toInt()))
        insertPlantFertilizer(PlantFertilizer(pepper.toInt(), azofoska.toInt()))
        insertPlantFertilizer(PlantFertilizer(strawberry.toInt(), potassium.toInt()))
        insertPlantFertilizer(PlantFertilizer(carrot.toInt(), manure.toInt()))
        insertPlantFertilizer(PlantFertilizer(onion.toInt(), sulfur.toInt()))
    }
}