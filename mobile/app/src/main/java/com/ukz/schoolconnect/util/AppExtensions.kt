package com.ukz.schoolconnect.util

import androidx.activity.ComponentActivity
import androidx.fragment.app.Fragment
import com.ukz.schoolconnect.SchoolConnectApp
import com.ukz.schoolconnect.data.local.SessionManager
import com.ukz.schoolconnect.data.repository.SchoolRepository

fun ComponentActivity.appRepository(): SchoolRepository =
    (application as SchoolConnectApp).repository

fun ComponentActivity.appSession(): SessionManager =
    (application as SchoolConnectApp).sessionManager

fun ComponentActivity.viewModelFactory(): ViewModelFactory =
    ViewModelFactory(appRepository())

fun Fragment.appRepository(): SchoolRepository =
    (requireActivity().application as SchoolConnectApp).repository

fun Fragment.appSession(): SessionManager =
    (requireActivity().application as SchoolConnectApp).sessionManager

fun Fragment.viewModelFactory(): ViewModelFactory =
    ViewModelFactory(appRepository())
