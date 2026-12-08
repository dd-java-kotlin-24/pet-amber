package edu.cnm.deepdive.petamber.app.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import edu.cnm.deepdive.petamber.app.R

object PermissionHelper {

    val LOCATION_PERMISSIONS = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    fun hasCameraPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

    fun ensureCameraPermission(
        fragment: Fragment,
        launcher: ActivityResultLauncher<String>,
        onGranted: () -> Unit
    ) {
        val context = fragment.requireContext()
        if (hasCameraPermission(context)) {
            onGranted()
            return
        }
        if (fragment.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            MaterialAlertDialogBuilder(context)
                .setTitle(R.string.camera_permission_rationale_title)
                .setMessage(R.string.camera_permission_rationale_message)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    launcher.launch(Manifest.permission.CAMERA)
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        } else {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    fun ensureLocationPermission(
        fragment: Fragment,
        launcher: ActivityResultLauncher<Array<String>>,
        onGranted: () -> Unit
    ) {
        val context = fragment.requireContext()
        if (DeviceLocationHelper.hasLocationPermission(context)) {
            onGranted()
            return
        }
        val showRationale =
            fragment.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) ||
                fragment.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (showRationale) {
            MaterialAlertDialogBuilder(context)
                .setTitle(R.string.location_permission_rationale_title)
                .setMessage(R.string.location_permission_rationale_message)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    launcher.launch(LOCATION_PERMISSIONS)
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        } else {
            launcher.launch(LOCATION_PERMISSIONS)
        }
    }

    fun showDeniedWithSettingsAction(
        fragment: Fragment,
        rootView: View,
        @StringRes messageRes: Int,
        permission: String
    ) {
        val snackbar = Snackbar.make(rootView, messageRes, Snackbar.LENGTH_LONG)
        if (!fragment.shouldShowRequestPermissionRationale(permission)) {
            snackbar.setAction(R.string.permission_open_settings) {
                openAppSettings(fragment.requireContext())
            }
        }
        snackbar.show()
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
