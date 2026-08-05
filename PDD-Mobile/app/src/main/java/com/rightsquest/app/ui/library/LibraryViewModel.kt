package com.rightsquest.app.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rightsquest.app.data.local.UserPreferencesStore
import com.rightsquest.app.data.local.dao.LegalFactDao
import com.rightsquest.app.data.local.entity.LegalFactEntity
import com.rightsquest.app.data.local.entity.SavedSummariesEntity
import com.rightsquest.app.data.repository.ProgressRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.rightsquest.app.data.local.dao.SummaryDao
import com.rightsquest.app.data.local.entity.SummaryDataEntity

data class LibraryUiState(
    val preferredLanguage: String = "en",
    val searchQuery: String = "",
    val selectedCategory: String = "all",
    val filteredFacts: List<LegalFactEntity> = emptyList(),
    val savedSummaries: List<SavedSummariesEntity> = emptyList()
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val preferencesStore: UserPreferencesStore,
    private val legalFactDao: LegalFactDao,
    private val summaryDao: SummaryDao,
    private val progressRepository: ProgressRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("all")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private fun getUserId(): String {
        return firebaseAuth.currentUser?.uid ?: "local_user"
    }

    val uiState: StateFlow<LibraryUiState> = combine(
        preferencesStore.preferredLanguage,
        _searchQuery,
        _selectedCategory,
        legalFactDao.getAll(),
        progressRepository.observeSavedSummaries(getUserId())
    ) { language, query, category, allFacts, summaries ->
        val filtered = allFacts.filter { fact ->
            val matchesCategory = (category == "all") || (fact.categoryId == category)
            val matchesQuery = if (query.isBlank()) true else {
                fact.textEn.contains(query, ignoreCase = true) ||
                fact.textTa.contains(query, ignoreCase = true) ||
                (fact.sourceEn?.contains(query, ignoreCase = true) == true) ||
                (fact.sourceTa?.contains(query, ignoreCase = true) == true)
            }
            matchesCategory && matchesQuery
        }

        LibraryUiState(
            preferredLanguage = language,
            searchQuery = query,
            selectedCategory = category,
            filteredFacts = filtered,
            savedSummaries = summaries
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun getSummaryData(scenarioId: String): Flow<SummaryDataEntity?> =
        summaryDao.getByScenario(scenarioId)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun deleteSummary(scenarioId: String) {
        viewModelScope.launch {
            progressRepository.deleteSavedSummary(getUserId(), scenarioId)
        }
    }
}
