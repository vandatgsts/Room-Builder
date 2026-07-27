package com.vandatgsts.roombuilder.feature.home.di

import com.vandatgsts.roombuilder.feature.home.state.*
import com.vandatgsts.roombuilder.feature.home.ui.*
import com.vandatgsts.roombuilder.feature.home.viewmodel.*

import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

val homeModule = module {
    viewModelOf(::HomeViewModel)
}
