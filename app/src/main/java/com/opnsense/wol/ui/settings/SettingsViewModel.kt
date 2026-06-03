package com.opnsense.wol.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opnsense.wol.data.local.FirewallEntity
import com.opnsense.wol.data.repository.FirewallRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: FirewallRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllFlow().collect { entities ->
                _uiState.value = SettingsUiState(
                    firewalls = entities.map { it.toItem() },
                    isLoading = false
                )
            }
        }
    }

    fun saveFirewall(
        id: Long?,
        name: String,
        url: String,
        apiKey: String,
        apiSecret: String,
        allowUntrusted: Boolean
    ) {
        viewModelScope.launch {
            val entity = FirewallEntity(
                id = id ?: 0,
                name = name.trim(),
                url = url.trim(),
                apiKey = apiKey.trim(),
                apiSecret = apiSecret.trim(),
                allowUntrusted = allowUntrusted
            )
            if (id != null && id > 0) {
                repository.update(entity)
            } else {
                repository.insert(entity)
            }
        }
    }

    fun deleteFirewall(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }
}

private fun FirewallEntity.toItem() = FirewallItem(
    id = id,
    name = name,
    url = url,
    apiKey = apiKey,
    apiSecret = apiSecret,
    allowUntrusted = allowUntrusted
)