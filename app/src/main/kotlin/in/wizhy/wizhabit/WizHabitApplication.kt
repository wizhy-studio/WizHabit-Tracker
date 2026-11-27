package `in`.wizhy.wizhabit

import android.app.Application
import `in`.wizhy.wizhabit.core.common.WizHabitAppContainer

class WizHabitApplication : Application() {
    lateinit var container: WizHabitAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = WizHabitAppContainer(this)
    }
}
