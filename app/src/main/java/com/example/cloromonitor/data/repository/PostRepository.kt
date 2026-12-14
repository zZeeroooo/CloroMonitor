
package com.example.cloromonitor.data.repository

import com.example.cloromonitor.data.model.Post
import com.example.cloromonitor.data.model.User
import com.example.cloromonitor.data.remote.JsonPlaceholderApiService
import com.example.cloromonitor.data.remote.JsonPlaceholderRetrofitClient

class PostRepository(
    private val api: JsonPlaceholderApiService = JsonPlaceholderRetrofitClient.api
) {

    suspend fun getPosts(): List<Post> {
        return api.obtenerPosts()
    }

    suspend fun getPostById(id: Int): Post {
        return api.obtenerPostPorId(id)
    }

    suspend fun getUsers(): List<User> {
        return api.obtenerUsuarios()
    }
}
