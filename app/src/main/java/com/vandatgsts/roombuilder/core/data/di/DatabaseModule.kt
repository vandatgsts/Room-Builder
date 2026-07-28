package com.vandatgsts.roombuilder.core.data.di

import com.vandatgsts.roombuilder.core.data.local.AppDatabase
import com.vandatgsts.roombuilder.core.data.local.UserDataManager
import com.vandatgsts.roombuilder.core.data.repository.SceneRepository
import com.vandatgsts.roombuilder.core.data.repository.SceneRepositoryImpl

import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "room_builder_db"
        )
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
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

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE decor_items ADD COLUMN modelPath TEXT")
        db.execSQL("ALTER TABLE decor_items ADD COLUMN modelSizeMeters REAL")
        db.execSQL(
            "ALTER TABLE decor_items ADD COLUMN modelElevationMeters REAL NOT NULL DEFAULT 0"
        )
    }
}

private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE decor_items ADD COLUMN modelRotationOffsetDegrees REAL NOT NULL DEFAULT 0"
        )
    }
}

private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "UPDATE placed_items SET x = ((x / 1000.0) - 0.5) * 6.0, y = ((y / 1600.0) - 0.5) * 9.6"
        )
    }
}
