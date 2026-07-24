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
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.manager.MusicPlayer
import uz.kmax.pixora.data.manager.NetworkManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.data.manager.SignInManager
import uz.kmax.pixora.data.manager.SoundEffects
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule{

    @Provides
    @Singleton
    fun provideAdmobManager(@ApplicationContext context: Context) : AdmobManager = AdmobManager(context)

    @Provides
    @Singleton
    fun provideSharedPref(@ApplicationContext context: Context) : SharedPref = SharedPref(context)

    @Provides
    @Singleton
    fun provideFirebaseManager() : FirebaseManager = FirebaseManager()

    @Provides
    @Singleton
    fun provideYandexManager(@ApplicationContext context: Context) : YandexAdsManager = YandexAdsManager(context)

    @Provides
    @Singleton
    fun provideAdsManager(
        admobManager: AdmobManager,
        yandexAdsManager: YandexAdsManager,
        sharedPref: SharedPref
    ) : AdsManager = AdsManager(admobManager, yandexAdsManager, sharedPref)

    @Provides
    @Singleton
    fun provideMusicPlayer(@ApplicationContext context: Context, sharedPref: SharedPref): MusicPlayer = MusicPlayer(context, sharedPref)

    @Provides
    @Singleton
    fun provideSoundEffects(@ApplicationContext context: Context, sharedPref: SharedPref): SoundEffects = SoundEffects(context, sharedPref)

    @Provides
    @Singleton
    fun provideSignInManager(@ApplicationContext context: Context): SignInManager = SignInManager(context)

    @Provides
    @Singleton
    fun provideNetworkManager(@ApplicationContext context: Context): NetworkManager = NetworkManager(context)
}
