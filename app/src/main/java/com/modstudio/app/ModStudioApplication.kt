package com.modstudio.app

import android.app.Application
import com.modstudio.app.data.StudioRepository

class ModStudioApplication : Application() {

    val repository: StudioRepository by lazy { StudioRepository(this) }
}
