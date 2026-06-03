package com.opnsense.wol.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opnsense.wol.data.local.FirewallEntity
import com.opnsense.wol.data.model.FirewallWolHost
import com.opnsense.wol.data.repository.FirewallRepository
import com.opnsense.wol.data.repository.WolRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val firewallRepository: FirewallRepository,
    private val wolRepository: WolRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadHosts()
    }

    fun loadHosts() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            try {
                val firewalls = firewallRepository.getAll()
                if (firewalls.isEmpty()) {
                    _uiState.value = DashboardUiState.Success(
                        hosts = emptyList(),
                        errors = emptyList()
                    )
                    return@launch
                }

                val allHosts = mutableListOf<FirewallWolHost>()
                val errors = mutableListOf<FirewallError>()

                for (firewall in firewalls) {
                    val result = wolRepository.fetchHosts(firewall)
                    allHosts.addAll(result.hosts)
                    if (result.error != null) {
                        errors.add(FirewallError(firewall.name, result.error))
                    }
                }

                _uiState.value = DashboardUiState.Success(
                    hosts = allHosts.sortedBy { it.displayName },
                    errors = errors
                )
            } catch (e: Exception) {
                _uiState.value = DashboardUiState.Error(
                    message = e.message ?: "Failed to load hosts"
                )
            }
        }
    }

    fun wakeHost(host: FirewallWolHost) {
        viewModelScope.launch {
            val current = _uiState.value as? DashboardUiState.Success ?: return@launch
            _uiState.value = current.copy(sendingHost = host.uuid, sentHost = null, failedHost = null)

            val firewall = firewallRepository.getById(host.firewallId)
            if (firewall == null) {
                _uiState.value = current.copy(
                    sendingHost = null,
                    failedHost = host.uuid
                )
                return@launch
            }

            val result = wolRepository.wakeHost(firewall, host.uuid)
            if (result.isSuccess) {
                _uiState.value = current.copy(
                    sendingHost = null,
                    sentHost = host.uuid
                )
            } else {
                _uiState.value = current.copy(
                    sendingHost = null,
                    failedHost = host.uuid
                )
            }
        }
    }

    fun clearSentFeedback() {
        val current = _uiState.value as? DashboardUiState.Success ?: return
        _uiState.value = current.copy(sentHost = null, failedHost = null)
    }
}