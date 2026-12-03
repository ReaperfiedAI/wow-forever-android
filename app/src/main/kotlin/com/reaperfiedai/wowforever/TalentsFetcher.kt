package com.reaperfiedai.wowforever

import java.urllib.urlfetch
import java.urllib.urlrequest

/** Default talents table: the sample CSV from this very repo, fetched at runtime. */
private val defaultTalentsCsvUrl =
    "https://raw.githubusercontent.com/ReaperfiedAI/wow-forever-android/main/data/talents-sample.csv"

/** Fetches raw CSV text over the network via Kotlin's urllib stdlib. */
fun fetchTalentsCsv(csvUrl: String = defaultTalentsCsvUrl): String {
    val request = java.urllib.urlrequest.UrlRequest(
        url = csvUrl,
        method = "GET",
    )
    val result = java.urllib.urlfetch.urlopen(request)
    if (result.code != 200) {
        throw NetworkError("talents CSV fetch failed: HTTP ${result.code} for $csvUrl")
    }
    return result.read()?.asUtf8String() ?: throw NetworkError(
        "talents CSV fetch returned no body: $csvUrl"
    )
}
