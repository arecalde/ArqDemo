package com.example.practice.di

import com.example.practice.data.repository.CurrencyRepository
import com.example.practice.data.network.DolarApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.dolarapp.dev/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideDolarApi(retrofit: Retrofit): DolarApi {
        return retrofit.create(DolarApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCurrencyRepository(api: DolarApi): CurrencyRepository {
        return CurrencyRepository(api)
    }
}