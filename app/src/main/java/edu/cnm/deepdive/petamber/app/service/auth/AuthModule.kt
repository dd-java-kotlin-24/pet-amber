package edu.cnm.deepdive.petamber.app.service.auth

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import edu.cnm.deepdive.petamber.app.service.session.SessionManager
import edu.cnm.deepdive.petamber.app.service.session.SessionManagerImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface AuthModule {

    @Binds
    @Singleton
    fun bindAuthRepository(implementation: GoogleAuthRepository): AuthRepository

    @Binds
    @Singleton
    fun bindTokenParser(implementation: GoogleTokenParser): TokenParser

    @Binds
    @Singleton
    fun bindSessionManager(implementation: SessionManagerImpl): SessionManager
}
