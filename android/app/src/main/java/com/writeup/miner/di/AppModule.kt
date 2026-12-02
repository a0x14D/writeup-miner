package com.writeup.miner.di

import android.app.Application
import androidx.room.Room
import com.writeup.miner.data.local.WriteupDatabase
import com.writeup.miner.data.local.dao.ArticleDao
import com.writeup.miner.data.remote.RssFetcher
import com.writeup.miner.data.repository.ArticleRepositoryImpl
import com.writeup.miner.domain.repository.ArticleRepository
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
    fun provideWriteupDatabase(app: Application): WriteupDatabase {
        return Room.databaseBuilder(
            app,
            WriteupDatabase::class.java,
            WriteupDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideArticleDao(database: WriteupDatabase): ArticleDao {
        return database.articleDao()
    }

    @Provides
    @Singleton
    fun provideArticleRepository(
        articleDao: ArticleDao,
        rssFetcher: RssFetcher
    ): ArticleRepository {
        return ArticleRepositoryImpl(articleDao, rssFetcher)
    }
}
