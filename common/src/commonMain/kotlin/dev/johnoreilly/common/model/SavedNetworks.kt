package dev.johnoreilly.common.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// What the user has starred or last looked at. Kept apart from Network, whose rows are replaced
// every time the network list is fetched.

@Entity
data class FavouriteNetwork(@PrimaryKey val networkId: String)

/** Station ids are only unique within their network. */
@Entity(primaryKeys = ["networkId", "stationId"])
data class FavouriteStation(val networkId: String, val stationId: String)

/** The network whose stations were last shown; the fixed key means there's only ever one row. */
@Entity
data class LastNetwork(val networkId: String, @PrimaryKey val key: Int = 0)
