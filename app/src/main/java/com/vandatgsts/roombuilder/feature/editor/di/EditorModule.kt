package com.vandatgsts.roombuilder.feature.editor.di

import com.vandatgsts.roombuilder.feature.editor.domain.*
import com.vandatgsts.roombuilder.feature.editor.state.*
import com.vandatgsts.roombuilder.feature.editor.ui.*
import com.vandatgsts.roombuilder.feature.editor.viewmodel.*

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val editorModule = module {
    viewModel { EditorViewModel(get(), get(), get()) }
}
