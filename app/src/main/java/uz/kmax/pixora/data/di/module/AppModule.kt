package uz.kmax.pixora.data.di.module

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import uz.kmax.pixora.data.ads.AdmobManager
import uz.kmax.pixora.data.ads.AdsManager
import uz.kmax.pixora.data.ads.YandexAdsManager
import uz.kmax.pixora.data.manager.MusicPlayer
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.data.manager.SoundEffects
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule{

    @Provides
    @Singleton
    fun provideAdmobManager(@ApplicationContext context: Context) : AdmobManager {
        return AdmobManager(context)
    }

    @Provides
    @Singleton
    fun provideSharedPref(@ApplicationContext context: Context) : SharedPref {
        return SharedPref(context)
    }

    @Provides
    @Singleton
    fun provideYandexManager(@ApplicationContext context: Context) : YandexAdsManager {
        return YandexAdsManager(context)
    }

    @Provides
    @Singleton
    fun provideAdsManager(
        admobManager: AdmobManager,
        yandexAdsManager: YandexAdsManager
    ) : AdsManager {
        return AdsManager(admobManager,yandexAdsManager)
    }

    @Provides
    @Singleton
    fun provideMusicPlayer(@ApplicationContext context: Context): MusicPlayer = MusicPlayer(context)

    @Provides
    @Singleton
    fun provideSoundEffects(@ApplicationContext context: android.content.Context): SoundEffects {
        return SoundEffects(context)
    }
}