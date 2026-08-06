package io.github.recrivenvi.mishkax.platform.privileged

import android.os.IBinder
import java.io.Closeable

internal class DirectPrivilegedSession(
    val authorizer: Authorizer,
    val remote: INotificationNetwork,
    private val handle: Closeable,
    private val onDeath: IBinder.DeathRecipient,
) : Closeable {
    val isAlive: Boolean get() = remote.asBinder().isBinderAlive

    override fun close() {
        try {
            remote.asBinder().unlinkToDeath(onDeath, 0)
            // Shizuku 的 shell 身份不能锁应用文件。解绑前等待旧窗口恢复完毕。
            if (isAlive) remote.finish()
        } finally {
            handle.close()
        }
    }
}
