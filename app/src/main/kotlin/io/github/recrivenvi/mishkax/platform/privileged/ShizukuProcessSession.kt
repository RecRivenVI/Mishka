package io.github.recrivenvi.mishkax.platform.privileged

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import android.util.Log
import rikka.shizuku.Shizuku
import io.github.recrivenvi.mishkax.BuildConfig
import java.io.Closeable
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class ShizukuProcessSession(private val context: Context) {
    internal fun connect(): Connection {
        check(Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            "Shizuku is unavailable or permission was not granted"
        }
        // 每次绑定使用独立 tag，迟到的失败回调或 unbind 不能拆掉接替它的新会话。
        val args =
            Shizuku.UserServiceArgs(ComponentName(context, NotificationNetworkService::class.java))
                .tag("notification-${UUID.randomUUID()}")
                .processNameSuffix("notification")
                .version(BuildConfig.VERSION_CODE)
                // app 死亡后仍须留在独立进程完成恢复，不能让 Shizuku 先按客户端生命周期杀掉它。
                .daemon(true)
        val ready = CountDownLatch(1)
        val remote = AtomicReference<INotificationNetwork?>()
        val callback = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                remote.set(INotificationNetwork.Stub.asInterface(service))
                ready.countDown()
            }

            override fun onServiceDisconnected(name: ComponentName) {
                remote.set(null)
                ready.countDown()
            }
        }
        try {
            Shizuku.bindUserService(args, callback)
            val connected = ready.await(5, TimeUnit.SECONDS)
            check(connected) { "Timed out binding Shizuku notification service" }
            val service = checkNotNull(remote.get()) { "Shizuku notification service disconnected" }
            return Connection(args, callback, service)
        } catch (error: Exception) {
            unbind(args, callback)
            throw error
        }
    }

    internal class Connection(
        val args: Shizuku.UserServiceArgs,
        val callback: ServiceConnection,
        val remote: INotificationNetwork,
    ) : Closeable {
        override fun close() = unbind(args, callback)
    }

    private companion object {
        fun unbind(args: Shizuku.UserServiceArgs, callback: ServiceConnection) {
            runCatching { Shizuku.unbindUserService(args, callback, true) }
                .onFailure {
                    Log.w(
                        "ShizukuProcessSession",
                        "Failed to remove notification service",
                        it
                    )
                }
            runCatching { Shizuku.unbindUserService(args, callback, false) }
                .onFailure {
                    Log.w(
                        "ShizukuProcessSession",
                        "Failed to detach notification service",
                        it
                    )
                }
        }
    }
}
