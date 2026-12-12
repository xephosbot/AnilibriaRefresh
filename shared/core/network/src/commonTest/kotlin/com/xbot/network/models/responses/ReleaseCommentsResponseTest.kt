package com.xbot.network.models.responses

import com.xbot.network.models.enums.ReleaseCommentStatusDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

class ReleaseCommentsResponseTest {

    private val json = Json {
        isLenient = true
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val avatar = """
        {"preview":null,"thumbnail":null,"optimized":{"preview":null,"thumbnail":null}}
    """.trimIndent()

    private val response = """
        {
          "data": [
            {
              "id": "a355a213-8829-484e-8330-a83b558ee9a2",
              "parent_id": null,
              "message": "root",
              "is_spoiler": false,
              "is_spoiler_by_moderator": false,
              "status": null,
              "likes_count": 0,
              "replies_count": 1,
              "is_liked": false,
              "is_editable": false,
              "edited_at": null,
              "created_at": "2026-11-28T16:04:27+00:00",
              "author": {"id": null, "nickname": "legacy", "avatar": $avatar},
              "replies": [
                {
                  "id": "a35a7a28-cbde-43d6-910d-d117e38c59f9",
                  "parent_id": "a355a213-8829-484e-8330-a83b558ee9a2",
                  "message": null,
                  "is_spoiler": false,
                  "is_spoiler_by_moderator": true,
                  "status": "REMOVED_BY_MODERATOR",
                  "likes_count": 3,
                  "replies_count": 0,
                  "is_liked": true,
                  "is_editable": false,
                  "edited_at": "2026-12-01T01:52:00+00:00",
                  "created_at": "2026-12-01T01:51:58+00:00",
                  "author": {"id": 229486, "nickname": "yoka1", "avatar": $avatar},
                  "replies": []
                }
              ]
            }
          ],
          "meta": {
            "cursor": {"next": "016d17d1-2ec0-4640-84c2-8369354a111c", "has_more": true},
            "comments_count": 12463
          }
        }
    """.trimIndent()

    @Test
    fun decodesCommentsPage() {
        val page = json.decodeFromString<ReleaseCommentsResponse>(response)

        assertEquals("016d17d1-2ec0-4640-84c2-8369354a111c", page.meta.cursor.next)
        assertTrue(page.meta.cursor.hasMore)
        assertEquals(12463, page.meta.commentsCount)

        val root = page.data.single()
        assertNull(root.author.id)
        assertNull(root.status)

        val reply = root.replies.single()
        assertEquals(root.id, reply.parentId)
        assertEquals(ReleaseCommentStatusDto.REMOVED_BY_MODERATOR, reply.status)
        assertNull(reply.message)
    }

    @Test
    fun decodesLastPage() {
        val page = json.decodeFromString<ReleaseCommentsResponse>(
            """{"data":[],"meta":{"cursor":{"next":null,"has_more":false},"comments_count":0}}"""
        )

        assertNull(page.meta.cursor.next)
        assertEquals(emptyList(), page.data)
    }
}
