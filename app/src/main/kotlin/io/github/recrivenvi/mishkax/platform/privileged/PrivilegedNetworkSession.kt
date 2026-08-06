package io.github.recrivenvi.mishkax.platform.privileged

internal class PrivilegedNetworkSession(
    private val operations: PrivilegedOperations,
    private val store: XmsfRecoveryStore,
    private val authorizer: Authorizer,
) {
    @Volatile
    private var closing = false

    @Synchronized
    fun beginWindow(): Boolean {
        if (closing || store.pending != null) return false
        val enabled = operations.isPackageNetworkingEnabled(store.uid) ?: return false
        // 已有的禁网规则属于用户或其他程序，连全局链开关也不能改。
        if (!enabled) return true
        val chain = operations.isPackageFirewallChainEnabled() ?: return false
        store.arm(authorizer, chain)
        if (!operations.setPackageNetworkingEnabled(store.uid, false) ||
            (!chain && !operations.setPackageFirewallChainEnabled(true))
        ) {
            restorePending()
            return false
        }
        return true
    }

    @Synchronized
    fun restore(): Boolean = !closing && restorePending()

    fun close(): Boolean {
        // 先拒绝排队中的 Binder 调用，再等已进入的操作收尾。
        closing = true
        return synchronized(this) { restorePending() }
    }

    private fun restorePending(): Boolean {
        val pending = store.pending ?: return true
        val enabled = operations.isPackageNetworkingEnabled(store.uid) ?: return false
        // UID 已被其他程序恢复时，不再改动它的规则或全局链。
        val chainRestored = enabled || pending.chainWasEnabled || when (operations.isPackageFirewallChainEnabled()) {
            true -> operations.setPackageFirewallChainEnabled(false)
            false -> true
            null -> false
        }
        if (!enabled && !operations.setPackageNetworkingEnabled(store.uid, true)) return false
        store.clear()
        return chainRestored
    }
}
