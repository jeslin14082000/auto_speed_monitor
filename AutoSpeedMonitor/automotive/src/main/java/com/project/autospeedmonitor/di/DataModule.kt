package com.project.autospeedmonitor.di

import android.content.Context
import com.project.autospeedmonitor.data.car_api.GetCarData
import com.project.autospeedmonitor.data.car_api.GetCarDataImpl
import com.project.autospeedmonitor.data.repository.GetCarSpeedDataRepositoryImpl
import com.project.autospeedmonitor.domain.repository.GetCarSpeedDataRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideGetCarDataApi(
        @ApplicationContext context: Context
    ): GetCarData{
        return GetCarDataImpl(context)
    }

    @Provides
    @Singleton
    fun provideGetCarSpeedDataRepository(api: GetCarData): GetCarSpeedDataRepository{
        return GetCarSpeedDataRepositoryImpl(api)
    }

}