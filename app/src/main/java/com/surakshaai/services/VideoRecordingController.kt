package com.surakshaai.services

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.surakshaai.utils.SecureFileStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class VideoRecordingController(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val secureFileStore: SecureFileStore
) {
    private var recording: Recording? = null
    private var cameraProvider: ProcessCameraProvider? = null
    private var outputFile: File? = null
    private var finalizeDeferred: CompletableDeferred<String?>? = null

    suspend fun startRecording() = withContext(Dispatchers.Main) {
        if (recording != null) return@withContext

        val provider = cameraProvider ?: obtainCameraProvider().also { cameraProvider = it }

        val recorder = Recorder.Builder()
            .setExecutor(ContextCompat.getMainExecutor(context))
            .setQualitySelector(
                QualitySelector.from(Quality.FHD)
            )
            .build()

        val videoCapture = VideoCapture.withOutput(recorder)
        provider.unbindAll()
        provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, videoCapture)

        outputFile = File(context.cacheDir, "sos-${System.currentTimeMillis()}.mp4")
        val outputOptions = FileOutputOptions.Builder(outputFile!!).build()

        finalizeDeferred = CompletableDeferred()

        recording = videoCapture.output
            .prepareRecording(context, outputOptions)
            .withAudioEnabled()
            .start(ContextCompat.getMainExecutor(context)) { event ->
                if (event is VideoRecordEvent.Finalize) {
                    val path = outputFile?.let { secureFileStore.encrypt(it).absolutePath }
                    finalizeDeferred?.complete(path)
                    finalizeDeferred = null
                }
            }
    }

    suspend fun stopRecording(): String? {
        val deferred = finalizeDeferred ?: CompletableDeferred<String?>().also { finalizeDeferred = it }
        return withContext(Dispatchers.Main) {
            recording?.stop()
            recording = null
            deferred.await()
        }
    }
    private suspend fun obtainCameraProvider(): ProcessCameraProvider =
        suspendCancellableCoroutine { continuation ->
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener(
                {
                    try {
                        continuation.resume(future.get())
                    } catch (error: Exception) {
                        continuation.resumeWithException(error)
                    }
                },
                ContextCompat.getMainExecutor(context)
            )
        }
}

