package com.vandatgsts.roombuilder.feature.store.di

import com.vandatgsts.roombuilder.feature.store.ui.*
import com.vandatgsts.roombuilder.feature.store.viewmodel.*

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val storeModule = module {
    viewModel { StoreViewModel(get(), get()) }
}
