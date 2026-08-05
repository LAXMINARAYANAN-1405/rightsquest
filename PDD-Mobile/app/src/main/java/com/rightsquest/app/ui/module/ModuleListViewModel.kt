package com.rightsquest.app.ui.module

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rightsquest.app.data.local.entity.LawCategoryEntity
import com.rightsquest.app.data.repository.LearnRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ModuleListViewModel @Inject constructor(
    learnRepository: LearnRepository,
) : ViewModel() {
    val categories: StateFlow<List<LawCategoryEntity>> = learnRepository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
