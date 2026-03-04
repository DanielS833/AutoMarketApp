package com.example.tiendarecyclerview.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.bumptech.glide.Glide
import com.example.tiendarecyclerview.R
import com.example.tiendarecyclerview.data.repository.SessionManager
import com.example.tiendarecyclerview.domain.models.User
import com.example.tiendarecyclerview.util.UrlUtils
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject lateinit var sessionManager: SessionManager

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var toolbar: MaterialToolbar
    private lateinit var navController: NavController
    private lateinit var bottomNavView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.inflateMenu(R.menu.menu_topbar)

        drawerLayout = findViewById(R.id.drawer_layout)
        navView = findViewById(R.id.nav_view)

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main) as NavHostFragment
        navController = navHostFragment.navController

        bottomNavView = findViewById(R.id.bottom_nav_view)

        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.fragmentTiendaCoches,
                R.id.fragmentFavorites,
                R.id.fragmentDaniel,
                R.id.fragmentEjemplo
            ),
            drawerLayout
        )

        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)
        bottomNavView.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val enAuth = destination.id == R.id.loginFragment || destination.id == R.id.fragmentRegister
            val isLogged = sessionManager.getToken() != null

            val lockNavigation = enAuth || !isLogged

            drawerLayout.setDrawerLockMode(
                if (lockNavigation) DrawerLayout.LOCK_MODE_LOCKED_CLOSED
                else DrawerLayout.LOCK_MODE_UNLOCKED
            )

            toolbar.visibility = if (enAuth) View.GONE else View.VISIBLE
            bottomNavView.visibility = if (!isLogged || enAuth) View.GONE else View.VISIBLE

            toolbar.menu.findItem(R.id.action_search)?.isVisible =
                destination.id == R.id.fragmentTiendaCoches
        }

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_logout -> {
                    logout()
                    true
                }
                else -> {
                    val handled = NavigationUI.onNavDestinationSelected(menuItem, navController)
                    drawerLayout.closeDrawer(GravityCompat.START)
                    handled
                }
            }
        }

        refreshDrawerFromSession()
    }


    fun refreshDrawerFromSession() {
        val token = sessionManager.getToken()
        if (token.isNullOrBlank()) {
            resetDrawerHeader()
            return
        }

        val user = User(
            id = sessionManager.getUserId().orEmpty(),
            username = sessionManager.getUsername().orEmpty(),
            email = sessionManager.getUserEmail().orEmpty(),
            token = token,
            urlImage = sessionManager.getUserImage()
        )

        updateDrawerUser(user)
    }

    fun updateDrawerUser(user: User) {
        val headerView = navView.getHeaderView(0)
        val tvUsername = headerView.findViewById<TextView>(R.id.tvUsername)
        val tvEmail = headerView.findViewById<TextView>(R.id.tvEmail)
        val ivUser = headerView.findViewById<ImageView>(R.id.ivUser)

        tvUsername.text = user.username
        tvEmail.text = user.email

        Glide.with(this)
            .load(UrlUtils.absolute(this, user.urlImage) ?: R.drawable.foto)
            .circleCrop()
            .into(ivUser)
    }

    private fun logout() {
        sessionManager.clear()

        toolbar.menu.findItem(R.id.action_search)?.collapseActionView()

        refreshDrawerFromSession()

        val navOptions = NavOptions.Builder()
            .setPopUpTo(navController.graph.id, true)
            .setLaunchSingleTop(true)
            .build()

        navController.navigate(R.id.loginFragment, null, navOptions)
        drawerLayout.closeDrawer(GravityCompat.START)
    }

    private fun resetDrawerHeader() {
        val headerView = navView.getHeaderView(0)
        val tvUsername = headerView.findViewById<TextView>(R.id.tvUsername)
        val tvEmail = headerView.findViewById<TextView>(R.id.tvEmail)
        val ivUser = headerView.findViewById<ImageView>(R.id.ivUser)

        tvUsername.text = ""
        tvEmail.text = ""
        Glide.with(this)
            .load(R.drawable.foto)
            .circleCrop()
            .into(ivUser)
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}