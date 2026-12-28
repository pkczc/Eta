package io.github.pkczc.eta.agent.runtime

import io.github.pkczc.eta.BuildConfig
import io.github.pkczc.eta.agent.accessibility.PackageWindowVisibility
import io.github.pkczc.eta.core.AgentLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger
import io.github.pkczc.eta.agent.runtime.ipc.AgentRuntimeWire

class EntrySurfaceGuardTest {
    @Test
    fun breenoGuardKeepsExclusionUntilTheFirstScreenshotConsumesIt() {
        val guard = EntrySurfaceGuard.from(
            handoff = handoff(source = "breeno", dismiss = true),
            logger = NoOpLogger,
        )

        assertNotNull(guard)
        assertEquals("com.heytap.speechassist", guard?.targetPackageName)
        assertEquals(setOf("com.heytap.speechassist"), guard?.consumeScreenshotExcludedPackages())
        assertTrue(guard?.consumeScreenshotExcludedPackages().orEmpty().isEmpty())
    }

    @Test
    fun xiaoAiGuardUsesOnlyTheXiaoAiPackage() {
        val guard = EntrySurfaceGuard.from(
            handoff = handoff(source = "xiaoai", dismiss = true),
            logger = NoOpLogger,
        )

        assertNotNull(guard)
        assertEquals("com.miui.voiceassist", guard?.targetPackageName)
        assertEquals(setOf("com.miui.voiceassist"), guard?.consumeScreenshotExcludedPackages())
    }

    @Test
    fun disabledHandoffDoesNotCreateGuard() {
        val guard = EntrySurfaceGuard.from(
            handoff = handoff(source = AgentRuntimeWire.ETA_VOICE_HANDOFF_SOURCE, dismiss = false),
            logger = NoOpLogger,
        )

        assertNull(guard)
    }

    @Test
    fun etaVoiceGuardExcludesEtaUntilTheVoiceWindowIsDismissed() {
        val dismissCalls = AtomicInteger()
        val guard = EntrySurfaceGuard.from(
            handoff = handoff(
                source = AgentRuntimeWire.ETA_VOICE_HANDOFF_SOURCE,
                dismiss = true,
            ),
            logger = NoOpLogger,
            etaVoiceSurfaceDismissal = {
                dismissCalls.incrementAndGet()
                true
            },
        )

        assertNotNull(guard)
        assertEquals(BuildConfig.APPLICATION_ID, guard?.targetPackageName)
        assertTrue(guard?.dismissOnce() == true)
        assertTrue(guard?.dismissOnce() == true)
        assertEquals(1, dismissCalls.get())
        assertEquals(setOf(BuildConfig.APPLICATION_ID), guard?.consumeScreenshotExcludedPackages())
    }

    @Test
    fun etaVoiceOwnedDismissalCanRetryWithoutSendingBackToTheUnderlyingApp() {
        val dismissCalls = AtomicInteger()
        val guard = EntrySurfaceGuard.from(
            handoff = handoff(
                source = AgentRuntimeWire.ETA_VOICE_HANDOFF_SOURCE,
                dismiss = true,
            ),
            logger = NoOpLogger,
            etaVoiceSurfaceDismissal = {
                dismissCalls.incrementAndGet() >= 2
            },
        )

        assertFalse(guard?.dismissOnce() == true)
        assertTrue(guard?.dismissOnce() == true)
        assertEquals(2, dismissCalls.get())
    }

    @Test
    fun unknownEntryStillCreatesDismissGuardWithoutGuessingAPackage() {
        val guard = EntrySurfaceGuard.from(
            handoff = handoff(source = "future_entry", dismiss = true),
            logger = NoOpLogger,
        )

        assertNotNull(guard)
        assertNull(guard?.targetPackageName)
        assertTrue(guard?.consumeScreenshotExcludedPackages().orEmpty().isEmpty())
    }

    @Test
    fun knownEntryAlreadyGoneMustNotSendBackIntoUnderlyingApp() {
        assertEquals(
            EntrySurfaceDismissPolicy.Decision.ALREADY_GONE,
            EntrySurfaceDismissPolicy.decide(
                targetPackageName = "io.github.pkczc.eta",
                visibility = PackageWindowVisibility.GONE,
            ),
        )
        assertEquals(
            EntrySurfaceDismissPolicy.Decision.SEND_BACK,
            EntrySurfaceDismissPolicy.decide(
                targetPackageName = "io.github.pkczc.eta",
                visibility = PackageWindowVisibility.VISIBLE,
            ),
        )
        assertEquals(
            EntrySurfaceDismissPolicy.Decision.SEND_BACK,
            EntrySurfaceDismissPolicy.decide(
                targetPackageName = null,
                visibility = null,
            ),
        )
    }

    @Test
    fun unknownVisibilityDefersWithoutClearingScreenshotExclusion() {
        assertEquals(
            EntrySurfaceDismissPolicy.Decision.DEFER,
            EntrySurfaceDismissPolicy.decide(
                targetPackageName = "io.github.pkczc.eta",
                visibility = PackageWindowVisibility.UNKNOWN,
            ),
        )
    }

    private fun handoff(source: String, dismiss: Boolean) =
        AgentRuntimeWire.EntryHandoff(
            id = "run-1",
            source = source,
            payload = "{}",
            dismissEntrySurfaceOnForegroundOperation = dismiss,
        )

    private object NoOpLogger : AgentLogger {
        override fun debug(message: () -> String) = Unit
        override fun info(message: String) = Unit
        override fun warn(message: String) = Unit
        override fun error(message: String, throwable: Throwable?) = Unit
    }
}
