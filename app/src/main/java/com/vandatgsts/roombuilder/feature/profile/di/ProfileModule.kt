package com.vandatgsts.roombuilder.feature.profile.di

import com.vandatgsts.roombuilder.feature.profile.ui.*
import com.vandatgsts.roombuilder.feature.profile.viewmodel.*

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val profileModule = module {
    viewModel { ProfileViewModel(get(), get()) }
}
