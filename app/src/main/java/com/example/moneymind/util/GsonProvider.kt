package com.example.moneymind.util

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.util.Date

object GsonProvider {
    val gson: Gson by lazy {
        GsonBuilder()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .create()
    }
} 