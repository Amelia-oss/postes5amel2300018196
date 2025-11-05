package com.amel196post5.postes5amel196

import android.net.Uri

data class Post(
    val usernamePost: String,
    val ProfileImageResPost: Int,
    val postImageRes: Int? = null, // untuk gambar dari drawable
    val postImageUri: Uri? = null, // untuk gambar dari galeri
    val caption: String
)
