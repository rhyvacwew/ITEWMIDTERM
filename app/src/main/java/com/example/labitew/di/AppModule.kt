package com.example.labitew.di

import android.content.Context
import androidx.room.Room
import com.example.labitew.data.local.AppDatabase
import com.example.labitew.data.local.ProductDao
import com.example.labitew.data.local.remote.FakeProductApiImpl
import com.example.labitew.data.local.remote.ProductApi
import com.example.labitew.data.local.repository.ProductRepository
import com.example.labitew.util.NetworkChecker
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "product_db"
        ).build()

    @Provides
    fun provideDao(db: AppDatabase): ProductDao =
        db.productDao()

    @Provides
    @Singleton
    fun provideApi(): ProductApi =
        FakeProductApiImpl()

    @Provides
    @Singleton
    fun provideNetworkChecker(@ApplicationContext context: Context): NetworkChecker =
        NetworkChecker(context)

    @Provides
    @Singleton
    fun provideRepository(
        dao: ProductDao,
        api: ProductApi,
        networkChecker: NetworkChecker
    ): ProductRepository =
        ProductRepository(dao, api, networkChecker)
}
