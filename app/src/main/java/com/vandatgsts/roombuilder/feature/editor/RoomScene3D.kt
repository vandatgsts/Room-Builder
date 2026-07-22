package com.vandatgsts.roombuilder.feature.editor

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.sceneview.Scene

/**
 * First 3D viewport for the editor. It deliberately owns only rendering; the
 * RoomScene remains the single source of truth and will be mapped to GLB nodes
 * in the next asset-integration step.
 */
@Composable
fun RoomScene3D(modifier: Modifier = Modifier) {
    Scene(modifier = modifier)
}
