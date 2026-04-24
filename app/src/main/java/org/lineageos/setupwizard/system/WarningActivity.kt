/*
 * SPDX-FileCopyrightText: The Calyx Institute
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.setupwizard.system

import android.os.Build.IS_DEBUGGABLE
import android.os.Bundle
import android.os.PowerManager
import com.google.android.setupcompat.util.ResultCodes.RESULT_SKIP
import org.lineageos.setupwizard.R
import org.lineageos.setupwizard.base.BaseSetupWizardActivity
import org.lineageos.setupwizard.util.SetupWizardUtils.isBootloaderUnlocked
import org.lineageos.setupwizard.util.SetupWizardUtils.isFactoryResetProtectionSet

class WarningActivity : BaseSetupWizardActivity() {

    private val isBootloaderWarning get() = intent.action == ACTION_BOOTLOADER_WARNING

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val showWarning = when (intent.action) {
            ACTION_BOOTLOADER_WARNING -> isBootloaderUnlocked(this) && !IS_DEBUGGABLE
            ACTION_FRP_WARNING -> isFactoryResetProtectionSet(this)
            else -> false
        }

        if (!showWarning) {
            finishAction(RESULT_SKIP)
            return
        }

        setDescriptionText(
            getString(
                if (isBootloaderWarning) R.string.bootloader_warning_summary
                else R.string.frp_warning_summary
            )
        )
        setNextText(R.string.reboot)
        setNextAllowed(true)
    }

    override fun onNextPressed() {
        getSystemService(PowerManager::class.java)?.reboot("bootloader")
    }

    override val layoutResId = R.layout.warning_activity

    override val titleResId
        get() = if (isBootloaderWarning) R.string.bootloader_warning_title
        else R.string.frp_warning_title

    override val iconResId = R.drawable.ic_warning

    override val showSkipButton = true

    companion object {
        // Must match the <action> names in AndroidManifest.xml
        private const val ACTION_BOOTLOADER_WARNING =
            "org.lineageos.setupwizard.LINEAGE_BOOTLOADER_WARNING"
        private const val ACTION_FRP_WARNING =
            "org.lineageos.setupwizard.LINEAGE_FRP_WARNING"
    }
}
