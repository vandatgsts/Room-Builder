package com.vandatgsts.roombuilder.core.export

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val exportModule = module {
    single { SceneExporter(androidContext()) }
}
