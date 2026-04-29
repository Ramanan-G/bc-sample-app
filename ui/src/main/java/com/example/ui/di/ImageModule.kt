package com.example.ui.di

import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.util.DebugLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ImageModule {
    @Provides
    @Singleton
    fun provideImageLoader(@ApplicationContext context: Context): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory())
            }
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .logger(DebugLogger())
            .build()
    }

    @Module
    @InstallIn(SingletonComponent::class)
    object ImageModule {

        @Provides
        @Singleton
        fun provideImageLoaderFactory(
            @ApplicationContext context: Context
        ): SingletonImageLoader.Factory {
            return SingletonImageLoader.Factory {
                ImageLoader.Builder(context)
                    // --- THIS IS THE BLOCK ---
                    .components {
                        // This enables URL support via OkHttp
                        add(OkHttpNetworkFetcherFactory())
                    }
                    // --------------------------
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .logger(DebugLogger())
                    .build()
            }
        }
    }
}