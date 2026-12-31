package com.lyang.savings.di

import android.app.Application
import androidx.room.Room
import com.lyang.savings.data.local.SavingsDatabase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSavingsDatabase(app: Application): SavingsDatabase {
        return Room.databaseBuilder(
            app,
            SavingsDatabase::class.java,
            SavingsDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideBankDao(db: SavingsDatabase) = db.bankDao

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    
    @Provides
    @Singleton
    fun provideVietQrApi(): com.lyang.savings.data.remote.VietQrApi {
        return retrofit2.Retrofit.Builder()
            .baseUrl(com.lyang.savings.data.remote.VietQrApi.BASE_URL)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
            .create(com.lyang.savings.data.remote.VietQrApi::class.java)
    }
}
