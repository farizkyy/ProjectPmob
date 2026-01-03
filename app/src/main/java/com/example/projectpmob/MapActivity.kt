package com.example.projectpmob

import android.Manifest // <-- TAMBAHKAN IMPORT
import android.content.Context
import android.content.pm.PackageManager // <-- TAMBAHKAN IMPORT
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts // <-- TAMBAHKAN IMPORT
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat // <-- TAMBAHKAN IMPORT
import androidx.lifecycle.ViewModelProvider
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider // <-- TAMBAHKAN IMPORT
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay // <-- TAMBAHKAN IMPORT
import java.text.NumberFormat
import java.util.Locale

class MapActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private lateinit var viewModel: ExpenseViewModel
    private lateinit var locationOverlay: MyLocationNewOverlay // <-- TAMBAHKAN INI

    // 1. Buat ActivityResultLauncher untuk menangani hasil permintaan izin
    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
            if (fineLocationGranted || coarseLocationGranted) {
                // Izin diberikan, aktifkan layer lokasi saya
                setupLocationOverlay()
            } else {
                // Izin ditolak. Anda bisa menampilkan pesan penjelasan di sini jika perlu.
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().load(this, this.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        setContentView(R.layout.activity_map)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        // 3. Panggil fungsi untuk meminta izin
        checkAndRequestLocationPermission()

        // Pindahkan pengaturan ViewModel ke sini agar lebih rapi
        setupViewModelAndMarkers()
    }

    // 2. Fungsi untuk mengecek dan meminta izin
    private fun checkAndRequestLocationPermission() {
        val hasFineLocationPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarseLocationPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (hasFineLocationPermission && hasCoarseLocationPermission) {
            // Izin sudah ada, langsung aktifkan layer lokasi saya
            setupLocationOverlay()
        } else {
            // Minta izin jika belum ada
            requestPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    // 4. Fungsi untuk mengatur dan menampilkan MyLocationNewOverlay
    private fun setupLocationOverlay() {
        // Pastikan izin sudah ada sebelum melanjutkan
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return // Keluar jika izin tidak ada
        }

        locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(this), map)
        locationOverlay.enableMyLocation() // Mulai mencari lokasi
        locationOverlay.enableFollowLocation() // (Opsional) Kamera akan mengikuti lokasi pengguna
        locationOverlay.isDrawAccuracyEnabled = true // (Opsional) Menampilkan lingkaran akurasi

        map.overlays.add(locationOverlay)
        map.controller.setZoom(18.0) // Zoom lebih dekat saat lokasi ditemukan
        map.invalidate()
    }

    private fun setupViewModelAndMarkers() {
        val database = AppDatabase.getDatabase(this)
        viewModel = ViewModelProvider(this, ExpenseViewModelFactory(database.expenseDao()))[ExpenseViewModel::class.java]

        val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        viewModel.allExpenses.observe(this) { expenses ->
            // Hapus hanya marker pengeluaran, jangan hapus overlay lokasi
            val markers = map.overlays.filterIsInstance<Marker>()
            map.overlays.removeAll(markers)

            var lastPoint: GeoPoint? = null

            for (expense in expenses) {
                if (expense.latitude != null && expense.longitude != null) {
                    val point = GeoPoint(expense.latitude, expense.longitude)
                    lastPoint = point

                    val marker = Marker(map)
                    marker.position = point
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    marker.title = "${expense.category}: ${rupiahFormat.format(expense.amount)}"
                    marker.snippet = "Date: ${expense.date}"

                    map.overlays.add(marker)
                }
            }

            // Pindahkan kamera ke marker terakhir HANYA jika overlay lokasi tidak aktif
            if (lastPoint != null && (!this::locationOverlay.isInitialized || !locationOverlay.isFollowLocationEnabled)) {
                map.controller.setCenter(lastPoint)
                map.controller.setZoom(15.0)
            }

            map.invalidate() // Refresh map
        }
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
        // (Opsional) Aktifkan kembali pencarian lokasi jika sudah diinisialisasi
        if (this::locationOverlay.isInitialized) {
            locationOverlay.enableMyLocation()
        }
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
        // (Penting) Hentikan pencarian lokasi untuk menghemat baterai
        if (this::locationOverlay.isInitialized) {
            locationOverlay.disableMyLocation()
        }
    }
}