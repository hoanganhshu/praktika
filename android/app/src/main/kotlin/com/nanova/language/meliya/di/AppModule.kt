package com.nanova.language.meliya.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.nanova.language.meliya.data.remote.PraktikaApiService
import com.nanova.language.meliya.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton
import com.google.gson.Gson
import com.google.firebase.auth.FirebaseAuth
import com.nanova.language.meliya.data.repository.FirebaseAuthRepository
import com.nanova.language.meliya.domain.repository.AuthRepository

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides @Singleton
    fun provideAuthRepository(repository: FirebaseAuthRepository): AuthRepository = repository

    @Provides @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create {
        context.preferencesDataStoreFile("user_preferences")
    }

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.MELIYA_BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    fun providePraktikaApiService(retrofit: Retrofit): PraktikaApiService =
        retrofit.create(PraktikaApiService::class.java)
}
