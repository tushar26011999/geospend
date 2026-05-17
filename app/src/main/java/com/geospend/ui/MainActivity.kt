package com.geospend.ui

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.geospend.R
import com.geospend.databinding.ActivityMainBinding
import com.geospend.model.PaymentLocation

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val vm: MainViewModel by viewModels()
    private lateinit var adapter: PaymentAdapter

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                      perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (!granted) showLocationRationale()
        else checkAllPermissions()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        setupRecyclerView()
        setupSearch()
        observeData()
        checkAllPermissions()
    }

    private fun setupRecyclerView() {
        adapter = PaymentAdapter { entry -> confirmDelete(entry) }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                vm.search(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun observeData() {
        vm.entries.observe(this) { list ->
            adapter.submitList(list)
            binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            binding.tvCount.text = "${list.size} payment${if (list.size != 1) "s" else ""} logged"
        }
    }

    // ── Permission flow ──────────────────────────────────────────────────────

    private fun checkAllPermissions() {
        if (!hasNotificationListenerPermission()) {
            showNotificationListenerDialog()
            return
        }
        if (!hasLocationPermission()) {
            requestLocationPermission()
            return
        }
        // All good — show the list
        binding.layoutSetup.visibility = View.GONE
        binding.layoutContent.visibility = View.VISIBLE
    }

    private fun hasNotificationListenerPermission(): Boolean {
        val flat = Settings.Secure.getString(
            contentResolver, "enabled_notification_listeners"
        ) ?: return false
        return flat.contains(packageName)
    }

    private fun hasLocationPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun showNotificationListenerDialog() {
        binding.layoutSetup.visibility  = View.VISIBLE
        binding.layoutContent.visibility = View.GONE

        binding.btnGrant.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ))
    }

    private fun showLocationRationale() {
        AlertDialog.Builder(this)
            .setTitle("Location needed")
            .setMessage("GeoSpend needs location access to tag where you made each payment. Without this, payments are logged without location.")
            .setPositiveButton("Grant") { _, _ -> requestLocationPermission() }
            .setNegativeButton("Skip") { _, _ ->
                binding.layoutSetup.visibility  = View.GONE
                binding.layoutContent.visibility = View.VISIBLE
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        checkAllPermissions()
    }

    // ── Options menu ─────────────────────────────────────────────────────────

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_export -> {
                vm.exportCsv()
                showToast("Exported to Downloads folder")
                true
            }
            R.id.action_permissions -> {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun confirmDelete(entry: PaymentLocation) {
        AlertDialog.Builder(this)
            .setTitle("Delete entry?")
            .setMessage("${entry.amount} at ${entry.area.ifBlank { "unknown location" }}")
            .setPositiveButton("Delete") { _, _ -> vm.delete(entry) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showToast(msg: String) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show()
    }
}
