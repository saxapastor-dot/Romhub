package com.romhub.app

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import java.io.File

data class VmHostCapabilities(
    val abi: String,
    val is64Bit: Boolean,
    val hasKvmDevice: Boolean,
    val canAccessKvm: Boolean,
    val availableMemoryMb: Long,
    val acceleration: String,
    val explanation: String
)

object VirtualizationCapabilities {
    fun inspect(context: Context): VmHostCapabilities {
        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "desconocida"
        val is64Bit = Build.SUPPORTED_64_BIT_ABIS.isNotEmpty()
        val kvm = File("/dev/kvm")
        val hasKvm = kvm.exists()
        val canAccessKvm = hasKvm && kvm.canRead() && kvm.canWrite()
        val memory = ActivityManager.MemoryInfo()
        (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager)
            .getMemoryInfo(memory)
        val availableMb = memory.availMem / (1024L * 1024L)

        val acceleration = when {
            canAccessKvm -> "KVM disponible"
            hasKvm -> "KVM detectado, sin acceso directo"
            else -> "TCG (emulación por software)"
        }
        val explanation = when {
            canAccessKvm -> "El dispositivo expone /dev/kvm y la app puede acceder. El motor todavía debe integrarse."
            hasKvm -> "El kernel expone /dev/kvm, pero la app no puede abrirlo. Shizuku no garantiza resolverlo."
            else -> "Android no expone /dev/kvm. QEMU tendría que usar TCG por software; Shizuku no puede crear KVM."
        }

        return VmHostCapabilities(
            abi = abi,
            is64Bit = is64Bit,
            hasKvmDevice = hasKvm,
            canAccessKvm = canAccessKvm,
            availableMemoryMb = availableMb,
            acceleration = acceleration,
            explanation = explanation
        )
    }
}
