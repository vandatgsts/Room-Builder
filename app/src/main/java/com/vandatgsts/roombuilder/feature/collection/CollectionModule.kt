package com.vandatgsts.roombuilder.feature.collection

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val collectionModule = module {
    viewModel { CollectionViewModel(get(), get()) }
}
