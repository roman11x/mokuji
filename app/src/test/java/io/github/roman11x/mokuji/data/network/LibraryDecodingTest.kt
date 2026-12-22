package io.github.roman11x.mokuji.data.network

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LibraryDecodingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `successful reply decodes its data into LibraryReply`() {
        val replyText = """
            {
              "data": {
                "MediaListCollection": {
                  "hasNextChunk": false,
                  "lists": [
                    {
                      "entries": [
                        {
                          "id": 554500091,
                          "status": "COMPLETED",
                          "progress": 66,
                          "repeat": 0,
                          "media": {
                            "title": {
                              "userPreferred": "BLAME!",
                              "romaji": "BLAME!",
                              "english": "BLAME!",
                              "native": "BLAME!"
                            },
                            "coverImage": {
                              "large": "https://s4.anilist.co/file/anilistcdn/media/manga/cover/medium/bx30149-YetcNrfacNVj.jpg"
                            },
                            "chapters": 66,
                            "status": "FINISHED"
                          }
                        }
                      ]
                    },
                    {
                      "entries": [
                        {
                          "id": 554500806,
                          "status": "DROPPED",
                          "progress": 0,
                          "repeat": 0,
                          "media": {
                            "title": {
                              "userPreferred": "BORUTO: TWO BLUE VORTEX",
                              "romaji": "BORUTO: TWO BLUE VORTEX",
                              "english": "Boruto: Two Blue Vortex",
                              "native": "BORUTO-ボルト- -TWO BLUE VORTEX-"
                            },
                            "coverImage": {
                              "large": "https://s4.anilist.co/file/anilistcdn/media/manga/cover/medium/bx168468-FEo5x1ZZyWj4.png"
                            },
                            "chapters": null,
                            "status": "RELEASING"
                          }
                        }
                      ]
                    }
                  ]
                }
              }
            }
        """

        val reply = json.decodeFromString<LibraryReply>(replyText)
        val replyData = reply.data
        val mediaListCollection = replyData?.mediaListCollection
        val lists = mediaListCollection?.lists
        val borutoGroup = lists?.get(1)
        val borutoEntries = borutoGroup?.entries
        val borutoEntry = borutoEntries?.get(0)
        val borutoMedia = borutoEntry?.media


        val blameId = lists?.get(0)?.entries?.get(0)?.id
        val borutoChapters = borutoMedia?.chapters

        assertEquals(554500091, blameId)


        assertNotNull(borutoMedia)
        assertNull(borutoChapters)
    }

    @Test
    fun `empty reply decodes into LibraryReply`() {
        val replyText = """
            {"data":{"MediaListCollection":{"hasNextChunk":false,"lists":[]}}}
        """
        val reply = json.decodeFromString<LibraryReply>(replyText)
        val lists = reply.data?.mediaListCollection?.lists
        assertEquals(emptyList<LibraryGroup>(), lists)
    }
}