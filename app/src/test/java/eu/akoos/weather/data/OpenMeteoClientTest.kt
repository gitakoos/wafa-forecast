// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.IOException

class OpenMeteoClientTest {
    private lateinit var server: MockWebServer
    private lateinit var client: OpenMeteoClient

    @Before fun setUp() {
        server = MockWebServer().apply { start() }
        val base = server.url("/")
        client = OpenMeteoClient(OkHttpClient(), forecastUrl = base.newBuilder().addPathSegment("forecast").build(), geocodingUrl = base.newBuilder().addPathSegment("search").build())
    }

    @After fun tearDown() = server.shutdown()

    @Test fun parsesForecastAndIgnoresUnknownFields() = runTest {
        server.enqueue(MockResponse().setBody(FORECAST_JSON))
        val dto = client.forecast(47.5, 19.04)
        assertEquals(5.0, dto.current.temperature, 0.0)
        assertEquals(12.5, dto.current.windSpeed!!, 0.0)
        assertEquals(listOf("2026-12-10T10:00"), dto.hourly.time)
        assertEquals(listOf(40), dto.hourly.rainChance)
        assertEquals(listOf(7.0), dto.daily.max)
    }

    @Test fun forecastRequestAsksForYesterdayAndAWeek() = runTest {
        server.enqueue(MockResponse().setBody(FORECAST_JSON))
        client.forecast(47.5, 19.04)
        val url = server.takeRequest().requestUrl!!
        assertEquals("1", url.queryParameter("past_days"))
        assertEquals("7", url.queryParameter("forecast_days"))
        assertEquals("auto", url.queryParameter("timezone"))
        assertEquals("47.5", url.queryParameter("latitude"))
    }

    @Test fun nullCurrentValuesBecomeNull() = runTest {
        server.enqueue(MockResponse().setBody(FORECAST_JSON.replace("\"uv_index\":0.1", "\"uv_index\":null")))
        assertEquals(null, client.forecast(1.0, 2.0).current.uvIndex)
    }

    @Test fun searchReturnsCitiesWithRegion() = runTest {
        server.enqueue(MockResponse().setBody("""{"results":[{"id":715429,"name":"Szeged","latitude":46.25,"longitude":20.14,"country":"Magyarország","admin1":"Csongrád megye","population":1}]}"""))
        val cities = client.searchCities("Szeged", "hu")
        assertEquals(City(715429, "Szeged", "Magyarország", "Csongrád megye", 46.25, 20.14), cities.single())
        assertEquals("hu", server.takeRequest().requestUrl!!.queryParameter("language"))
    }

    @Test fun searchSendsTheRequestedLanguage() = runTest {
        server.enqueue(MockResponse().setBody("""{"results":[]}"""))
        client.searchCities("Szeged", "en")
        assertEquals("en", server.takeRequest().requestUrl!!.queryParameter("language"))
    }

    @Test fun searchDropsAirportsAndDuplicateNames() = runTest {
        server.enqueue(MockResponse().setBody("""{"results":[
{"id":1,"name":"Szeged","latitude":46.25,"longitude":20.14,"country":"Magyarország","admin1":"Csongrád megye","feature_code":"PPLA"},
{"id":2,"name":"Szeged","latitude":46.24,"longitude":20.09,"country":"Magyarország","admin1":"Csongrád megye","feature_code":"AIRP"},
{"id":3,"name":"Szeged","latitude":46.3,"longitude":20.2,"country":"Magyarország","admin1":"Csongrád megye","feature_code":"PPL"}]}"""))
        assertEquals(listOf(1L), client.searchCities("Szeged", "hu").map { it.id })
    }

    @Test fun searchWithoutResultsKeyIsEmpty() = runTest {
        server.enqueue(MockResponse().setBody("""{"generationtime_ms":0.2}"""))
        assertTrue(client.searchCities("zzzz", "hu").isEmpty())
    }

    @Test fun httpErrorIsThrown() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))
        try {
            client.forecast(0.0, 0.0)
            fail("expected IOException")
        } catch (e: IOException) {
            assertTrue(e.message!!.contains("500"))
        }
    }

    private companion object {
        const val FORECAST_JSON = """{"latitude":47.5,"longitude":19.0,"timezone":"Europe/Budapest",
"current":{"time":"2026-12-10T09:45","interval":900,"temperature_2m":5.0,"apparent_temperature":0.9,"weather_code":3,"is_day":1,"relative_humidity_2m":80,"wind_speed_10m":12.5,"wind_direction_10m":309,"wind_gusts_10m":33.8,"pressure_msl":1012.8,"dew_point_2m":1.8,"uv_index":0.1,"visibility":20780.0},
"hourly":{"time":["2026-12-10T10:00"],"temperature_2m":[5.5],"weather_code":[3],"is_day":[1],"precipitation_probability":[40]},
"daily":{"time":["2026-12-10"],"weather_code":[61],"temperature_2m_max":[7.0],"temperature_2m_min":[2.0],"precipitation_probability_max":[80],"precipitation_sum":[2.4],"sunrise":["2026-12-10T07:06"],"sunset":["2026-12-10T15:54"]}}"""
    }
}
