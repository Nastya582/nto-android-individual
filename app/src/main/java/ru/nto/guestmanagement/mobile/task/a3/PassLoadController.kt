package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState
import ru.nto.guestmanagement.mobile.model.PassScreenState.Content
import ru.nto.guestmanagement.mobile.model.PassScreenState.InitialError
import ru.nto.guestmanagement.mobile.model.PassScreenState.InitialLoading

class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val current = MutableStateFlow<PassScreenState>(InitialLoading)
    private var initialRequestSent = false
    val state: StateFlow<PassScreenState> = current.asStateFlow()

    @Synchronized
    fun start() {
        if (initialRequestSent) return
        initialRequestSent = true
        loadWithoutCachedData()
    }

    @Synchronized
    fun retry() {
        if (current.value !is InitialError) return
        current.value = InitialLoading
        loadWithoutCachedData()
    }

    @Synchronized
    fun refresh() {
        val visible = current.value as? Content ?: return
        if (visible.isRefreshing) return
        current.value = visible.copy(isRefreshing = true)
        scope.launch {
            val result = repository.load()
            current.value = if (result.isSuccess) {
                Content(result.getOrThrow(), isRefreshing = false, isOffline = false)
            } else {
                visible.copy(isRefreshing = false, isOffline = true)
            }
        }
    }

    private fun loadWithoutCachedData() {
        scope.launch {
            current.value = repository.load().fold(
                onSuccess = { Content(it, isRefreshing = false, isOffline = false) },
                onFailure = { cause ->
                    val message = cause.message
                    InitialError(if (message.isNullOrBlank()) "Не удалось загрузить пропуск" else message)
                },
            )
        }
    }
}
