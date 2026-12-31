package com.lyang.savings.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lyang.savings.data.local.UserPreferences
import com.google.firebase.auth.FirebaseAuth
import com.lyang.savings.data.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserProfile(
    val name: String = "",
    val email: String = "",
    val avatarUri: String? = null,
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val preferenceManager: PreferenceManager
) : ViewModel() {
    
    private val auth = FirebaseAuth.getInstance()
    private val _userProfile = MutableStateFlow(
        UserProfile(
            name = userPreferences.getUserName(),
            avatarUri = userPreferences.getAvatarUri(),
            isLoggedIn = auth.currentUser != null
        )
    )
    val userProfile = _userProfile.asStateFlow()

    val themeMode = preferenceManager.themeMode.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "SYSTEM"
    )

    val fontFamily = preferenceManager.fontFamily.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "SPACE_GROTESK"
    )

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            preferenceManager.setThemeMode(mode)
        }
    }

    fun setFontFamily(font: String) {
        viewModelScope.launch {
            preferenceManager.setFontFamily(font)
        }
    }

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            if (user != null) {
                _userProfile.value = _userProfile.value.copy(
                    isLoggedIn = true,
                    email = user.email ?: "",
                    name = userPreferences.getUserName().ifEmpty { user.displayName ?: "Người dùng" }
                )
            } else {
                _userProfile.value = _userProfile.value.copy(isLoggedIn = false)
            }
        }
    }

    fun updateAvatar(uri: String?) {
        val savedUri = userPreferences.saveAvatarUri(uri)
        _userProfile.value = _userProfile.value.copy(avatarUri = savedUri)
    }

    fun updateName(name: String) {
        userPreferences.saveUserName(name)
        _userProfile.value = _userProfile.value.copy(name = name)
    }

    fun logout() {
        auth.signOut()
        _userProfile.value = _userProfile.value.copy(isLoggedIn = false)
    }
    
    fun login() {
        _userProfile.value = _userProfile.value.copy(isLoggedIn = true)
    }
}
