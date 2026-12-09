package com.rodertech.businessscan.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        private val REMEMBER_ME = booleanPreferencesKey("remember_me")
        private val USER_EMAIL = stringPreferencesKey("user_email")
        private val IS_PREMIUM = booleanPreferencesKey("is_premium")
        private val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
    }

    // Flow para observar o estado do checkbox "Lembrar-me"
    val rememberMeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[REMEMBER_ME] ?: false
    }

    // Flow para observar o status Premium em tempo real
    val isPremiumFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[IS_PREMIUM] ?: false
    }

    // Flow para observar se o usuário já concluiu ou pulou o tour guiado
    val hasSeenOnboardingFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[HAS_SEEN_ONBOARDING] ?: false
    }

    // Salva ou remove o e-mail dependendo da escolha do usuário
    suspend fun saveUserSession(remember: Boolean, email: String) {
        context.dataStore.edit { prefs ->
            prefs[REMEMBER_ME] = remember
            if (remember) {
                prefs[USER_EMAIL] = email
            } else {
                prefs.remove(USER_EMAIL)
            }
        }
    }

    // Salva ou atualiza o status de assinante Pro do usuário
    suspend fun setPremiumStatus(isPremium: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[IS_PREMIUM] = isPremium
        }
    }

    // Marca o tour guiado como concluído ou pendente
    suspend fun setOnboardingSeen(seen: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[HAS_SEEN_ONBOARDING] = seen
        }
    }

    // Limpa apenas os dados de login na saída, preservando o cache de assinatura e onboarding
    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(REMEMBER_ME)
            prefs.remove(USER_EMAIL)
        }
    }
}