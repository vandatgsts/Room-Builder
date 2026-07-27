package com.vandatgsts.roombuilder.feature.editor.state

import com.vandatgsts.roombuilder.feature.editor.domain.*
import com.vandatgsts.roombuilder.feature.editor.ui.*
import com.vandatgsts.roombuilder.feature.editor.viewmodel.*

enum class InteractionMode {
    IDLE,
    PLACING_ITEM,
    SELECTING_ITEM,
    MOVING_ITEM,
    REPLACING_ITEM,
    PREVIEW_TEMPLATE
}
