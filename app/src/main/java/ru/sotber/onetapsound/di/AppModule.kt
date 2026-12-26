package ru.sotber.onetapsound.di

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import ru.sotber.onetapsound.data.preferences.SoundProfileRepositoryImpl
import ru.sotber.onetapsound.data.system.AndroidSystemPermissionChecker
import ru.sotber.onetapsound.data.system.AndroidSystemSettingsGateway
import ru.sotber.onetapsound.domain.repository.SoundProfileRepository
import ru.sotber.onetapsound.domain.repository.SystemPermissionChecker
import ru.sotber.onetapsound.domain.repository.SystemSettingsGateway

private const val DATA_STORE_NAME = "one_tap_sound_prefs"

private val Context.oneTapSoundDataStore: DataStore<Preferences> by preferencesDataStore(
    name = DATA_STORE_NAME,
)

data class CoroutineDispatchers(
    val io: CoroutineDispatcher = Dispatchers.IO,
    val default: CoroutineDispatcher = Dispatchers.Default,
    val main: CoroutineDispatcher = Dispatchers.Main,
)

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindingsModule {

    @Binds
    @Singleton
    abstract fun bindSoundProfileRepository(
        impl: SoundProfileRepositoryImpl,
    ): SoundProfileRepository

    @Binds
    @Singleton
    abstract fun bindSystemSettingsGateway(
        impl: AndroidSystemSettingsGateway,
    ): SystemSettingsGateway

    @Binds
    @Singleton
    abstract fun bindSystemPermissionChecker(
        impl: AndroidSystemPermissionChecker,
    ): SystemPermissionChecker
}

@Module
@InstallIn(SingletonComponent::class)
object AppProvidesModule {

    @Provides
    @Singleton
    fun provideDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.oneTapSoundDataStore

    @Provides
    @Singleton
    fun provideAudioManager(
        @ApplicationContext context: Context,
    ): AudioManager = context.getSystemService(AudioManager::class.java)

    @Provides
    @Singleton
    fun provideNotificationManager(
        @ApplicationContext context: Context,
    ): NotificationManager = context.getSystemService(NotificationManager::class.java)

    @Provides
    @Singleton
    fun provideClockMs(): () -> Long = SystemClock::elapsedRealtime

    @Provides
    @Singleton
    fun provideCoroutineDispatchers(): CoroutineDispatchers = CoroutineDispatchers()
}
