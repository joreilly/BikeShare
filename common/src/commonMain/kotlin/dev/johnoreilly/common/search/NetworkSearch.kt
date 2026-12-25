package dev.johnoreilly.common.search

import dev.johnoreilly.common.model.Network
import dev.johnoreilly.common.viewmodel.Country

data class SearchResults(val countries: List<Country>, val networks: List<NetworkResult>) {
    val isEmpty: Boolean get() = countries.isEmpty() && networks.isEmpty()
}

/** A matching network, with its country's name as cities in different countries share names. */
data class NetworkResult(val network: Network, val countryName: String)

/**
 * The countries and networks matching what's been typed so far, or null if that's nothing.
 *
 * Every word has to match the start of a word, or, from three letters, any part of one ("bikes"
 * finds "dublinbikes"). Case, accents and punctuation are ignored. Words can be spread over a
 * network's city, name and country ("galway ireland"), but a country alone only finds the country
 * itself rather than listing every one of its networks.
 *
 * Results starting with the whole query come first.
 */
internal fun searchNetworks(query: String, countries: List<Country>, networks: List<Network>): SearchResults? {
    val words = query.searchWords()
    if (words.isEmpty()) return null
    val wholeQuery = words.joinToString(" ")
    val countryNames = countries.associate { it.code to it.displayName }

    fun startsWithQuery(text: String) = text.searchWords().joinToString(" ").startsWith(wholeQuery)

    val matchingCountries = countries.filter { country ->
        val name = country.displayName.searchWords()
        words.all { it.matchesAny(name) }
    }.sortedWith(compareBy({ !startsWithQuery(it.displayName) }, { it.displayName }))

    val matchingNetworks = networks.mapNotNull { network ->
        val countryName = countryNames[network.country] ?: network.country
        val cityAndName = network.city.searchWords() + network.name.searchWords()
        val country = countryName.searchWords()
        val matches = words.any { it.matchesAny(cityAndName) } &&
            words.all { it.matchesAny(cityAndName) || it.matchesAny(country) }
        if (matches) NetworkResult(network, countryName) else null
    }.sortedWith(
        compareBy(
            { !startsWithQuery(it.network.city) },
            { !startsWithQuery(it.network.name) },
            { it.network.city },
            { it.network.name },
        )
    )

    return SearchResults(matchingCountries, matchingNetworks)
}

private const val MIN_LENGTH_WITHIN_WORD = 3

private fun String.matchesAny(words: List<String>): Boolean = words.any {
    it.startsWith(this) || (length >= MIN_LENGTH_WITHIN_WORD && it.contains(this))
}

/** Lower-case words without accents or apostrophes: "Vélib' Métropole" gives "velib", "metropole". */
private fun String.searchWords(): List<String> = buildString {
    for (char in this@searchWords.lowercase()) {
        when {
            char == '\'' || char == '’' || char in COMBINING_MARKS -> Unit
            char.isLetterOrDigit() -> append(UNACCENTED[char] ?: char)
            else -> append(' ')
        }
    }
}.split(' ').filter { it.isNotEmpty() }

private val COMBINING_MARKS = '\u0300'..'\u036F'

// There's no Unicode normalisation in common Kotlin, so this covers European languages' letters
private val UNACCENTED: Map<Char, String> = buildMap {
    listOf(
        "a" to "àáâãäåāăą", "c" to "çćĉċč", "d" to "ďđð", "e" to "èéêëēĕėęě", "g" to "ĝğġģ",
        "h" to "ĥħ", "i" to "ìíîïĩīĭįı", "j" to "ĵ", "k" to "ķ", "l" to "ĺļľŀł", "n" to "ñńņňŉ",
        "o" to "òóôõöøōŏő", "r" to "ŕŗř", "s" to "śŝşšș", "t" to "ţťŧț", "u" to "ùúûüũūŭůűų",
        "w" to "ŵ", "y" to "ýÿŷ", "z" to "źżž", "ae" to "æ", "oe" to "œ", "ss" to "ß", "th" to "þ",
        "α" to "ά", "ε" to "έ", "η" to "ή", "ι" to "ίϊΐ", "ο" to "ό", "υ" to "ύϋΰ", "ω" to "ώ",
    ).forEach { (plain, accented) -> accented.forEach { put(it, plain) } }
}
