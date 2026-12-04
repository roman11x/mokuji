package io.github.roman11x.mokuji.data.network

import kotlinx.serialization.Serializable
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AniListException(message: String) : Exception(message) // exception for errors from the API

// the query string for the Anilist API
private const val SEARCH_QUERY = $$"""
query($search: String) {
  Page(perPage: 20) {
    media(search: $search, type: MANGA, isAdult: false) {
      id
      title {
        userPreferred
        romaji
        english
        native
      }
      format 
      startDate {
        year
      }
      coverImage {
        large
      }
    }
  }
}
"""

// the query string for the viewer
private const val VIEWER_QUERY = """
  {
  Viewer {
    id
    name
  }
}
"""

// the query string for the library
private const val LIBRARY_QUERY = $$"""
    query ($userId: Int) {
  MediaListCollection(userId: $userId, type: MANGA) {
    hasNextChunk
    lists {
      entries {
        id
        status
        progress
        repeat
        media {
          title {
            userPreferred
            romaji
            english
            native
          }
          coverImage {
            large
          }
          chapters
          status
        }
      }
    }
  }
}
"""

// we need to convert the query and the variables to JSON
// so that the API can understand them
@Serializable
data class SearchVariables(
    val search: String
)

@Serializable
data class SearchRequest(
    val query: String, // the query string
    val variables: SearchVariables // the variables for the query
)

@Serializable
data class ViewerRequest(
    val query: String
)

@Serializable
data class LibraryVariables(
    val userId: Int
)

@Serializable
data class LibraryRequest(
    val query: String,
    val variables: LibraryVariables
)

private const val ANILIST_URL =
    "https://graphql.anilist.co"   // AniList's single GraphQL address; every request is a POST here

// class for sending the POST to the API
class AniListApi(private val httpClient: HttpClient) {
    suspend fun searchManga(search: String): MangaReply {
        val reply: MangaReply = httpClient.post(ANILIST_URL) { //send a POST
            contentType(ContentType.Application.Json) //we're sending a Json
            setBody(
                SearchRequest(
                    query = SEARCH_QUERY,
                    variables = SearchVariables(search = search)
                )
            )
        }.body() //get the body of the reply

        checkErrors(reply.errors)
        return reply
    }

    suspend fun fetchViewer(token: String): ViewerReply {
        val reply: ViewerReply = httpClient.post(ANILIST_URL) {
            contentType(ContentType.Application.Json)
            bearerAuth(token)
            setBody(
                ViewerRequest(
                    query = VIEWER_QUERY
                )
            )
        }.body() //get the body of the reply

        checkErrors(reply.errors)
        return reply
    }

    suspend fun fetchLibrary(userId: Int, token: String): LibraryReply {
        val reply: LibraryReply = httpClient.post(ANILIST_URL) {
            contentType(ContentType.Application.Json)
            bearerAuth(token)
            setBody(
                LibraryRequest(
                    query = LIBRARY_QUERY,
                    variables = LibraryVariables(userId = userId)
                )
            )
        }.body()

        checkErrors(reply.errors)
        return reply
    }

    private fun checkErrors(errors: List<AniListError>) { // if there are errors, throw an exception
        if (errors.isNotEmpty()) {
            throw AniListException(errors.joinToString(separator = ";") { it.message })
        }
    }
}

