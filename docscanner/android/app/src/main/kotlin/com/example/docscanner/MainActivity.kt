package com.example.docscanner

import android.view.KeyEvent
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    private var captureVolumeKeys = false
    private lateinit var volumeChannel: MethodChannel
    private lateinit var quickTileChannel: MethodChannel

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        quickTileChannel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, QUICK_TILE_CHANNEL)
        quickTileChannel.setMethodCallHandler { call, result ->
            if (call.method == "consumeScanLaunch") {
                result.success(consumeScanLaunch())
            } else {
                result.notImplemented()
            }
        }

        volumeChannel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL)
        volumeChannel.setMethodCallHandler { call, result ->
            if (call.method == "setEnabled") {
                captureVolumeKeys = call.arguments as? Boolean ?: false
                result.success(null)
            } else {
                result.notImplemented()
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (::quickTileChannel.isInitialized && consumeScanLaunch()) {
            quickTileChannel.invokeMethod("scanRequested", null)
        }
    }

    private fun consumeScanLaunch(): Boolean {
        val shouldOpenScanner = intent.getBooleanExtra(EXTRA_SCAN_LAUNCH, false)
        intent.removeExtra(EXTRA_SCAN_LAUNCH)
        return shouldOpenScanner
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (captureVolumeKeys &&
            (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)
        ) {
            if (event?.repeatCount == 0) volumeChannel.invokeMethod("volumeKey", null)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    companion object {
        private const val CHANNEL = "docscanner/volume"
        private const val QUICK_TILE_CHANNEL = "docscanner/quick_tile"
        const val EXTRA_SCAN_LAUNCH = "com.rrapps.docscanner.EXTRA_SCAN_LAUNCH"
    }
}
