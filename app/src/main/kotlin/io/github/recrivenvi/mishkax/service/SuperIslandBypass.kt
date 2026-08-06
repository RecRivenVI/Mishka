package io.github.recrivenvi.mishkax.service

import android.util.Log
import io.github.recrivenvi.mishkax.platform.privileged.Authorizer
import io.github.recrivenvi.mishkax.platform.privileged.DeviceCapabilityProvider
import io.github.recrivenvi.mishkax.platform.privileged.DirectPrivilegedSession
import io.github.recrivenvi.mishkax.platform.privileged.PrivilegedOperationProvider
import io.github.recrivenvi.mishkax.platform.privileged.isAuthorizerAvailable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class SuperIslandBypass(
    private val provider: PrivilegedOperationProvider,
    private val capabilities: DeviceCapabilityProvider,
    private val scope: CoroutineScope,
    private val refresh: () -> Unit,
) {
    private var active: DirectPrivilegedSession? = null

    @Volatile
    private var retry: Job? = null

    fun resetCooldown() {
        retry?.cancel()
    }

    fun release() {
        resetCooldown()
        val session = active ?: return
        active = null
        val died = !session.isAlive
        runCatching { session.close() }.onFailure { Log.w(TAG, "Failed to close helper", it) }
        if (died) recoverPending()
    }

    fun recoverPending() {
        try {
            val authorizer = provider.pendingAuthorizer() ?: return
            provider.openSession(authorizer) {}.use {
                check(it.remote.restore()) { "Could not restore XMSF networking" }
            }
        } catch (e: Exception) {
            Log.e(TAG, "XMSF recovery pending", e)
        }
    }

    private suspend fun ready(authorizer: Authorizer, isCurrent: () -> Boolean): DirectPrivilegedSession? {
        active?.let {
            if (it.authorizer == authorizer && it.isAlive &&
                capabilities.current().isAuthorizerAvailable(authorizer)
            ) return it
            release()
        }
        if (retry?.isActive == true) return null
        if (!capabilities.current().isAuthorizerAvailable(authorizer)) {
            capabilities.refreshPrivilegeStatusNow(authorizer)
        }
        if (!isCurrent()) return null
        check(capabilities.current().isAuthorizerAvailable(authorizer)) { "$authorizer unavailable" }
        val session = provider.openSession(authorizer) { refresh() }
        active = session
        check(session.remote.restore()) { "Previous XMSF window still active" }
        return session
    }

    suspend fun publish(authorizer: Authorizer, isCurrent: () -> Boolean, post: () -> Unit) {
        if (authorizer == Authorizer.None) {
            release()
            post()
            return
        }
        var posted = false
        try {
            val session = ready(authorizer, isCurrent)
            if (!isCurrent()) return
            if (session == null) {
                post()
                return
            }
            try {
                check(session.remote.beginWindow()) { "XMSF window unavailable" }
                if (!isCurrent()) return
                post()
                posted = true
                // 发布后需为系统处理通知预留时间，过早恢复联网会影响超级岛显示。
                delay(125)
            } finally {
                check(session.remote.restore()) { "XMSF restore failed" }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Notification helper failed with $authorizer", e)
            val died = active?.isAlive == false
            release()
            if (!posted) post()
            // 授权不可用时避免每秒重新请求，同时让静态通知也有重试机会。
            retry = scope.launch {
                delay(if (died) 1_000 else 30_000)
                refresh()
            }
        }
    }

    private companion object {
        const val TAG = "SuperIslandBypass"
    }
}
