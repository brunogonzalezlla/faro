package io.github.brunogonzalezlla.faro.renderer

import io.github.brunogonzalezlla.faro.bridge.NativeBridge

// wrapper around native audio engine
class AudioRenderer {

    @Volatile var config = AudioConfig(); private set

    @Volatile var clientGain = 1f; private set

    private var serverHandle = 0L

    @Synchronized
    fun attachEngine(server: Long) {
        serverHandle = server
        pushConfig()
        NativeBridge.nativeServerAudioSetClientGain(serverHandle, clientGain)
    }

    @Synchronized
    fun detachEngine() {
        serverHandle = 0L
    }

    // open playout (first onAudioFormat, or resume after pause); idempotent natively
    @Synchronized
    fun start() {
        if (serverHandle == 0L) return
        NativeBridge.nativeServerAudioStart(serverHandle)
    }

    // releases oboe stream + audio device while idle; engine stays alive, freed on server destroy
    @Synchronized
    fun stop() {
        if (serverHandle == 0L) return
        NativeBridge.nativeServerAudioStop(serverHandle)
    }

    @Synchronized
    fun setClientGain(gain: Float) {
        clientGain = gain
        if (serverHandle != 0L) NativeBridge.nativeServerAudioSetClientGain(serverHandle, gain)
    }

    @Synchronized
    fun updateConfig(newConfig: AudioConfig) {
        config = newConfig
        pushConfig()
    }

    private fun pushConfig() {
        if (serverHandle == 0L) return
        NativeBridge.nativeServerAudioConfigure(
            serverHandle, config.cushionMs, config.percentilePct, config.oboeBufferFrames,
            config.forceSwAlac, config.forceSwAac, config.realtimePriority, config.lowLatency,
            config.benchmarkLog)
    }

    @Synchronized
    fun setFormat(ct: Int, spf: Int) {
        if (serverHandle != 0L) NativeBridge.nativeServerAudioFormat(serverHandle, ct, spf)
    }
}
