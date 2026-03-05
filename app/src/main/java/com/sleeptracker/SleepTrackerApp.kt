// SleepTrackerApp.kt
package com.sleeptracker

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class — must be declared in AndroidManifest.xml via android:name.
 * The @HiltAndroidApp annotation triggers Hilt's code generation and creates
 * the application-level dependency container that all @AndroidEntryPoint
 * components (Activities, Fragments, etc.) attach to.
 */
@HiltAndroidApp
class SleepTrackerApp : Application()