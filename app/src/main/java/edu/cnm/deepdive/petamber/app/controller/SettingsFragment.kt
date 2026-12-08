package edu.cnm.deepdive.petamber.app.controller

import android.os.Bundle
import androidx.preference.PreferenceFragmentCompat
import edu.cnm.deepdive.petamber.app.R

class SettingsFragment : PreferenceFragmentCompat() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)
    }
}