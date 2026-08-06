package io.github.recrivenvi.mishkax.service

import android.app.Service
import android.content.Context
import io.github.recrivenvi.mishkax.platform.NotificationSettingsSnapshot
import io.github.recrivenvi.mishkax.platform.PlatformStorage
import io.github.recrivenvi.mishkax.platform.TunMode
import io.github.recrivenvi.mishkax.platform.VpnNotificationStyle
import io.github.recrivenvi.mishkax.platform.resolveEffectiveStyle
import io.github.recrivenvi.mishkax.platform.privileged.DeviceCapabilityProvider
import io.github.recrivenvi.mishkax.platform.privileged.Authorizer
import io.github.recrivenvi.mishkax.platform.privileged.PrivilegedOperationProvider
import android.app.NotificationManager
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

sealed interface VpnNotificationContent {
    data object Loading : VpnNotificationContent

    data class Running(val tunMode: TunMode) : VpnNotificationContent

    data class Dynamic(
        val profileName: String,
        val uploadTotal: String,
        val downloadTotal: String,
        val uploadSpeed: String,
        val downloadSpeed: String,
        val tunMode: TunMode,
    ) : VpnNotificationContent
}

class VpnNotificationPublisher(
    private val context: Context,
    private val storage: PlatformStorage,
    private val capabilities: DeviceCapabilityProvider,
    scope: CoroutineScope,
) {
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val session = NotificationSession<VpnNotificationContent>()
    private val bypass = SuperIslandBypass(
        PrivilegedOperationProvider(context), capabilities, scope, session::refresh,
    )

    init {
        scope.launch {
            capabilities.capabilityFlow.drop(1).collect { refresh() }
        }
        // 只有这一个消费方持有特权会话。恢复完成后才会取下一帧或释放会话。
        scope.launch(Dispatchers.IO) {
            try {
                bypass.recoverPending()
                for (signal in session.changes) {
                    try {
                        val update = session.latest
                        if (update == null) bypass.release() else publishCurrent(update)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e("VpnNotification", "Failed to publish notification", e)
                    }
                }
            } finally {
                bypass.release()
            }
        }
    }

    fun startForeground(service: Service, content: VpnNotificationContent) {
        // Binder 连接回调需要主线程，前台服务不能等待授权或辅助进程启动。
        val initial = NotificationHelper.buildVpnNotification(
            context, content, VpnNotificationStyle.Standard, outerGlow = false,
        )
        session.begin(service, content) {
            service.startForeground(NotificationHelper.NOTIFICATION_ID_VPN, initial)
        }
    }

    fun publish(service: Service, content: VpnNotificationContent) = session.update(service, content)

    fun releaseService(service: Service) = session.end(service)

    fun refresh() {
        bypass.resetCooldown()
        session.refresh()
    }

    private suspend fun publishCurrent(update: NotificationSession.Update<VpnNotificationContent>) {
        val settings = NotificationSettingsSnapshot.readFrom(storage)
        val capability = capabilities.current()
        val style = resolveEffectiveStyle(
            selectedStyle = settings.style,
            miIslandAvailable = capability.miIslandAvailable,
            liveActivityAvailable = capability.liveActivityAvailable,
        )
        val authorizer = if (style == VpnNotificationStyle.MiIsland && settings.miIslandBypassRestriction) {
            settings.authorizer
        } else {
            Authorizer.None
        }
        if (update.foreground && style == VpnNotificationStyle.Standard) {
            bypass.release()
            return
        }
        val notification = NotificationHelper.buildVpnNotification(
            context, update.content, style, settings.miIslandOuterGlow,
        )
        bypass.publish(authorizer, isCurrent = { session.latest === update }) {
            session.post(update) {
                manager.notify(NotificationHelper.NOTIFICATION_ID_VPN, notification)
            }
        }
    }
}
