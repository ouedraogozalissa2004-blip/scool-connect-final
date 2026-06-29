package com.ukz.schoolconnect.ui.main

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.drawable.DrawableCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.ukz.schoolconnect.R
import com.ukz.schoolconnect.databinding.ActivityMainBinding
import com.ukz.schoolconnect.ui.login.LoginActivity
import com.ukz.schoolconnect.ui.main.absences.AbsencesFragment
import com.ukz.schoolconnect.ui.main.announcements.AnnouncementsFragment
import com.ukz.schoolconnect.ui.main.dashboard.DashboardFragment
import com.ukz.schoolconnect.ui.main.grades.GradesFragment
import com.ukz.schoolconnect.ui.main.payments.PaymentsFragment
import com.ukz.schoolconnect.ui.settings.SettingsActivity
import com.ukz.schoolconnect.ui.studentpicker.StudentPickerActivity
import com.ukz.schoolconnect.util.appRepository
import com.ukz.schoolconnect.util.appSession
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val dashboardFragment = DashboardFragment()
    private val gradesFragment = GradesFragment()
    private val paymentsFragment = PaymentsFragment()
    private val absencesFragment = AbsencesFragment()
    private val announcementsFragment = AnnouncementsFragment()

    private var activeFragment: Fragment = dashboardFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        if (appSession().selectedStudent() == null) {
            startActivity(Intent(this, StudentPickerActivity::class.java))
            finish()
            return
        }

        updateToolbarSubtitle()

        if (appSession().children.size > 1) {
            binding.toolbar.setNavigationIcon(R.drawable.ic_back)
            binding.toolbar.setNavigationOnClickListener { goToStudentPicker() }

            onBackPressedDispatcher.addCallback(this) {
                goToStudentPicker()
            }
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction().apply {
                add(R.id.fragmentContainer, announcementsFragment, "announcements").hide(announcementsFragment)
                add(R.id.fragmentContainer, absencesFragment, "absences").hide(absencesFragment)
                add(R.id.fragmentContainer, paymentsFragment, "payments").hide(paymentsFragment)
                add(R.id.fragmentContainer, gradesFragment, "grades").hide(gradesFragment)
                add(R.id.fragmentContainer, dashboardFragment, "dashboard")
            }.commit()
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val target = when (item.itemId) {
                R.id.nav_dashboard -> dashboardFragment
                R.id.nav_grades -> gradesFragment
                R.id.nav_payments -> paymentsFragment
                R.id.nav_absences -> absencesFragment
                R.id.nav_announcements -> announcementsFragment
                else -> return@setOnItemSelectedListener false
            }
            showFragment(target)
            true
        }
    }

    private fun showFragment(fragment: Fragment) {
        if (fragment == activeFragment) return
        supportFragmentManager.beginTransaction()
            .hide(activeFragment)
            .show(fragment)
            .commit()
        activeFragment = fragment
    }

    private fun updateToolbarSubtitle() {
        val student = appSession().selectedStudent()
        supportActionBar?.subtitle = student?.fullName
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_toolbar_menu, menu)
        menu.findItem(R.id.action_switch_child).isVisible = appSession().children.size > 1

        for (i in 0 until menu.size()) {
            val item = menu.getItem(i)
            item.icon?.let { icon ->
                val wrapped = DrawableCompat.wrap(icon).mutate()
                DrawableCompat.setTint(wrapped, Color.WHITE)
                item.icon = wrapped
            }
        }

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_switch_child -> {
                goToStudentPicker()
                true
            }
            R.id.action_logout -> {
                confirmLogout()
                true
            }
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.logout))
            .setMessage("Voulez-vous vraiment vous déconnecter ?")
            .setPositiveButton(getString(R.string.logout)) { _, _ -> performLogout() }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun performLogout() {
        lifecycleScope.launch {
            appRepository().logout()
            startActivity(
                Intent(this@MainActivity, LoginActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
        }
    }

    private fun goToStudentPicker() {
        startActivity(Intent(this, StudentPickerActivity::class.java))
        finish()
    }

    override fun onResume() {
        super.onResume()
        if (!appSession().isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        updateToolbarSubtitle()
    }
}