package io.github.pkczc.eta.ui.app

import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Density
import io.github.pkczc.eta.data.model.AppearanceSettings
import io.github.pkczc.eta.ui.components.TopLayerState
import top.yukonga.miuix.kmp.blur.Backdrop

internal val LocalAppearanceSettings = compositionLocalOf { AppearanceSettings() }
internal val LocalResolvedDarkMode = compositionLocalOf { false }
internal val LocalPlatformDensity = compositionLocalOf<Density?> { null }
internal val LocalHorizontalCutoutSides = compositionLocalOf { WindowInsetsSides.Horizontal }
internal val LocalShowTopBarBackButton = compositionLocalOf { true }
internal val LocalGlassSceneBackdrop = staticCompositionLocalOf<Backdrop?> { null }
internal val LocalGlassPageBackdrop = staticCompositionLocalOf<Backdrop?> { null }
internal val LocalTopLayer = staticCompositionLocalOf<TopLayerState?> { null }
