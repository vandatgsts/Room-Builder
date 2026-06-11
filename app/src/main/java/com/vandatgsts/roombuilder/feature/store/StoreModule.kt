package com.vandatgsts.roombuilder.feature.store

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val storeModule = module {
    viewModel { StoreViewModel(get(), get()) }
}
