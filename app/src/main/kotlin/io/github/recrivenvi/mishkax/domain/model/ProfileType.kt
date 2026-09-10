package io.github.recrivenvi.mishkax.domain.model

import kotlinx.serialization.Serializable

/** 版本间会共用数据库和备份。保留原始类型名，避免更新订阅时套用错误的下载方式。 */
@Serializable
@JvmInline
value class ProfileType(val name: String) {
    val isSupported: Boolean get() = this == File || isRemote || this == External
    val isRemote: Boolean get() = this == Url || this == Ninja

    fun effectiveUserAgent(value: String): String =
        if (this == Ninja) NINJA_USER_AGENT else value.trim()

    companion object {
        val File = ProfileType("File")
        val Url = ProfileType("Url")
        val External = ProfileType("External")
        val Ninja = ProfileType("Ninja")
        const val NINJA_USER_AGENT = "clash-ninja/v2.4.0"
    }
}
