package com.example.vidyavahini.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bus_pings",
    foreignKeys = [
        ForeignKey(
            entity = Route::class,
            parentColumns = ["id"],
            childColumns = ["routeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["routeId"])]
)
data class BusPing(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val routeId: Int,
    val stopName: String,       // which stop the bus was spotted at
    val pingType: String,       // "ON_TIME", "DELAYED", "BREAKDOWN"
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
