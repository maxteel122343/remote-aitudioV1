package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "remotework_prefs")

data class CatalogBundle(
    val companies: List<CompanyProfile>,
    val jobs: List<JobPosting>,
    val boards: List<JobBoard>,
    val resources: List<ResourceItem>,
    val sources: List<SourceRepo>
)

class RemoteRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private object Keys {
        val SAVED_COMPANIES = stringSetPreferencesKey("saved_companies")
        val SAVED_JOBS = stringSetPreferencesKey("saved_jobs")
        val SAVED_BOARDS = stringSetPreferencesKey("saved_boards")
        val SAVED_RESOURCES = stringSetPreferencesKey("saved_resources")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemePreference.SYSTEM.name
        val theme = runCatching { ThemePreference.valueOf(themeStr) }.getOrDefault(ThemePreference.SYSTEM)
        UserPreferences(
            savedCompanyIds = prefs[Keys.SAVED_COMPANIES] ?: emptySet(),
            savedJobIds = prefs[Keys.SAVED_JOBS] ?: emptySet(),
            savedBoardIds = prefs[Keys.SAVED_BOARDS] ?: emptySet(),
            savedResourceIds = prefs[Keys.SAVED_RESOURCES] ?: emptySet(),
            themePreference = theme
        )
    }

    suspend fun loadCatalog(): CatalogBundle = withContext(Dispatchers.IO) {
        val companies = readAssetList<CompanyProfile>("companies.json")
        val jobs = readAssetList<JobPosting>("jobs.json")
        val boards = readAssetList<JobBoard>("boards.json")
        val resources = readAssetList<ResourceItem>("resources.json")
        val sources = readAssetList<SourceRepo>("sources_catalog.json")
        CatalogBundle(
            companies = companies,
            jobs = jobs,
            boards = boards,
            resources = resources,
            sources = sources
        )
    }

    private inline fun <reified T> readAssetList(filename: String): List<T> {
        val text = context.assets.open(filename).bufferedReader().use { it.readText() }
        return json.decodeFromString(text)
    }

    suspend fun toggleCompanySaved(id: String) {
        toggleSetValue(Keys.SAVED_COMPANIES, id)
    }

    suspend fun toggleJobSaved(id: String) {
        toggleSetValue(Keys.SAVED_JOBS, id)
    }

    suspend fun toggleBoardSaved(id: String) {
        toggleSetValue(Keys.SAVED_BOARDS, id)
    }

    suspend fun toggleResourceSaved(id: String) {
        toggleSetValue(Keys.SAVED_RESOURCES, id)
    }

    suspend fun setThemePreference(pref: ThemePreference) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = pref.name
        }
    }

    private suspend fun toggleSetValue(key: Preferences.Key<Set<String>>, id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[key] ?: emptySet()
            prefs[key] = if (id in current) current - id else current + id
        }
    }
}
