package com.example.lab6_23521836.processing

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class DocumentShadowProcessor {

    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun processShadowRemoval(
        bitmap: Bitmap,
        config: ShadowFilterConfig = ShadowFilterConfig(),
        onCompleted: (Bitmap) -> Unit
    ) {
        executor.execute {
            val source = Mat()
            val hsv = Mat()
            val dilated = Mat()
            val background = Mat()
            val difference = Mat()
            val inverted = Mat()
            val normalized = Mat()
            val output = Mat()

            try {
                Utils.bitmapToMat(bitmap.copy(Bitmap.Config.ARGB_8888, true), source)
                Imgproc.cvtColor(source, source, Imgproc.COLOR_RGBA2BGR)
                Imgproc.cvtColor(source, hsv, Imgproc.COLOR_BGR2HSV)

                val hsvPlanes = ArrayList<Mat>(3)
                Core.split(hsv, hsvPlanes)
                val valueChannel = hsvPlanes[2]

                val kernel = Mat.ones(config.dilationKernelSize, config.dilationKernelSize, CvType.CV_32F)
                Imgproc.dilate(valueChannel, dilated, kernel)
                Imgproc.medianBlur(dilated, background, config.medianKernel)
                Core.absdiff(valueChannel, background, difference)
                Core.bitwise_not(difference, inverted)
                Core.normalize(
                    inverted,
                    normalized,
                    config.normalizeAlpha,
                    config.normalizeBeta,
                    Core.NORM_MINMAX
                )

                hsvPlanes[2] = normalized
                Core.merge(hsvPlanes, hsv)
                Imgproc.cvtColor(hsv, output, Imgproc.COLOR_HSV2BGR)
                Imgproc.cvtColor(output, output, Imgproc.COLOR_BGR2RGBA)

                val resultBitmap = Bitmap.createBitmap(output.cols(), output.rows(), Bitmap.Config.ARGB_8888)
                Utils.matToBitmap(output, resultBitmap)

                mainHandler.post {
                    onCompleted(resultBitmap)
                }

                kernel.release()
                hsvPlanes.forEach(Mat::release)
            } finally {
                source.release()
                hsv.release()
                dilated.release()
                background.release()
                difference.release()
                inverted.release()
                normalized.release()
                output.release()
            }
        }
    }

    fun shutdown() {
        executor.shutdownNow()
    }
}
