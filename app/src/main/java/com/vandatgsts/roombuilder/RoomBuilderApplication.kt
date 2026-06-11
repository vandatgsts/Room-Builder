package com.vandatgsts.roombuilder

import android.app.Application
import com.vandatgsts.roombuilder.core.asset.assetModule
import com.vandatgsts.roombuilder.core.database.databaseModule
import com.vandatgsts.roombuilder.core.export.exportModule
import com.vandatgsts.roombuilder.feature.collection.collectionModule
import com.vandatgsts.roombuilder.feature.editor.editorModule
import com.vandatgsts.roombuilder.feature.home.homeModule
import com.vandatgsts.roombuilder.feature.profile.profileModule
import com.vandatgsts.roombuilder.feature.store.storeModule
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
