package com.example.projectpmob

import android.Manifest
import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.projectpmob.databinding.TambahPengeluaranBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TambahPengeluaran : AppCompatActivity() {
    private lateinit var binding: TambahPengeluaranBinding
    private lateinit var viewModel: ExpenseViewModel
    private var selectedDate: Date = Date()
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var currentLatitude: Double? = null
    private var currentLongitude: Double? = null
    
    private var imageUri: Uri? = null
    private var uploadedImageUrl: String? = null
    private var isUploading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TambahPengeluaranBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Cloudinary is now initialized in MyApplication.kt

        val database = AppDatabase.getDatabase(this)
        viewModel = ViewModelProvider(this, ExpenseViewModelFactory(database.expenseDao()))[ExpenseViewModel::class.java]
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
        binding.dateButton.text = "Date: ${dateFormat.format(selectedDate)}"

        checkLocationPermission()

        binding.dateButton.setOnClickListener {
            showDatePicker(dateFormat)
        }
        
        binding.uploadButton.setOnClickListener {
            checkStoragePermission()
        }

        binding.saveButton.setOnClickListener {
            if (isUploading) {
                Toast.makeText(this, "Please wait, image is uploading...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val amount = binding.amountEditText.text.toString().toDoubleOrNull() ?: 0.0
            val category = binding.categorySpinner.selectedItem.toString()
            
            viewModel.addExpense(amount, category, selectedDate, currentLatitude, currentLongitude, uploadedImageUrl)
            finish()
        }
    }
    
    private fun checkStoragePermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            pickImage()
        } else {
            requestStoragePermissionLauncher.launch(permission)
        }
    }
    
    private val requestStoragePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                pickImage()
            } else {
                Toast.makeText(this, "Permission needed to access photos", Toast.LENGTH_SHORT).show()
            }
        }
        
    private fun pickImage() {
        pickImageLauncher.launch("image/*")
    }
    
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            imageUri = it
            binding.receiptPreview.setImageURI(it)
            binding.receiptPreview.visibility = View.VISIBLE
            uploadImageToCloudinary(it)
        }
    }
    
    private fun uploadImageToCloudinary(uri: Uri) {
        isUploading = true
        binding.uploadButton.text = "Uploading..."
        binding.uploadButton.isEnabled = false
        
        MediaManager.get().upload(uri)
            .unsigned("PMOBProject") // Replace with your Upload Preset
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}
                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    uploadedImageUrl = resultData["secure_url"] as String
                    isUploading = false
                    runOnUiThread {
                        binding.uploadButton.text = "Upload Complete"
                        Toast.makeText(this@TambahPengeluaran, "Upload Successful!", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onError(requestId: String, error: ErrorInfo) {
                    isUploading = false
                    runOnUiThread {
                        binding.uploadButton.text = "Upload Failed"
                        binding.uploadButton.isEnabled = true
                        Toast.makeText(this@TambahPengeluaran, "Upload Failed: ${error.description}", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onReschedule(requestId: String, error: ErrorInfo) {}
            })
            .dispatch()
    }

    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getLastLocation()
        } else {
            requestLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private val requestLocationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                getLastLocation()
            } else {
                binding.locationStatusText.text = "Location: Permission Denied"
                Toast.makeText(this, "Location permission needed to tag expense location", Toast.LENGTH_SHORT).show()
            }
        }

    @SuppressLint("MissingPermission")
    private fun getLastLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                currentLatitude = location.latitude
                currentLongitude = location.longitude
                binding.locationStatusText.text = "Location: Detected"
            } else {
                binding.locationStatusText.text = "Location: Unavailable"
            }
        }.addOnFailureListener {
            binding.locationStatusText.text = "Location: Error"
        }
    }

    private fun showDatePicker(dateFormat: SimpleDateFormat) {
        val calendar = Calendar.getInstance()
        calendar.time = selectedDate

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val newCalendar = Calendar.getInstance()
                newCalendar.set(year, month, dayOfMonth)
                selectedDate = newCalendar.time
                binding.dateButton.text = "Date: ${dateFormat.format(selectedDate)}"
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }
}