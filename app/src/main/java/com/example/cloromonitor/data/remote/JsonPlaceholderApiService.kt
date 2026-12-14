
package com.example.cloromonitor.data.remote

import com.example.cloromonitor.data.model.Post
import com.example.cloromonitor.data.model.User
import retrofit2.http.GET
import retrofit2.http.Path

interface JsonPlaceholderApiService {

    @GET("posts")
    suspend fun obtenerPosts(): List<Post>

    @GET("posts/{id}")
    suspend fun obtenerPostPorId(
        @Path("id") id: Int
    ): Post

    @GET("users")
    suspend fun obtenerUsuarios(): List<User>
}
