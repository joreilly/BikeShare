package dev.johnoreilly.common.database

import androidx.room3.Room
import androidx.sqlite.execSQL
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.johnoreilly.common.model.FavouriteNetwork
import dev.johnoreilly.common.model.FavouriteStation
import dev.johnoreilly.common.model.LastNetwork
import dev.johnoreilly.common.model.Network
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SavedNetworksTest {
    private val galway = Network("galway", "TFI Bikes", "Galway", "IE", 53.27, -9.05)
    private val dublin = Network("dublinbikes", "dublinbikes", "Dublin", "IE", 53.35, -6.26)

    private fun openDatabase(file: File) = Room.databaseBuilder<AppDatabase>(name = file.absolutePath)
        .setDriver(BundledSQLiteDriver())
        .build()

    private fun withTempFile(block: suspend (File) -> Unit) {
        val directory = createTempDirectory("bikeshare").toFile()
        try {
            runBlocking { block(File(directory, "test.db")) }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun `favourites and the last network survive reopening and refetching the network list`() = withTempFile { file ->
        openDatabase(file).apply {
            val dao = bikeShareDao()
            dao.insertNetworkList(listOf(galway, dublin))
            assertNull(dao.getLastNetwork())
            dao.addFavouriteNetwork(FavouriteNetwork("galway"))
            dao.addFavouriteStation(FavouriteStation("galway", "1"))
            dao.addFavouriteStation(FavouriteStation("dublinbikes", "1"))
            dao.removeFavouriteStation(FavouriteStation("dublinbikes", "1"))
            dao.setLastNetwork(LastNetwork("galway"))
            dao.setLastNetwork(LastNetwork("dublinbikes"))
            dao.insertNetworkList(listOf(galway, dublin))
            close()
        }
        openDatabase(file).apply {
            val dao = bikeShareDao()
            assertEquals(listOf(galway), dao.getFavouriteNetworksAsFlow().first())
            assertEquals(listOf("1"), dao.getFavouriteStationIdsAsFlow("galway").first())
            assertEquals(emptyList(), dao.getFavouriteStationIdsAsFlow("dublinbikes").first())
            assertEquals(dublin, dao.getLastNetwork())
            dao.removeFavouriteNetwork(FavouriteNetwork("galway"))
            assertEquals(emptyList(), dao.getFavouriteNetworksAsFlow().first())
            close()
        }
    }

    @Test
    fun `a version 1 database is migrated with its networks intact`() = withTempFile { file ->
        createVersion1Database(file)
        openDatabase(file).apply {
            val dao = bikeShareDao()
            assertEquals(listOf(galway), dao.getNetworkListAsFlow().first())
            dao.setLastNetwork(LastNetwork("galway"))
            assertEquals(galway, dao.getLastNetwork())
            close()
        }
    }

    /** Creates the database as released versions of the app did, from the schema Room exported. */
    private fun createVersion1Database(file: File) {
        val schema = Json.parseToJsonElement(
            File("schemas/dev.johnoreilly.common.database.AppDatabase/1.json").readText()
        ).jsonObject.getValue("database").jsonObject
        BundledSQLiteDriver().open(file.absolutePath).use { connection ->
            schema.getValue("entities").jsonArray.map { it.jsonObject }.forEach { entity ->
                val table = entity.getValue("tableName").jsonPrimitive.content
                connection.execSQL(
                    entity.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", table)
                )
            }
            schema.getValue("setupQueries").jsonArray.forEach { connection.execSQL(it.jsonPrimitive.content) }
            connection.execSQL("INSERT INTO Network VALUES ('galway', 'TFI Bikes', 'Galway', 'IE', 53.27, -9.05)")
            connection.execSQL("PRAGMA user_version = 1")
        }
    }
}
