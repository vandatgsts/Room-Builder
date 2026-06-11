package com.vandatgsts.roombuilder.core.asset

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val assetModule = module {
    single { AssetCatalogLoader(androidContext()) }
}
