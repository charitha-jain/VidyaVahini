package com.example.vidyavahini.data

import kotlinx.coroutines.flow.Flow

class VahiniRepository(
    private val routeDao: RouteDao,
    private val busPingDao: BusPingDao
) {
    val allRoutes: Flow<List<Route>> = routeDao.getAllRoutes()

    suspend fun insertRoute(route: Route) = routeDao.insert(route)

    suspend fun getRouteById(id: Int): Route? = routeDao.getRouteById(id)

    fun getPingsForRoute(routeId: Int): Flow<List<BusPing>> =
        busPingDao.getPingsForRoute(routeId)

    fun getLatestPing(routeId: Int): Flow<BusPing?> =
        busPingDao.getLatestPing(routeId)

    fun getRecentPings(): Flow<List<BusPing>> =
        busPingDao.getRecentPings()

    suspend fun insertPing(ping: BusPing) = busPingDao.insert(ping)
}
