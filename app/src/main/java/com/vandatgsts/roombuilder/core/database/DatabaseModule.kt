package com.vandatgsts.roombuilder.core.database

import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "room_builder_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    single {
        get<AppDatabase>().roomDao()
    }

    single<SceneRepository> {
        SceneRepositoryImpl(get(), get())
    }

    single {
        UserDataManager(androidContext())
    }
}
