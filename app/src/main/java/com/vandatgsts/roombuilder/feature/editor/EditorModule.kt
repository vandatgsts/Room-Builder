package com.vandatgsts.roombuilder.feature.editor

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val editorModule = module {
    viewModel { EditorViewModel(get(), get(), get()) }
}
