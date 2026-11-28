package org.sadaemehfil

/**
 * Thin JNI wrapper. The C++ engine owns the low-latency Oboe streams.
 * Audio callbacks never call back into the UI thread.
 */
object AudioEngine {
    init { System.loadLibrary("sada_audio") }

    external fun start(): Int
    external fun stop()
    external fun setParameters(delayMs: Float, feedback: Float, wet: Float, pingPong: Boolean)
}
