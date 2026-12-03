
package com.example.cloromonitor.data.remote

import com.example.cloromonitor.data.model.Post
import retrofit2.http.GET
import com.example.cloromonitor.data.model.User

interface ApiService {

    @GET("posts")
    suspend fun obtenerPosts(): List<Post>

    @GET("posts/{id}")
    suspend fun obtenerPostPorId(
        @retrofit2.http.Path("id") id: Int
    ): Post

    @GET("users")
    suspend fun obtenerUsuarios(): List<User>
}
