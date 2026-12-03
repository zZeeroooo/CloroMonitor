
package com.example.cloromonitor.data.repository

import com.example.cloromonitor.data.model.Post
import com.example.cloromonitor.data.remote.ApiService
import com.example.cloromonitor.data.remote.RetrofitClient
import com.example.cloromonitor.data.model.User

class PostRepository(
    private val api: ApiService = RetrofitClient.api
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
