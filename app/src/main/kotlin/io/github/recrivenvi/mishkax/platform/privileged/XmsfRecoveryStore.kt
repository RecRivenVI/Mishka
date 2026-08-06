package io.github.recrivenvi.mishkax.platform.privileged

import java.nio.ByteBuffer

internal data class XmsfRecoveryRecord(val authorizer: Authorizer, val chainWasEnabled: Boolean)

/**
 * 只记录本次开机、本 UID 下尚未恢复的窗口。两种辅助进程共享同一文件，
 * 正常恢复或客户端死亡后均立即清空。重启会清掉临时规则，无需逐帧 fsync。
 */
internal class XmsfRecoveryStore(
    val uid: Int,
    private val bootCount: Int,
    initial: ByteArray,
    private val persist: (ByteArray) -> Unit,
) {
    var pending: XmsfRecoveryRecord? = decode(initial, uid, bootCount)
        private set

    fun arm(authorizer: Authorizer, chainWasEnabled: Boolean) {
        check(pending == null)
        val code = when (authorizer) {
            Authorizer.Root -> 1
            Authorizer.Shizuku -> 2
            Authorizer.None -> error("Missing notification authorizer")
        }
        val data = ByteBuffer.allocate(SIZE)
            .putInt(MAGIC).putInt(bootCount).putInt(uid).putInt(if (chainWasEnabled) code else -code)
        persist(data.array())
        pending = XmsfRecoveryRecord(authorizer, chainWasEnabled)
    }

    fun clear() {
        persist(EMPTY)
        pending = null
    }

    companion object {
        const val SIZE = 16
        const val PACKAGE = "com.xiaomi.xmsf"
        private const val MAGIC = 0x584d5302
        private val EMPTY = ByteArray(SIZE)

        fun decode(bytes: ByteArray, uid: Int, bootCount: Int): XmsfRecoveryRecord? {
            if (bytes.size != SIZE) return null
            val data = ByteBuffer.wrap(bytes)
            if (data.int != MAGIC || data.int != bootCount || data.int != uid) return null
            val code = data.int
            val authorizer = when (code) {
                1, -1 -> Authorizer.Root
                2, -2 -> Authorizer.Shizuku
                else -> return null
            }
            return XmsfRecoveryRecord(authorizer, chainWasEnabled = code > 0)
        }
    }
}
