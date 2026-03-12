package com.example.practice // This MUST match the 'namespace' in build.gradle

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MainApplication : Application()