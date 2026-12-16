package com.example.plantera.data.response

import com.squareup.moshi.JsonDataException
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Test

class WeatherResponseParsingTest {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(WeatherResponse::class.java)

    private val weatherJson = """
        {
          "current": {
            "temp_c": 20.5,
            "condition": { "text": "Солнечно", "icon": "//cdn.example/sun.png" }
          },
          "forecast": {
            "forecastday": [
              {
                "date": "2026-12-16",
                "day": {
                  "maxtemp_c": 22.0,
                  "mintemp_c": 12.0,
                  "condition": { "text": "Ясно", "icon": "//cdn.example/clear.png" }
                }
              }
            ]
          }
        }
    """.trimIndent()

    @Test
    fun `fromJson парсит вложенный WeatherResponse`() {
        val result = adapter.fromJson(weatherJson)

        assertNotNull(result)
        result!!

        // current (проверяет маппинг temp_c -> tempC)
        assertEquals(20.5, result.current.tempC, 0.0001)
        assertEquals("Солнечно", result.current.condition.text)
        assertEquals("//cdn.example/sun.png", result.current.condition.icon)

        // forecast -> forecastday -> day (проверяет maxtemp_c/mintemp_c)
        assertEquals(1, result.forecast.forecastday.size)
        val day = result.forecast.forecastday[0]
        assertEquals("2026-12-16", day.date)
        assertEquals(22.0, day.day.maxTempC, 0.0001)
        assertEquals(12.0, day.day.minTempC, 0.0001)
        assertEquals("Ясно", day.day.condition.text)
        assertEquals("//cdn.example/clear.png", day.day.condition.icon)
    }

    @Test
    fun `fromJson пустой список forecastday допустим`() {
        val json = """
            {
              "current": {
                "temp_c": 0.0,
                "condition": { "text": "—", "icon": "" }
              },
              "forecast": { "forecastday": [] }
            }
        """.trimIndent()

        val result = adapter.fromJson(json)

        assertNotNull(result)
        assertEquals(0, result!!.forecast.forecastday.size)
    }
}