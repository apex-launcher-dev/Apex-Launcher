package com.movtery.zalithlauncher.viewmodel

import com.movtery.zalithlauncher.upgrade.RemoteData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherUpgradeTest {
    @Test
    fun `newer release bumps code above local and maps APK architectures`() {
        val release = GithubReleaseApi(
            tagName = "2.9.4",
            publishedAt = "2026-12-13T10:00:00Z",
            body = "## Updates:\n- Test update",
            assets = listOf(
                GithubReleaseApi.Asset("ApexLauncher-2.9.4-arm64-v8a.apk", "https://example.com/arm64.apk", 100L),
                GithubReleaseApi.Asset("ApexLauncher-2.9.4-armeabi-v7a.apk", "https://example.com/arm.apk", 90L),
                GithubReleaseApi.Asset("ApexLauncher-2.9.4-x86_64.apk", "https://example.com/x64.apk", 110L),
                GithubReleaseApi.Asset("ApexLauncher-2.9.4-x86.apk", "https://example.com/x86.apk", 95L),
                GithubReleaseApi.Asset("ApexLauncher-2.9.4.apk", "https://example.com/all.apk", 200L),
                GithubReleaseApi.Asset("ZalithLauncher-mapping-2.9.4-arm64-v8a.txt", "https://example.com/map.txt", 50L),
            )
        )

        val remote = release.toRemoteData(currentVersionName = "2.9.3", currentVersionCode = 200053)
        assertEquals(200054, remote.code)
        assertEquals("2.9.4", remote.version)
        assertEquals(5, remote.files.size)
        assertEquals(RemoteData.RemoteFile.Arch.ARM64, remote.files[0].arch)
        assertEquals(RemoteData.RemoteFile.Arch.ARM, remote.files[1].arch)
        assertEquals(RemoteData.RemoteFile.Arch.X86_64, remote.files[2].arch)
        assertEquals(RemoteData.RemoteFile.Arch.X86, remote.files[3].arch)
        assertEquals(RemoteData.RemoteFile.Arch.ALL, remote.files[4].arch)
    }

    @Test
    fun `same version or runtimes tag does not trigger upgrade`() {
        val same = GithubReleaseApi(tagName = "2.9.3")
        assertEquals(200053, same.toRemoteData("2.9.3", 200053).code)

        val runtimes = GithubReleaseApi(tagName = "runtimes-v1")
        assertEquals(200053, runtimes.toRemoteData("2.9.3", 200053).code)

        assertTrue(isNewerReleaseVersion("v2.10.0", "2.9.3"))
        assertFalse(isNewerReleaseVersion("2.9.3", "2.9.3"))
        assertFalse(isNewerReleaseVersion("2.9.2", "2.9.3"))
    }
}
