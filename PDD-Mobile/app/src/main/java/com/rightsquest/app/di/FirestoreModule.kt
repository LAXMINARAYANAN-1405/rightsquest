package com.rightsquest.app.di

import com.rightsquest.app.data.remote.firestore.FirestoreDataSourceImpl
import com.rightsquest.app.data.remote.firestore.IFirestoreDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FirestoreModule {

    @Binds
    @Singleton
    abstract fun bindFirestoreDataSource(
        impl: FirestoreDataSourceImpl
    ): IFirestoreDataSource
}
