package com.flibrary.kasirtoko.ui.splashscreen

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.ui.MainActivity
import com.flibrary.kasirtoko.ui.login.LoginActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Created by fajar on 17/09/2026.
 * Email: fajar.prasetyo@jatis.com
 * Company: Jatis Solusindo
 */
@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val intent = Intent(this, LoginActivity::class.java)
        val options = ActivityOptionsCompat.makeCustomAnimation(
            this,
            R.anim.fade_in,
            R.anim.fade_out
        )
        startActivity(intent, options.toBundle())
        finish()
    }
}