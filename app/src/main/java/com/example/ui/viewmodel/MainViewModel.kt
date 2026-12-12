package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CompanyProfile
import com.example.data.JobBoard
import com.example.data.JobPosting
import com.example.data.LabelMaps
import com.example.data.RemoteRepository
import com.example.data.ResourceItem
import com.example.data.SourceRepo
import com.example.data.ThemePreference
import com.example.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CatalogLoadState {
    data object Loading : CatalogLoadState
    data class Ready(
        val companies: List<CompanyProfile>,
        val jobs: List<JobPosting>,
        val boards: List<JobBoard>,
        val resources: List<ResourceItem>,
        val sources: List<SourceRepo>
    ) : CatalogLoadState
    data class Error(val message: String) : CatalogLoadState
}

data class CompanyFilters(
    val query: String = "",
    val region: String? = null,
    val remotePolicy: String? = null,
    val technology: String? = null,
    val companySize: String? = null,
    val onlyRemoteLed: Boolean = false,
    val onlyGlobalPay: Boolean = false
) {
    val activeFilterCount: Int
        get() = listOfNotNull(region, remotePolicy, technology, companySize).size +
            (if (onlyRemoteLed) 1 else 0) +
            (if (onlyGlobalPay) 1 else 0)
}

data class JobFilters(
    val query: String = "",
    val region: String = "All"
)

enum class ExploreSegment {
    BOARDS, RESOURCES
}

data class ExploreFilters(
    val segment: ExploreSegment = ExploreSegment.BOARDS,
    val query: String = "",
    val boardCategory: String = "All",
    val resourceCategory: String = "All"
)

data class MainUiState(
    val loadState: CatalogLoadState = CatalogLoadState.Loading,
    val preferences: UserPreferences = UserPreferences(),
    val companyFilters: CompanyFilters = CompanyFilters(),
    val jobFilters: JobFilters = JobFilters(),
    val exploreFilters: ExploreFilters = ExploreFilters(),
    val featuredCompanies: List<CompanyProfile> = emptyList(),
    val filteredCompanies: List<CompanyProfile> = emptyList(),
    val filteredJobs: List<JobPosting> = emptyList(),
    val filteredBoards: List<JobBoard> = emptyList(),
    val filteredResources: List<ResourceItem> = emptyList(),
    val boardCategories: List<String> = listOf("All"),
    val resourceCategories: List<String> = listOf("All"),
    val jobRegions: List<String> = listOf("All"),
    val jobRegionCounts: Map<String, Int> = emptyMap()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RemoteRepository(application.applicationContext)

    private val catalogState = MutableStateFlow<CatalogLoadState>(CatalogLoadState.Loading)
    private val companyFilters = MutableStateFlow(CompanyFilters())
    private val jobFilters = MutableStateFlow(JobFilters())
    private val exploreFilters = MutableStateFlow(ExploreFilters())

    val uiState: StateFlow<MainUiState> = combine(
        catalogState,
        repository.userPreferences,
        companyFilters,
        jobFilters,
        exploreFilters
    ) { catalog, prefs, cFilter, jFilter, eFilter ->
        when (catalog) {
            is CatalogLoadState.Loading -> MainUiState(loadState = catalog, preferences = prefs)
            is CatalogLoadState.Error -> MainUiState(loadState = catalog, preferences = prefs)
            is CatalogLoadState.Ready -> {
                val featured = catalog.companies.filter { it.slug in LabelMaps.featuredCompanySlugs }

                val cQuery = cFilter.query.trim().lowercase()
                val fCompanies = catalog.companies.filter { c ->
                    val matchesQuery = cQuery.isEmpty() ||
                        c.name.lowercase().contains(cQuery) ||
                        c.blurb.lowercase().contains(cQuery) ||
                        c.technologies.any { it.lowercase().contains(cQuery) } ||
                        c.hq.lowercase().contains(cQuery)
                    val matchesRegion = cFilter.region == null || c.region == cFilter.region
                    val matchesPolicy = cFilter.remotePolicy == null || c.remotePolicy == cFilter.remotePolicy
                    val matchesTech = cFilter.technology == null || c.technologies.contains(cFilter.technology)
                    val matchesSize = cFilter.companySize == null || c.companySize == cFilter.companySize
                    val matchesLed = !cFilter.onlyRemoteLed || c.leadershipProximity.isNotBlank()
                    val matchesPay = !cFilter.onlyGlobalPay || c.globalCompensation == "Competitive"
                    matchesQuery && matchesRegion && matchesPolicy && matchesTech && matchesSize && matchesLed && matchesPay
                }

                val jQuery = jFilter.query.trim().lowercase()
                val fJobs = catalog.jobs.filter { j ->
                    val matchesQuery = jQuery.isEmpty() ||
                        j.title.lowercase().contains(jQuery) ||
                        j.company.lowercase().contains(jQuery) ||
                        j.location.lowercase().contains(jQuery)
                    val matchesReg = jFilter.region == "All" || j.region == jFilter.region
                    matchesQuery && matchesReg
                }

                val eQuery = eFilter.query.trim().lowercase()
                val fBoards = catalog.boards.filter { b ->
                    val matchesQuery = eQuery.isEmpty() ||
                        b.name.lowercase().contains(eQuery) ||
                        b.description.lowercase().contains(eQuery) ||
                        b.category.lowercase().contains(eQuery)
                    val matchesCat = eFilter.boardCategory == "All" || b.category == eFilter.boardCategory
                    matchesQuery && matchesCat
                }

                val fResources = catalog.resources.filter { r ->
                    val matchesQuery = eQuery.isEmpty() ||
                        r.title.lowercase().contains(eQuery) ||
                        r.description.lowercase().contains(eQuery) ||
                        r.category.lowercase().contains(eQuery)
                    val matchesCat = eFilter.resourceCategory == "All" || r.category == eFilter.resourceCategory
                    matchesQuery && matchesCat
                }

                val bCats = listOf("All") + catalog.boards.map { it.category }.distinct().sorted()
                val rCats = listOf("All") + catalog.resources.map { it.category }.distinct().sorted()
                val regCounts = catalog.jobs.groupingBy { it.region }.eachCount()
                val jRegs = listOf("All") + listOf(
                    "Worldwide / Remote",
                    "North America",
                    "Europe & EMEA",
                    "Latin America",
                    "Asia Pacific",
                    "Other"
                ).filter { regCounts.containsKey(it) }

                MainUiState(
                    loadState = catalog,
                    preferences = prefs,
                    companyFilters = cFilter,
                    jobFilters = jFilter,
                    exploreFilters = eFilter,
                    featuredCompanies = featured,
                    filteredCompanies = fCompanies,
                    filteredJobs = fJobs,
                    filteredBoards = fBoards,
                    filteredResources = fResources,
                    boardCategories = bCats,
                    resourceCategories = rCats,
                    jobRegions = jRegs,
                    jobRegionCounts = regCounts
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            catalogState.value = CatalogLoadState.Loading
            runCatching { repository.loadCatalog() }
                .onSuccess { bundle ->
                    catalogState.value = CatalogLoadState.Ready(
                        companies = bundle.companies,
                        jobs = bundle.jobs,
                        boards = bundle.boards,
                        resources = bundle.resources,
                        sources = bundle.sources
                    )
                }
                .onFailure { err ->
                    catalogState.value = CatalogLoadState.Error(
                        err.localizedMessage ?: "Failed to load bundled remote work sources."
                    )
                }
        }
    }

    fun updateCompanyQuery(query: String) {
        companyFilters.update { it.copy(query = query) }
    }

    fun updateCompanyRegion(region: String?) {
        companyFilters.update { it.copy(region = if (it.region == region) null else region) }
    }

    fun updateCompanyPolicy(policy: String?) {
        companyFilters.update { it.copy(remotePolicy = if (it.remotePolicy == policy) null else policy) }
    }

    fun updateCompanyTech(tech: String?) {
        companyFilters.update { it.copy(technology = if (it.technology == tech) null else tech) }
    }

    fun setCompanyTechDirect(tech: String?) {
        companyFilters.update { CompanyFilters(technology = tech) }
    }

    fun updateCompanySize(size: String?) {
        companyFilters.update { it.copy(companySize = if (it.companySize == size) null else size) }
    }

    fun toggleRemoteLedFilter() {
        companyFilters.update { it.copy(onlyRemoteLed = !it.onlyRemoteLed) }
    }

    fun toggleGlobalPayFilter() {
        companyFilters.update { it.copy(onlyGlobalPay = !it.onlyGlobalPay) }
    }

    fun clearCompanyFilters() {
        companyFilters.value = CompanyFilters()
    }

    fun updateJobQuery(query: String) {
        jobFilters.update { it.copy(query = query) }
    }

    fun updateJobRegion(region: String) {
        jobFilters.update { it.copy(region = region) }
    }

    fun setExploreSegment(segment: ExploreSegment) {
        exploreFilters.update { it.copy(segment = segment) }
    }

    fun updateExploreQuery(query: String) {
        exploreFilters.update { it.copy(query = query) }
    }

    fun updateBoardCategory(category: String) {
        exploreFilters.update { it.copy(boardCategory = category) }
    }

    fun updateResourceCategory(category: String) {
        exploreFilters.update { it.copy(resourceCategory = category) }
    }

    fun toggleCompanySaved(id: String) {
        viewModelScope.launch { repository.toggleCompanySaved(id) }
    }

    fun toggleJobSaved(id: String) {
        viewModelScope.launch { repository.toggleJobSaved(id) }
    }

    fun toggleBoardSaved(id: String) {
        viewModelScope.launch { repository.toggleBoardSaved(id) }
    }

    fun toggleResourceSaved(id: String) {
        viewModelScope.launch { repository.toggleResourceSaved(id) }
    }

    fun setThemePreference(pref: ThemePreference) {
        viewModelScope.launch { repository.setThemePreference(pref) }
    }

    fun getCompanyById(id: String): CompanyProfile? {
        val ready = catalogState.value as? CatalogLoadState.Ready ?: return null
        return ready.companies.firstOrNull { it.id == id }
    }
}
