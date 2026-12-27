package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserAccount
import com.example.data.model.WalletTransaction
import com.example.data.repository.AccountRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isRegisterMode: Boolean = false,
    val showLinkCardDialog: Boolean = false,
    val showTopUpDialog: Boolean = false,
    val isBusy: Boolean = false,
    val authError: String? = null,
    val promoMessage: String? = null,
    val isPromoError: Boolean = false,
)

class ProfileViewModel(
    private val repository: AccountRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val activeUser: StateFlow<UserAccount?> = repository.activeUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val transactions: StateFlow<List<WalletTransaction>> = repository.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun setAuthMode(register: Boolean) {
        _uiState.update { it.copy(isRegisterMode = register, authError = null) }
    }

    fun register(fullName: String, username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, authError = null) }
            repository.register(fullName, username, password)
                .onSuccess {
                    _uiState.update { it.copy(isBusy = false, authError = null) }
                    _events.emit("Xush kelibsiz, ${it.fullName}!")
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isBusy = false, authError = err.message) }
                }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, authError = null) }
            repository.login(username, password)
                .onSuccess {
                    _uiState.update { it.copy(isBusy = false, authError = null) }
                    _events.emit("Qaytganingiz bilan, ${it.fullName}!")
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isBusy = false, authError = err.message) }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update { it.copy(promoMessage = null, authError = null, isRegisterMode = false) }
            _events.emit("Hisobdan chiqdingiz")
        }
    }

    fun setLinkCardDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showLinkCardDialog = visible) }
    }

    fun linkCard(cardNumber: String, expiry: String, holderName: String) {
        val user = activeUser.value ?: return
        viewModelScope.launch {
            repository.linkCard(user.username, cardNumber, expiry, holderName)
                .onSuccess { msg ->
                    _uiState.update { it.copy(showLinkCardDialog = false) }
                    _events.emit(msg)
                }
                .onFailure { err ->
                    _events.emit(err.message ?: "Karta ulanmadi")
                }
        }
    }

    fun unlinkCard() {
        val user = activeUser.value ?: return
        viewModelScope.launch {
            repository.unlinkCard(user.username)
                .onSuccess { _events.emit("Karta uzildi") }
        }
    }

    fun setTopUpDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showTopUpDialog = visible) }
    }

    fun topUpBalance(amountUsd: Long) {
        val user = activeUser.value ?: return
        viewModelScope.launch {
            repository.topUpBalance(user.username, amountUsd)
                .onSuccess { msg ->
                    _uiState.update { it.copy(showTopUpDialog = false) }
                    _events.emit(msg)
                }
                .onFailure { err ->
                    _events.emit(err.message ?: "Balans to‘ldirilmadi")
                }
        }
    }

    fun purchasePlan(tier: SubscriptionTier) {
        val user = activeUser.value ?: return
        viewModelScope.launch {
            repository.purchaseSubscription(user.username, tier)
                .onSuccess { msg -> _events.emit(msg) }
                .onFailure { err -> _events.emit(err.message ?: "Obuna faollashmadi") }
        }
    }

    fun redeemPromo(code: String) {
        val user = activeUser.value ?: return
        viewModelScope.launch {
            repository.redeemPromoCode(user.username, code)
                .onSuccess { msg ->
                    _uiState.update { it.copy(promoMessage = msg, isPromoError = false) }
                    _events.emit(msg)
                }
                .onFailure { err ->
                    val text = err.message ?: "Promokod noto‘g‘ri"
                    _uiState.update { it.copy(promoMessage = text, isPromoError = true) }
                    _events.emit(text)
                }
        }
    }

    class Factory(private val repository: AccountRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(repository) as T
        }
    }
}
