package com.example.lab6_23521836

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.lab6_23521836.databinding.ActivityMainBinding
import com.example.lab6_23521836.processing.DocumentShadowProcessor
import org.opencv.android.OpenCVLoader

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var shadowProcessor: DocumentShadowProcessor

    private var originalBitmap: Bitmap? = null
    private var currentBitmap: Bitmap? = null

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri == null) {
            showMessage(getString(R.string.load_cancelled))
            return@registerForActivityResult
        }
        loadBitmapFromUri(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (!OpenCVLoader.initLocal()) {
            showMessage(getString(R.string.opencv_failed))
            return
        }

        shadowProcessor = DocumentShadowProcessor()
        bindActions()
    }

    private fun bindActions() {
        binding.buttonLoadImage.setOnClickListener {
            imagePicker.launch("image/*")
        }

        binding.buttonG1.setOnClickListener { applyPreset(FilterPreset.G1) }
        binding.buttonG2.setOnClickListener { applyPreset(FilterPreset.G2) }
        binding.buttonG3.setOnClickListener { applyPreset(FilterPreset.G3) }
        binding.buttonG4.setOnClickListener { applyPreset(FilterPreset.G4) }
        binding.buttonG5.setOnClickListener { applyPreset(FilterPreset.G5) }
    }

    private fun loadBitmapFromUri(uri: Uri) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.isMutableRequired = true
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
            }
        }.onSuccess { bitmap ->
            originalBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
            currentBitmap = originalBitmap
            binding.imagePreview.setImageBitmap(bitmap)
            binding.textStatus.text = getString(R.string.image_loaded)
        }.onFailure {
            showMessage(getString(R.string.load_failed))
        }
    }

    private fun applyPreset(preset: FilterPreset) {
        val bitmap = originalBitmap ?: run {
            showMessage(getString(R.string.select_image_first))
            return
        }

        setLoadingState(true, getString(R.string.processing_message, preset.label))
        shadowProcessor.processShadowRemoval(
            bitmap = bitmap,
            config = preset.toConfig()
        ) { result ->
            setLoadingState(false, getString(R.string.completed_message, preset.label))
            currentBitmap = result
            binding.imagePreview.setImageBitmap(result)
        }
    }

    private fun setLoadingState(isLoading: Boolean, message: String) {
        binding.progressIndicator.show()
        if (!isLoading) {
            binding.progressIndicator.hide()
        }
        binding.filterChipGroup.isEnabled = !isLoading
        binding.buttonLoadImage.isEnabled = !isLoading
        binding.textStatus.text = message
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        binding.textStatus.text = message
    }

    override fun onDestroy() {
        shadowProcessor.shutdown()
        super.onDestroy()
    }
}
