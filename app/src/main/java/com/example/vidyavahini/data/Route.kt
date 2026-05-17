package com.example.vidyavahini.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routes")
data class Route(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,           // e.g. "Ramanagara → RVCE"
    val stops: String           // comma-separated stop names
)
