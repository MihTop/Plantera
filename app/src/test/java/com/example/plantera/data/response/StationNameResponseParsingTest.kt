package com.example.plantera.data.response

import com.squareup.moshi.JsonDataException
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Test

class StationNameResponseParsingTest {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(StationNameResponse::class.java)

    @Test
    fun `fromJson парсит название станции`() {
        val json = """{"station": "Самара"}"""

        val result = adapter.fromJson(json)

        assertNotNull(result)
        assertEquals("Самара", result!!.station)
    }

    @Test
    fun `fromJson без обязательного поля station бросает JsonDataException`() {
        assertThrows(JsonDataException::class.java) {
            adapter.fromJson("{}")
        }
    }

    @Test
    fun `toJson использует имя поля из Json-аннотации`() {
        val json = adapter.toJson(StationNameResponse("Самара"))

        assertEquals("""{"station":"Самара"}""", json)
    }
}