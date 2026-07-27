package com.vandatgsts.roombuilder.feature.collection.di

import com.vandatgsts.roombuilder.feature.collection.ui.*
import com.vandatgsts.roombuilder.feature.collection.viewmodel.*

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val collectionModule = module {
    viewModel { CollectionViewModel(get(), get()) }
}
