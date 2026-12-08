package com.jocmp.minifluxclient

import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class MinifluxTest {
    @Test
    fun `create Miniflux client`() {
        val client = OkHttpClient()
        val miniflux = Miniflux.create(
            client = client,
            baseURL = "https://miniflux.app/v1/"
        )

        assertNotNull(miniflux)
    }

    @Test
    fun `parses entry tags from JSON`() {
        val moshi = Moshi.Builder().build()
        val adapter = moshi.adapter(Entry::class.java)
        val json = """
            {
              "id": 2,
              "user_id": 1,
              "feed_id": 1,
              "status": "unread",
              "hash": "abc",
              "title": "Second post",
              "url": "https://example.org/second",
              "comments_url": "",
              "published_at": "2026-12-01T10:00:00Z",
              "created_at": "2026-12-04T05:15:48Z",
              "changed_at": "2026-12-04T05:15:48Z",
              "content": "<p>Second post content.</p>",
              "author": "Alice",
              "share_code": "",
              "starred": false,
              "reading_time": 1,
              "tags": ["news", "android"]
            }
        """.trimIndent()

        val entry = adapter.fromJson(json)

        assertNotNull(entry)
        assertEquals(listOf("news", "android"), entry.tags)
    }

    @Test
    fun `parses share entry response from JSON`() {
        val moshi = Moshi.Builder().build()
        val adapter = moshi.adapter(ShareEntryResponse::class.java)
        val response = adapter.fromJson("""{"share_code":"777e9f1ed02e721c9df91aa3f68a26cf62f2ec79"}""")

        assertNotNull(response)
        assertEquals("777e9f1ed02e721c9df91aa3f68a26cf62f2ec79", response.share_code)
    }
}
