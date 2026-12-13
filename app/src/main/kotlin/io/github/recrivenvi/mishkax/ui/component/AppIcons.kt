package io.github.recrivenvi.mishkax.ui.component

import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Backup
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.CloudFill
import top.yukonga.miuix.kmp.icon.symbol.CollapseList
import top.yukonga.miuix.kmp.icon.symbol.ControlCenter
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.ExpandList
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.Import
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.MoreCircle
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Pin
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Sort1
import top.yukonga.miuix.kmp.icon.symbol.Unpin
import top.yukonga.miuix.kmp.icon.symbol.Wifi73Bars
import top.yukonga.miuix.kmp.symbol.toImageVector

// 导航项和菜单要求 ImageVector，按需缓存固定字重的轮廓，避免重组时重复解析。
internal object AppIcons {
    val Add by lazy { MiuixIcons.Symbol.Add.toImageVector(defaultSize = 28.dp) }
    val Backup by lazy { MiuixIcons.Symbol.Backup.toImageVector(defaultSize = 28.dp) }
    val ChevronBackward by lazy { MiuixIcons.Symbol.ChevronBackward.toImageVector(defaultSize = 28.dp) }
    val ChevronForward by lazy { MiuixIcons.Symbol.ChevronForward.toImageVector(defaultSize = 28.dp) }
    val Close by lazy { MiuixIcons.Symbol.Close1.toImageVector(defaultSize = 28.dp) }
    val Cloud by lazy { MiuixIcons.Symbol.CloudFill.toImageVector(defaultSize = 28.dp) }
    val CollapseList by lazy { MiuixIcons.Symbol.CollapseList.toImageVector(defaultSize = 28.dp) }
    val ControlCenter by lazy { MiuixIcons.Symbol.ControlCenter.toImageVector(defaultSize = 28.dp) }
    val Delete by lazy { MiuixIcons.Symbol.Delete.toImageVector(defaultSize = 28.dp) }
    val ExpandList by lazy { MiuixIcons.Symbol.ExpandList.toImageVector(defaultSize = 28.dp) }
    val Home by lazy { MiuixIcons.Symbol.HomeScreen.toImageVector(defaultSize = 28.dp) }
    val Import by lazy { MiuixIcons.Symbol.Import.toImageVector(defaultSize = 28.dp) }
    val More by lazy { MiuixIcons.Symbol.More.toImageVector(defaultSize = 28.dp) }
    val MoreCircle by lazy { MiuixIcons.Symbol.MoreCircle.toImageVector(defaultSize = 28.dp) }
    val Ok by lazy { MiuixIcons.Symbol.Ok.toImageVector(defaultSize = 28.dp) }
    val Pin by lazy { MiuixIcons.Symbol.Pin.toImageVector(defaultSize = 28.dp) }
    val Refresh by lazy { MiuixIcons.Symbol.Refresh.toImageVector(defaultSize = 28.dp) }
    val Search by lazy { MiuixIcons.Symbol.Search.toImageVector(defaultSize = 28.dp) }
    val Settings by lazy { MiuixIcons.Symbol.Settings.toImageVector(defaultSize = 28.dp) }
    val Sort by lazy { MiuixIcons.Symbol.Sort1.toImageVector(defaultSize = 28.dp) }
    val Unpin by lazy { MiuixIcons.Symbol.Unpin.toImageVector(defaultSize = 28.dp) }
    val WiFi by lazy { MiuixIcons.Symbol.Wifi73Bars.toImageVector(defaultSize = 28.dp) }
}
