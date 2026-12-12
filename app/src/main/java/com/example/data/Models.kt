package com.example.data

import kotlinx.serialization.Serializable

@Serializable
data class CompanyProfile(
    val id: String,
    val name: String,
    val slug: String = "",
    val website: String = "",
    val careersUrl: String = "",
    val region: String = "",
    val remotePolicy: String = "",
    val companySize: String = "",
    val technologies: List<String> = emptyList(),
    val blurb: String = "",
    val remoteStatus: String = "",
    val howToApply: String = "",
    val officeLocations: String = "",
    val hq: String = "",
    val otherOffices: String = "",
    val leadershipProximity: String = "",
    val globalCompensation: String = "",
    val glassdoorUrl: String = "",
    val glassdoorRating: String = "",
    val valuesUrl: String = "",
    val cultureUrl: String = "",
    val addedAt: String = "",
    val updatedAt: String = "",
    val sources: List<String> = emptyList()
)

@Serializable
data class JobPosting(
    val id: String,
    val company: String,
    val title: String,
    val location: String,
    val publishedDate: String,
    val url: String,
    val region: String
)

@Serializable
data class JobBoard(
    val id: String,
    val name: String,
    val url: String,
    val category: String,
    val description: String = "",
    val sources: List<String> = emptyList()
)

@Serializable
data class ResourceItem(
    val id: String,
    val title: String,
    val url: String,
    val category: String,
    val description: String = "",
    val source: String = ""
)

@Serializable
data class SourceRepo(
    val name: String,
    val forkUrl: String,
    val upstreamName: String,
    val upstreamUrl: String,
    val license: String,
    val includedInBundle: Boolean
)

enum class ThemePreference {
    SYSTEM, LIGHT, DARK
}

data class UserPreferences(
    val savedCompanyIds: Set<String> = emptySet(),
    val savedJobIds: Set<String> = emptySet(),
    val savedBoardIds: Set<String> = emptySet(),
    val savedResourceIds: Set<String> = emptySet(),
    val themePreference: ThemePreference = ThemePreference.SYSTEM
) {
    val totalSavedCount: Int
        get() = savedCompanyIds.size + savedJobIds.size + savedBoardIds.size + savedResourceIds.size
}
