package com.lukeneedham.bikemode.bike

/** What the user configures: the aliases (see [AliasBook]) and the language model that answers everything else. */
data class BikeSettings(
    val aliasesText: String = "",
    val llmEndpoint: String = "",
    val llmApiKey: String = "",
    val llmModel: String = "",
)
