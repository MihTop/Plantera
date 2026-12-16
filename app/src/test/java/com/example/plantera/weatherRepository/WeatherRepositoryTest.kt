package com.example.plantera.weatherRepository

import com.example.plantera.data.network.WeatherApiService
import com.example.plantera.data.repository.WeatherRepository
import com.example.plantera.data.response.CurrentWeather
import com.example.plantera.data.response.DayForecast
import com.example.plantera.data.response.Forecast
import com.example.plantera.data.response.ForecastDay
import com.example.plantera.data.response.WeatherCondition
import com.example.plantera.data.response.WeatherResponse
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class WeatherRepositoryTest {
    private val apiService = mock<WeatherApiService>()
    private val repository = WeatherRepository(apiService)

    private val sampleResponse = WeatherResponse(
        current = CurrentWeather(
            tempC = 20.5,
            condition = WeatherCondition(text = "Солнечно", icon = "https://example.com/sun.png")
        ),
        forecast = Forecast(
            forecastday = listOf(
                ForecastDay(
                    date = "2026-12-12",
                    day = DayForecast(
                        maxTempC = 15.0,
                        minTempC = 5.0,
                        condition = WeatherCondition(
                            text = "Дождь",
                            icon = "https://example.com/rain.png"
                        )
                    )
                )
            )
        )
    )

    @Test
    fun `getForecast вызывает сервис с ключом и координатами и возвращает ответ`() = runTest {
        whenever(
            apiService.getForecast(
                apiKey = "3147be6ea630469b931111912262209",
                location = "45.0,55.0"
            )
        ).thenReturn(sampleResponse)

        // when — вызываем тестируемый метод
        val result = repository.getForecast(45.0, 55.0)

        // then — результат должен совпасть
        assertEquals(sampleResponse, result)

        // и сервис должен быть вызван именно с этими аргументами
        verify(apiService).getForecast(
            apiKey = "3147be6ea630469b931111912262209",
            location = "45.0,55.0"
        )
    }
}