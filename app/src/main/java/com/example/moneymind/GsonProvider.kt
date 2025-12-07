package com.example.moneymind

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import java.lang.reflect.Type
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object GsonProvider {
    val gson: Gson = GsonBuilder()
        .registerTypeAdapter(Date::class.java, object : JsonSerializer<Date>, JsonDeserializer<Date> {
            override fun serialize(src: Date, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
                return JsonPrimitive(src.time) // Always use timestamp
            }

            override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): Date {
                return Date(json.asLong) // Always from timestamp
            }
        })
        .create()
}