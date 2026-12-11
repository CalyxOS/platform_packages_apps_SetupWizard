/*
 * SPDX-FileCopyrightText: The Calyx Institute
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.apps

import android.os.Bundle
import android.widget.ImageView
import com.google.android.setupcompat.util.ResultCodes.RESULT_SKIP
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.setupdesign.items.SwitchItem
import org.lineageos.setupwizard.R
import org.lineageos.setupwizard.SetupWizardApp
import org.lineageos.setupwizard.base.BaseSetupWizardActivity
import org.lineageos.setupwizard.base.SwitchItemToggle
import org.lineageos.setupwizard.util.SetupWizardUtils
import org.lineageos.setupwizard.util.SetupWizardUtils.MICROG_SERVICE_ENABLED
import org.lineageos.setupwizard.util.SetupWizardUtils.MICROG_PUSH_NOTIFCATIONS

class MicroGActivity : BaseSetupWizardActivity() {

    private val enableSwitch by lazy {
        itemAdapter.findItemById(R.id.gms_compatibility) as SwitchItem
    }
    private val notificationSwitch by lazy {
        itemAdapter.findItemById(R.id.push_notifications) as SwitchItem
    }
    private var forceUpdate = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!SetupWizardUtils.hasMicroG(this)) {
            finishAction(RESULT_SKIP)
            return
        }

        setDescriptionText(getString(R.string.microg_summary))
        SwitchItemToggle.selectToToggle(itemAdapter)

        enableSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (forceUpdate) return@setOnCheckedChangeListener
            if (isChecked) {
                setInstallPreferences(isChecked)
            } else {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.microg_play_services_disabled_title)
                    .setMessage(R.string.microg_play_services_disabled_message)
                    .setNegativeButton(R.string.cancel) { _, _ -> restoreSwitchItem(enableSwitch) }
                    .setOnCancelListener { restoreSwitchItem(enableSwitch) }
                    .setPositiveButton(R.string.confirm) { _, _ -> setInstallPreferences(false) }
                    .show()
            }
        }
        notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (forceUpdate) return@setOnCheckedChangeListener
            if (!isChecked && enableSwitch.isChecked) {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.microg_push_notification_disabled_title)
                    .setMessage(R.string.microg_push_notification_disabled_message)
                    .setNegativeButton(R.string.cancel) { _, _ -> restoreSwitchItem(notificationSwitch) }
                    .setOnCancelListener { restoreSwitchItem(notificationSwitch) }
                    .setPositiveButton(R.string.confirm, null)
                    .show()
            }
        }

        setInstallPreferences(enableSwitch.isChecked)
    }

    override fun onNextPressed() {
        if (enableSwitch.isChecked && notificationSwitch.isChecked) {
            onConfirmPressed()
            return
        }
        val view = layoutInflater.inflate(R.layout.microg_review_dialog, null)
        view
            .requireViewById<ImageView>(R.id.microg_play_services_state)
            .setReviewState(enableSwitch.isChecked)
        view
            .requireViewById<ImageView>(R.id.microg_push_notification_state)
            .setReviewState(notificationSwitch.isChecked)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.microg_review_title)
            .setMessage(R.string.microg_review_message)
            .setView(view)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.confirm) { _, _ -> onConfirmPressed() }
            .show()
    }

    override val layoutResId = R.layout.setup_microg

    override val titleResId = R.string.microg_title

    override val iconResId = R.drawable.microg_logo

    private fun restoreSwitchItem(switch: SwitchItem) {
        forceUpdate = true
        switch.isChecked = !switch.isChecked
        forceUpdate = false
    }

    private fun setInstallPreferences(enable: Boolean) {
        notificationSwitch.isEnabled = enable
        notificationSwitch.isChecked = enable
    }

    private fun ImageView.setReviewState(enabled: Boolean) {
        setImageResource(if (enabled) R.drawable.ic_check else R.drawable.ic_close)
        contentDescription = getString(if (enabled) R.string.allowed else R.string.notallowed)
    }

    private fun onConfirmPressed() {
        SetupWizardApp.settingsBundle.apply {
            putBoolean(MICROG_SERVICE_ENABLED, enableSwitch.isChecked)
            putBoolean(MICROG_PUSH_NOTIFCATIONS, notificationSwitch.isChecked)
        }
        super.onNextPressed()
    }
}
