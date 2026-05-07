package com.example.gigya_trial

import android.app.Application
import com.gigya.android.sdk.Gigya


class MyApp : Application() {

    override fun onCreate() {
        super.onCreate()

        Gigya.setApplication(this)

        Gigya.getInstance(MyAccount::class.java).init(
            "4_90z3_G0D9FYHO9XFqaH4Gw",
            "eu1.gigya.com"
        )

        //hm
//        Gigya.getInstance(MyAccount::class.java).init(
//            "4_tZ5PWvixAQ30nccaGbId5Q",
//            "eu1.gigya.com"
//        )
    }
}
