package com.example.vidyavahini.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BusPingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ping: BusPing)

    @Query("SELECT * FROM bus_pings WHERE routeId = :routeId ORDER BY timestamp DESC")
    fun getPingsForRoute(routeId: Int): Flow<List<BusPing>>

    @Query("SELECT * FROM bus_pings WHERE routeId = :routeId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestPing(routeId: Int): Flow<BusPing?>

    @Query("SELECT * FROM bus_pings ORDER BY timestamp DESC LIMIT 10")
    fun getRecentPings(): Flow<List<BusPing>>
}
