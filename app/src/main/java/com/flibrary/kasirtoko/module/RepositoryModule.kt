package com.flibrary.kasirtoko.module

import com.flibrary.kasirtoko.repository.history.HistoryRepository
import com.flibrary.kasirtoko.repository.history.HistoryRepositoryImpl
import com.flibrary.kasirtoko.repository.menu.MenuRepository
import com.flibrary.kasirtoko.repository.menu.MenuRepositoryImpl
import com.flibrary.kasirtoko.repository.setting.SettingRepository
import com.flibrary.kasirtoko.repository.setting.SettingRepositoryImpl
import com.flibrary.kasirtoko.repository.transaction.TransactionRepository
import com.flibrary.kasirtoko.repository.transaction.TransactionRepositoryImpl
import com.flibrary.kasirtoko.repository.user.UserRepository
import com.flibrary.kasirtoko.repository.user.UserRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Created by fajar on 16/09/2026.
 * Email: fajar.prasetyo@jatis.com
 * Company: Jatis Solusindo
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindMenuRepository(
        menuRepositoryImpl: MenuRepositoryImpl
    ): MenuRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        transactionRepositoryImpl: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(
        historyRepositoryImpl: HistoryRepositoryImpl
    ): HistoryRepository

    @Binds
    @Singleton
    abstract fun bindSettingRepository(
        settingRepositoryImpl: SettingRepositoryImpl
    ): SettingRepository

}