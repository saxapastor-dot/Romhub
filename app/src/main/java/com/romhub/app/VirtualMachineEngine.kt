package com.romhub.app

/**
 * Separates ROM-HUB's UI from the future virtual-machine implementation.
 *
 * Important: Android apps cannot boot a recovery/install ZIP as a guest OS.
 * A real backend must provide a compatible machine image and CPU/device
 * emulation. This first layer deliberately reports the backend as unavailable
 * instead of pretending that a ROM has booted.
 */
enum class VmState {
    STOPPED,
    STARTING,
    RUNNING,
    STOPPING,
    ERROR
}

data class VmImage(
    val displayName: String,
    val uri: String,
    val format: String
)

data class VmStatus(
    val state: VmState = VmState.STOPPED,
    val message: String = "Motor de virtualización todavía no integrado"
)

interface VirtualMachineEngine {
    val isAvailable: Boolean
    fun start(image: VmImage): Result<Unit>
    fun stop(): Result<Unit>
}

/**
 * Safe placeholder used until a compatible ARM64 guest backend is integrated.
 * It never reports a successful boot and never modifies the host Android OS.
 */
class UnavailableVirtualMachineEngine : VirtualMachineEngine {
    override val isAvailable: Boolean = false

    override fun start(image: VmImage): Result<Unit> =
        Result.failure(UnsupportedOperationException(
            "No hay un motor de virtualización compatible integrado. " +
            "El archivo ${image.displayName} no se ha ejecutado."
        ))

    override fun stop(): Result<Unit> = Result.success(Unit)
}
