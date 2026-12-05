package com.diamond.core.data.di

import android.content.Context
import androidx.room.Room
import com.diamond.core.data.db.DiamondDatabase
import com.diamond.core.data.db.NotificationDao
import com.diamond.core.data.prefs.SettingsStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): DiamondDatabase =
        Room.databaseBuilder(ctx, DiamondDatabase::class.java, "diamond.db").build()

    @Provides
    fun provideNotificationDao(db: DiamondDatabase): NotificationDao = db.notificationDao()

    @Provides @Singleton
    fun provideSettingsStore(@ApplicationContext ctx: Context): SettingsStore = SettingsStore(ctx)
}