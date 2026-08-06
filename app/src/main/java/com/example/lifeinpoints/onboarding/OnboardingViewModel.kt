// com.example.lifeinpoints.onboarding/OnboardingViewModel.kt
package com.example.lifeinpoints.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lifeinpoints.core.ui.theme.ThemeType
import com.example.lifeinpoints.data.category.CategoryRepositoryNew
import com.example.lifeinpoints.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val categoryRepository: CategoryRepositoryNew
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _onboardingCompleted = MutableStateFlow(false)
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    private val _themeSelected = MutableStateFlow(false)
    val themeSelected: StateFlow<Boolean> = _themeSelected.asStateFlow()

    private val _categoryTemplateSelected = MutableStateFlow(false)
    val categoryTemplateSelected: StateFlow<Boolean> = _categoryTemplateSelected.asStateFlow()

    private val _isApplyingTemplate = MutableStateFlow(false)
    val isApplyingTemplate: StateFlow<Boolean> = _isApplyingTemplate.asStateFlow()

    // Нужна, чтобы шаг выбора шаблона рисовался уже в выбранной пользователем теме
    private val _currentTheme = MutableStateFlow(ThemeType.SYSTEM)
    val currentTheme: StateFlow<ThemeType> = _currentTheme.asStateFlow()

    init {
        viewModelScope.launch {
            // Миграцию выполняем до снятия загрузки, иначе пользователь,
            // обновившийся с прошлой версии, на мгновение увидит выбор шаблона.
            markTemplateStepDoneForExistingUsers()

            settingsRepository.onboardingCompleted.collect { completed ->
                _onboardingCompleted.value = completed
                _isLoading.value = false
            }
        }
        viewModelScope.launch {
            settingsRepository.themeSelected.collect { selected ->
                _themeSelected.value = selected
            }
        }
        viewModelScope.launch {
            settingsRepository.categoryTemplateSelected.collect { selected ->
                _categoryTemplateSelected.value = selected
            }
        }
        viewModelScope.launch {
            settingsRepository.currentTheme.collect { theme ->
                _currentTheme.value = theme
            }
        }
    }

    /**
     * Пользователи, которые обновились с предыдущей версии, категории уже имеют —
     * им шаг выбора шаблона показывать не нужно.
     */
    private suspend fun markTemplateStepDoneForExistingUsers() {
        val alreadySelected = settingsRepository.categoryTemplateSelected.first()
        if (alreadySelected) return

        val hasCategories = categoryRepository.observeAll().first().isNotEmpty()
        if (hasCategories) {
            settingsRepository.setCategoryTemplateSelected(true)
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            settingsRepository.setOnboardingCompleted(true)
        }
    }

    fun setThemeSelected(theme: ThemeType) {
        viewModelScope.launch {
            settingsRepository.updateTheme(theme)
            settingsRepository.setThemeSelected(true)
        }
    }

    /**
     * Создаёт стартовые категории и закрывает шаг выбора шаблона.
     * Пустой список означает, что пользователь решил начать с чистого листа —
     * шаг всё равно считается пройденным.
     */
    fun applyCategoryTemplate(categoryNames: List<String>) {
        if (_isApplyingTemplate.value) return

        viewModelScope.launch {
            _isApplyingTemplate.value = true
            try {
                categoryRepository.addCategories(
                    names = categoryNames,
                    createdAt = TEMPLATE_CATEGORIES_CREATED_AT
                )
                settingsRepository.setCategoryTemplateSelected(true)
            } finally {
                _isApplyingTemplate.value = false
            }
        }
    }

    private companion object {
        // Категории из шаблона видны с самого начала истории,
        // а не только со дня установки приложения.
        const val TEMPLATE_CATEGORIES_CREATED_AT = 0L
    }
}
