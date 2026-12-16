package com.example.plantera.data.response

import com.squareup.moshi.JsonDataException
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class VegetationResponseParsingTest {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(VegetationResponse::class.java)

    @Test
    fun `fromJson парсит станцию и границы вегетации`() {
        val json = """
            {
              "station": "Самара",
              "avgStartDay": 105,
              "avgEndDay": 290
            }
        """.trimIndent()

        val result = adapter.fromJson(json)

        assertNotNull(result)
        assertEquals("Самара", result!!.station)
        assertEquals(105, result.avgStartDay)
        assertEquals(290, result.avgEndDay)
    }

    @Test
    fun `fromJson парсит список VegetationResponse`() {
        val json = """
            [
              { "station": "Самара", "avgStartDay": 105, "avgEndDay": 290 },
              { "station": "Тольятти", "avgStartDay": 110, "avgEndDay": 285 }
            ]
        """.trimIndent()
        val type = Types.newParameterizedType(List::class.java, VegetationResponse::class.java)
        val listAdapter = moshi.adapter<List<VegetationResponse>>(type)

        val result = listAdapter.fromJson(json)

        assertNotNull(result)
        assertEquals(2, result!!.size)
        assertEquals("Самара", result[0].station)
        assertEquals(105, result[0].avgStartDay)
        assertEquals("Тольятти", result[1].station)
        assertEquals(285, result[1].avgEndDay)
    }

    @Test
    fun `toJson пишет поля с именами из Json-аннотаций`() {
        val json = adapter.toJson(VegetationResponse("Самара", 105, 290))

        assertTrue(json.contains("\"station\""))
        assertTrue(json.contains("\"avgStartDay\""))
        assertTrue(json.contains("\"avgEndDay\""))
    }
}