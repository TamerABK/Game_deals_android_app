// kotlin
package com.example.dealo

import com.example.dealo.data.remote.ApiService
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiUnitTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun firstActiveStoreIsSteam() = runBlocking {
        val json = """
            [
              {"storeID":"2","storeName":"InactiveStore","active":0},
              {"storeID":"1","storeName":"Steam","active":1},
              {"storeID":"3","storeName":"GOG","active":1}
            ]
        """.trimIndent()

        server.enqueue(
            MockResponse()
                .setBody(json)
                .setHeader("Content-Type", "application/json; charset=utf-8")
                .setResponseCode(200)
        )

        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(ApiService::class.java)
        val allStores = api.getStores()
        val activeStores = allStores.filter { it.active != 0 }

        // Fail early with helpful info if parsing didn't produce expected items
        org.junit.Assert.assertFalse("activeStores is empty. Parsed: $allStores", activeStores.isEmpty())

        assertEquals("Steam", activeStores.first().storeName)
    }
}
