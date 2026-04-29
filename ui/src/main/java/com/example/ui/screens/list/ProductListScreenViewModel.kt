package com.example.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Product
import com.example.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListScreenViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    sealed interface UiState {
        data object Loading : UiState
        data class Content(
            val items: List<Product>,
            val allCategories: Set<String>,
            val selectedCategories: Set<String>
        ) : UiState

        data class Error(val message: String) : UiState
    }

    sealed interface UiAction {
        data class ProductClick(val id: Int) : UiAction
        data object RefreshList : UiAction

        data class UpdateFilter(val activeCategories: Set<String>) : UiAction

    }

    sealed interface Destination {
        data class Product(val id: Int) : Destination
    }

    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state = _state.asStateFlow()

    private val _navigation = MutableSharedFlow<Destination>()
    val navigation = _navigation.asSharedFlow()

    init {
        loadContent()
    }

    private fun loadContent(force: Boolean = false) {
        viewModelScope.launch {
            _state.emit(UiState.Loading)
            productRepository.getProducts()
                .onLeft {
                    _state.emit(UiState.Error(it.message ?: "Something went wrong!"))
                }.onRight {
                    it.collect {
                        val categories = it.map { it.category }.distinct().toSet()
                        _state.emit(UiState.Content(it, categories, categories))
                    }
                }
        }
    }

    fun onAction(action: UiAction) {
        when (action) {
            is UiAction.ProductClick -> viewModelScope.launch {
                _navigation.emit(Destination.Product(action.id))
            }

            UiAction.RefreshList -> loadContent(true)
            is UiAction.UpdateFilter -> _state.update {
                if (it is UiState.Content)
                    it.copy(selectedCategories = action.activeCategories)
                else it
            }
        }
    }


}