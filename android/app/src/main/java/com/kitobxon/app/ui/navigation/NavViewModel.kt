package com.kitobxon.app.ui.navigation

import androidx.lifecycle.ViewModel
import com.kitobxon.app.util.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NavViewModel @Inject constructor(val tokenManager: TokenManager) : ViewModel()
