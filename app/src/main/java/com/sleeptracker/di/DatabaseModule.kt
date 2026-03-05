// =============================================================================
// di/DatabaseModule.kt
// Hilt: provides Room DB and DAO as singletons
// =============================================================================
package com.sleeptracker.di

import android.content.Context
import androidx.room.Room
import com.sleeptracker.data.db.SleepDao
import com.sleeptracker.data.db.SleepDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SleepDatabase =
        Room.databaseBuilder(
            context,
            SleepDatabase::class.java,
            SleepDatabase.DATABASE_NAME
        ).build()

    @Provides
    fun provideDao(db: SleepDatabase): SleepDao = db.sleepDao()
}
