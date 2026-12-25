package dev.johnoreilly.common.database

import androidx.room3.*
import dev.johnoreilly.common.model.FavouriteNetwork
import dev.johnoreilly.common.model.FavouriteStation
import dev.johnoreilly.common.model.LastNetwork
import dev.johnoreilly.common.model.Network

internal expect object AppDatabaseCtor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

@Database(
    entities = [Network::class, FavouriteNetwork::class, FavouriteStation::class, LastNetwork::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@ConstructedBy(AppDatabaseCtor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bikeShareDao(): BikeShareDao
}

internal const val dbFileName = "bikeshare.db"

