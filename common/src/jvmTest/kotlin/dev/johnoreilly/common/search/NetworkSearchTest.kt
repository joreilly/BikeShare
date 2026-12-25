package dev.johnoreilly.common.search

import dev.johnoreilly.common.model.Network
import dev.johnoreilly.common.viewmodel.Country
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NetworkSearchTest {
    private val countries = listOf(
        Country("CA", "Canada"), Country("FR", "France"), Country("IE", "Ireland"),
        Country("PL", "Poland"), Country("GB", "United Kingdom"), Country("US", "United States"),
    )
    private val networks = listOf(
        network("dublinbikes", "dublinbikes", "Dublin", "IE"),
        network("galway", "TFI Bikes", "Galway", "IE"),
        network("bixi", "Bixi", "Montréal, QC", "CA"),
        network("velib", "Vélib' Métropole", "Paris", "FR"),
        network("lodz", "Łódzki Rower Publiczny", "Łódź", "PL"),
        network("santander", "Santander Cycles", "London", "GB"),
        network("citi", "Citi Bike", "New York, NY", "US"),
        network("york", "York Bikes", "York", "GB"),
    )

    private fun network(id: String, name: String, city: String, country: String) =
        Network(id, name, city, country, 0.0, 0.0)

    private fun networkIds(query: String) =
        searchNetworks(query, countries, networks)!!.networks.map { it.network.id }

    private fun countryCodes(query: String) =
        searchNetworks(query, countries, networks)!!.countries.map { it.code }

    @Test
    fun `nothing typed is not a search`() {
        assertNull(searchNetworks("", countries, networks))
        assertNull(searchNetworks("  ' ", countries, networks))
    }

    @Test
    fun `matches from the first letter`() {
        assertEquals(listOf("galway"), networkIds("g"))
        assertEquals(listOf("dublinbikes"), networkIds("DUB"))
    }

    @Test
    fun `short queries only match the start of words`() {
        assertEquals(emptyList(), networkIds("bl"))
        assertEquals(listOf("dublinbikes"), networkIds("blin"))
    }

    @Test
    fun `accents and apostrophes are ignored either way round`() {
        assertEquals(listOf("bixi"), networkIds("montreal"))
        assertEquals(listOf("bixi"), networkIds("Montréal"))
        assertEquals(listOf("lodz"), networkIds("lodz"))
        assertEquals(listOf("velib"), networkIds("velib metro"))
    }

    @Test
    fun `a country finds itself but not all of its networks`() {
        assertEquals(listOf("IE"), countryCodes("ireland"))
        assertEquals(emptyList(), networkIds("ireland"))
        assertEquals(listOf("GB", "US"), countryCodes("united"))
    }

    @Test
    fun `words can match city name and country`() {
        assertEquals(listOf("galway"), networkIds("galway ireland"))
        assertEquals(listOf("citi"), networkIds("citi bike new york"))
        assertEquals(emptyList(), networkIds("galway france"))
    }

    @Test
    fun `cities starting with the query come first`() {
        assertEquals(listOf("york", "citi"), networkIds("york"))
    }

    @Test
    fun `no match is an empty result`() {
        assertEquals(true, searchNetworks("zzz", countries, networks)!!.isEmpty)
    }
}
