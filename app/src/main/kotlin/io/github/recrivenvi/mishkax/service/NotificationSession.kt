package io.github.recrivenvi.mishkax.service

import kotlinx.coroutines.channels.Channel

/** 同一服务内的样式切换和流量更新也会淘汰正在等待授权的旧通知。 */
internal class NotificationSession<T> {
    class Update<T>(val content: T, val foreground: Boolean = false)

    private var owner: Any? = null

    @Volatile
    var latest: Update<T>? = null
        private set

    val changes = Channel<Unit>(Channel.CONFLATED)

    @Synchronized
    fun begin(service: Any, content: T, startForeground: () -> Unit) {
        startForeground()
        owner = service
        replace(Update(content, foreground = true))
    }

    @Synchronized
    fun update(service: Any, content: T) {
        if (owner === service) replace(Update(content))
    }

    @Synchronized
    fun refresh() {
        latest?.let { replace(Update(it.content)) }
    }

    @Synchronized
    fun end(service: Any) {
        if (owner !== service) return
        owner = null
        replace(null)
    }

    private fun replace(value: Update<T>?) {
        latest = value
        changes.trySend(Unit)
    }

    // 与停止和交接共用锁，不能在检查完之后又补发旧服务的通知。
    @Synchronized
    fun post(update: Update<T>, action: () -> Unit): Boolean {
        if (latest !== update) return false
        action()
        return true
    }
}
