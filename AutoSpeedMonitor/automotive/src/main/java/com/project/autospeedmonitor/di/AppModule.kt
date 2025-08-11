package com.project.autospeedmonitor.di
import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.project.autospeedmonitor.data.local.RentalConfigLocalDataSource
import com.project.autospeedmonitor.data.notification.AppNotificationManagerImpl
import com.project.autospeedmonitor.data.notification.AwsNotificationSenderImpl
import com.project.autospeedmonitor.data.notification.FirebaseNotificationSenderImpl
import com.project.autospeedmonitor.data.notification.RentalCompanyNotificationSenderFactory
import com.project.autospeedmonitor.data.repository.RentalConfigRepositoryImpl
import com.project.autospeedmonitor.domain.manager.AppNotificationManager
import com.project.autospeedmonitor.domain.repository.RentalConfigRepository
import com.project.autospeedmonitor.domain.use_case.check_for_alert.CheckForAlertsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideNotificationManager(
        @ApplicationContext context: Context
    ): AppNotificationManager {
        return AppNotificationManagerImpl(context)
    }

    @Singleton
    @Provides
    fun provideCheckForAlertsUseCase(
        userNotificationManager: AppNotificationManager,
        rentalConfigRepository: RentalConfigRepository,
        senderFactory: RentalCompanyNotificationSenderFactory
    ): CheckForAlertsUseCase {
        return CheckForAlertsUseCase(
            notificationManager = userNotificationManager,
            rentalConfigRepository = rentalConfigRepository,
            senderFactory = senderFactory
        )
    }

    @Singleton
    @Provides
    fun provideGson(): Gson {
        return GsonBuilder().setPrettyPrinting().create()
    }

    @Singleton
    @Provides
    fun provideRentalConfigLocalDataSource(
        @ApplicationContext context: Context,
        gson: Gson
    ): RentalConfigLocalDataSource {
        return RentalConfigLocalDataSource(context, gson)
    }

    @Singleton
    @Provides
    fun provideRentalConfigRepository(
        localDataSource: RentalConfigLocalDataSource
    ): RentalConfigRepository {
        return RentalConfigRepositoryImpl(localDataSource)
    }


    @Singleton
    @Provides
    fun provideFirebaseNotificationSender(): FirebaseNotificationSenderImpl {
        return FirebaseNotificationSenderImpl()
    }


    @Singleton
    @Provides
    fun provideAwsNotificationSender(): AwsNotificationSenderImpl {
        return AwsNotificationSenderImpl()
    }

    @Singleton
    @Provides
    fun provideRentalCompanyNotificationSenderFactory(
        firebaseSender: FirebaseNotificationSenderImpl,
        awsSender: AwsNotificationSenderImpl
    ): RentalCompanyNotificationSenderFactory {
        return RentalCompanyNotificationSenderFactory(firebaseSender, awsSender)
    }
}

