package com.tuner.model

data class TVChannel(
    val id: String,
    val name: String,
    val url: String,
    val thumbnail: String,
    val category: String,
    val description: String = ""
)
