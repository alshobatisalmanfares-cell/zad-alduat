package com.zadalduat.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

@Entity(tableName = "khutab")
data class Khutbah(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val categories: List<String>,
    val tags: List<String>,
    val date: String,
    val createdAt: String,
)

@Entity(tableName = "azkar")
data class Dhikr(
    @PrimaryKey val id: String,
    val title: String,
    val text: String,
    val category: String,
    val count: Int,
    val sortOrder: Int,
)

@Entity(tableName = "categories")
data class Category(@PrimaryKey val id: String, val name: String)

@Entity(tableName = "settings")
data class Setting(@PrimaryKey val key: String, val value: String)

class Converters {
    private val sep = "\u001F"
    @TypeConverter fun fromList(v: List<String>): String = v.joinToString(sep)
    @TypeConverter fun toList(v: String): List<String> = if (v.isEmpty()) emptyList() else v.split(sep)
}
