// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

package eu.akoos.weather.data

import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RainViewerClientTest {
    private lateinit var server: MockWebServer
    private lateinit var client: RainViewerClient

    @Before fun setUp() {
        server = MockWebServer().apply { start() }
        client = RainViewerClient(OkHttpClient(), server.url("/maps.json"))
    }

    @After fun tearDown() = server.shutdown()

    @Test fun pastAndNowcastFramesAreMergedInTimeOrder() = runTest {
        server.enqueue(MockResponse().setBody("""{"host":"https://tiles.example","radar":{"past":[{"time":100,"path":"/a"},{"time":200,"path":"/b"}],"nowcast":[{"time":300,"path":"/c"}]}}"""))
        val frames = client.frames()
        assertEquals("https://tiles.example", frames.host)
        assertEquals(listOf("/a", "/b", "/c"), frames.frames.map { it.path })
    }

    @Test fun onlyTheNewestEightFramesAreKept() = runTest {
        val past = (1..20).joinToString(",") { """{"time":$it,"path":"/p$it"}""" }
        server.enqueue(MockResponse().setBody("""{"host":"h","radar":{"past":[$past]}}"""))
        val frames = client.frames().frames
        assertEquals(8, frames.size)
        assertEquals("/p13", frames.first().path)
        assertEquals("/p20", frames.last().path)
    }
}
