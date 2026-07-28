package com.vandatgsts.roombuilder.core.model

object RoomWorld {
    const val LEGACY_WIDTH_UNITS = 1000f
    const val LEGACY_HEIGHT_UNITS = 1600f
    const val DEFAULT_WIDTH_METERS = 6f
    const val DEFAULT_DEPTH_METERS = 9.6f

    const val EXPORT_WIDTH_PIXELS = 1000f
    const val EXPORT_HEIGHT_PIXELS = 1600f

    const val MIN_X_METERS = -DEFAULT_WIDTH_METERS / 2f
    const val MAX_X_METERS = DEFAULT_WIDTH_METERS / 2f
    const val MIN_Z_METERS = -DEFAULT_DEPTH_METERS / 2f
    const val MAX_Z_METERS = DEFAULT_DEPTH_METERS / 2f
}
