package io.github.recrivenvi.mishkax.domain.model

import kotlinx.serialization.Serializable

/** 版本间会共用数据库和备份。保留原始类型名，避免更新订阅时套用错误的下载方式。 */
@Serializable
@JvmInline
value class ProfileType(val name: String) {
    val isSupported: Boolean get() = this == File || this == Url || this == External

    companion object {
        val File = ProfileType("File")
        val Url = ProfileType("Url")
        val External = ProfileType("External")
    }
}
