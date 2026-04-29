package com.example.ui.screens.item

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.model.Product
import com.example.repository.ProductRepository
import com.example.ui.Route
import com.example.ui.screens.list.ProductListScreenViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductScreenViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    sealed interface UiState {
        data object Loading : UiState
        data class Content(val item: Product) : UiState
        data class Error(val message: String) : UiState
    }

    sealed interface UiAction {
        data object BackClick : UiAction
        data object RefreshList : UiAction
    }

    sealed interface Destination {
        data object Up : Destination
    }

    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state = _state.asStateFlow()

    private val _navigation = MutableSharedFlow<Destination>()
    val navigation = _navigation.asSharedFlow()

    val id = savedStateHandle.toRoute<Route.Product>().id

    init {
        loadContent()
    }

    private fun loadContent(force: Boolean = false) {
        viewModelScope.launch {
            _state.emit(UiState.Loading)
            productRepository.getProduct(id)
                .onLeft {
                    _state.emit(UiState.Error(it.message ?: "Something went wrong!"))
                }.onRight {
                    it.collect {
                        _state.emit(UiState.Content(it))
                    }
                }
        }
    }

    fun onAction(action: UiAction) {
        when (action) {
            is UiAction.BackClick -> viewModelScope.launch {
                _navigation.emit(Destination.Up)
            }

            UiAction.RefreshList -> loadContent(true)
        }
    }


}