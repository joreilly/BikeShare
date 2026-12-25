package dev.johnoreilly.common.database

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import dev.johnoreilly.common.model.FavouriteNetwork
import dev.johnoreilly.common.model.FavouriteStation
import dev.johnoreilly.common.model.LastNetwork
import dev.johnoreilly.common.model.Network
import kotlinx.coroutines.flow.Flow

@Dao
interface BikeShareDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNetworkList(networkList: List<Network>)

    @Query("SELECT * FROM Network")
    fun getNetworkListAsFlow(): Flow<List<Network>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavouriteNetwork(favourite: FavouriteNetwork)

    @Delete
    suspend fun removeFavouriteNetwork(favourite: FavouriteNetwork)

    @Query("SELECT * FROM Network WHERE id IN (SELECT networkId FROM FavouriteNetwork) ORDER BY city, name")
    fun getFavouriteNetworksAsFlow(): Flow<List<Network>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavouriteStation(favourite: FavouriteStation)

    @Delete
    suspend fun removeFavouriteStation(favourite: FavouriteStation)

    @Query("SELECT stationId FROM FavouriteStation WHERE networkId = :networkId")
    fun getFavouriteStationIdsAsFlow(networkId: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setLastNetwork(lastNetwork: LastNetwork)

    /** Null if no network has been opened yet, or the last one has gone from the network list. */
    @Query("SELECT * FROM Network WHERE id = (SELECT networkId FROM LastNetwork)")
    suspend fun getLastNetwork(): Network?
}
