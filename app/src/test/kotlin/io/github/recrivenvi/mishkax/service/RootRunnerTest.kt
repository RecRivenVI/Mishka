package io.github.recrivenvi.mishkax.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RootRunnerTest {
    @Test
    fun runnerMustUseOurAndroidUserAndRuntimeDirectory() {
        val dir = "/data/user/0/io.github.recrivenvi.mishkax/files/mihomo/runtime"
        val pattern = Regex(RootHelper.runnerPattern(dir))
        val command = "/data/app/old-apk/lib/arm64/libmihomo_runner.so -d $dir/abc -f config.yaml"
        assertTrue(pattern.containsMatchIn(command))
        assertTrue(pattern.containsMatchIn(command.replace("old-apk", "new-apk")))
        assertFalse(pattern.containsMatchIn(command.replace("/0/", "/10/")))
        assertFalse(pattern.containsMatchIn(command.replace("io.github.recrivenvi.mishkax", "top.yukonga.mishka")))
        assertFalse(pattern.containsMatchIn(command.replace("mishkax", "mishkax.debug")))
        assertFalse(pattern.containsMatchIn(command.replace("runtime", "imported")))
        assertFalse(pattern.containsMatchIn("sh -c $command"))
    }
}
