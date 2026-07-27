package com.vandatgsts.roombuilder

import android.app.Application
import com.vandatgsts.roombuilder.core.asset.assetModule
import com.vandatgsts.roombuilder.core.data.di.databaseModule
import com.vandatgsts.roombuilder.core.export.exportModule
import com.vandatgsts.roombuilder.feature.collection.di.collectionModule
import com.vandatgsts.roombuilder.feature.editor.di.editorModule
import com.vandatgsts.roombuilder.feature.home.di.homeModule
import com.vandatgsts.roombuilder.feature.profile.di.profileModule
import com.vandatgsts.roombuilder.feature.store.di.storeModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class RoomBuilderApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidLogger()
            androidContext(this@RoomBuilderApplication)
            modules(
                databaseModule,
                editorModule,
                assetModule,
                homeModule,
                exportModule,
                collectionModule,
                storeModule,
                profileModule
            )
        }
    }
}
