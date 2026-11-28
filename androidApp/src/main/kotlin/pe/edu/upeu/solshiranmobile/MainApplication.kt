package pe.edu.upeu.solshiranmobile

import android.app.Application
import pe.edu.upeu.solshiranmobile.di.initKoin
import pe.edu.upeu.solshiranmobile.di.platformModuleAndroid

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(platformModuleAndroid(this, BuildConfig.API_URL))
    }
}
