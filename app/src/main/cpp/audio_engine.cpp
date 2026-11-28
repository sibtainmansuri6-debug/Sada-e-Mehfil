#include <jni.h>
#include <oboe/Oboe.h>
#include <atomic>
#include <algorithm>
#include <cstdint>
#include <memory>
#include <vector>

class SadaAudioEngine final : public oboe::AudioStreamCallback {
public:
    oboe::DataCallbackResult onAudioReady(
            oboe::AudioStream* stream, void* audioData, int32_t frames) override {
        if (stream->getDirection() == oboe::Direction::Input) {
            pushInput(static_cast<const float*>(audioData), frames);
            return oboe::DataCallbackResult::Continue;
        }
        renderOutput(static_cast<float*>(audioData), frames);
        return oboe::DataCallbackResult::Continue;
    }

    oboe::Result start() {
        stop();

        auto inputResult = oboe::AudioStreamBuilder()
            .setDirection(oboe::Direction::Input)
            .setPerformanceMode(oboe::PerformanceMode::LowLatency)
            .setSharingMode(oboe::SharingMode::Shared)
            .setFormat(oboe::AudioFormat::Float)
            .setChannelCount(1)
            .setSampleRate(48000)
            .setDataCallback(this)
            .openStream(inputStream);
        if (inputResult != oboe::Result::OK) return inputResult;

        sampleRate = inputStream->getSampleRate();
        const size_t delayCapacity = static_cast<size_t>(sampleRate * 4.25);
        delayLeft.assign(delayCapacity, 0.0f);
        delayRight.assign(delayCapacity, 0.0f);
        writeIndex = 0;
        inputRead.store(0, std::memory_order_relaxed);
        inputWrite.store(0, std::memory_order_relaxed);

        auto outputResult = oboe::AudioStreamBuilder()
            .setDirection(oboe::Direction::Output)
            .setPerformanceMode(oboe::PerformanceMode::LowLatency)
            .setSharingMode(oboe::SharingMode::Shared)
            .setFormat(oboe::AudioFormat::Float)
            .setChannelCount(2)
            .setSampleRate(sampleRate)
            .setDataCallback(this)
            .openStream(outputStream);
        if (outputResult != oboe::Result::OK) {
            stop();
            return outputResult;
        }

        auto result = inputStream->requestStart();
        if (result != oboe::Result::OK) {
            stop();
            return result;
        }
        result = outputStream->requestStart();
        if (result != oboe::Result::OK) {
            stop();
            return result;
        }
        return oboe::Result::OK;
    }

    void stop() {
        if (inputStream) {
            inputStream->requestStop();
            inputStream->close();
            inputStream.reset();
        }
        if (outputStream) {
            outputStream->requestStop();
            outputStream->close();
            outputStream.reset();
        }
    }

    void setParameters(float delay, float fb, float mix, bool ping) {
        delayMs.store(std::clamp(delay, 50.0f, 3200.0f), std::memory_order_relaxed);
        feedback.store(std::clamp(fb, 0.0f, 0.85f), std::memory_order_relaxed);
        wet.store(std::clamp(mix, 0.0f, 1.0f), std::memory_order_relaxed);
        pingPong.store(ping, std::memory_order_relaxed);
    }

private:
    // Single-producer (input callback), single-consumer (output callback) ring.
    void pushInput(const float* input, int32_t frames) {
        uint32_t w = inputWrite.load(std::memory_order_relaxed);
        const uint32_t r = inputRead.load(std::memory_order_acquire);
        for (int32_t i = 0; i < frames; ++i) {
            const uint32_t next = (w + 1) % kInputRingSize;
            if (next == r) break; // Drop newest samples rather than overwrite unread data.
            inputRing[w] = input[i];
            w = next;
        }
        inputWrite.store(w, std::memory_order_release);
    }

    float popInput() {
        uint32_t r = inputRead.load(std::memory_order_relaxed);
        const uint32_t w = inputWrite.load(std::memory_order_acquire);
        if (r == w) return 0.0f;
        const float sample = inputRing[r];
        inputRead.store((r + 1) % kInputRingSize, std::memory_order_release);
        return sample;
    }

    void renderOutput(float* output, int32_t frames) {
        const float fb = feedback.load(std::memory_order_relaxed);
        const float mix = wet.load(std::memory_order_relaxed);
        const bool ping = pingPong.load(std::memory_order_relaxed);
        const int maxDelay = static_cast<int>(delayLeft.size()) - 1;
        if (maxDelay < 1) {
            std::fill(output, output + frames * 2, 0.0f);
            return;
        }
        const int delayFrames = std::clamp(
            static_cast<int>(delayMs.load(std::memory_order_relaxed) * sampleRate / 1000.0f),
            1, maxDelay);

        for (int32_t i = 0; i < frames; ++i) {
            const float dry = popInput();
            const int readIndex = (writeIndex - delayFrames + maxDelay + 1) %
                                  static_cast<int>(delayLeft.size());
            const float delayedL = delayLeft[readIndex];
            const float delayedR = delayRight[readIndex];

            const float feedbackL = ping ? delayedR : delayedL;
            const float feedbackR = ping ? delayedL : delayedR;
            delayLeft[writeIndex] = std::clamp(dry + feedbackL * fb, -0.95f, 0.95f);
            delayRight[writeIndex] = std::clamp(dry + feedbackR * fb, -0.95f, 0.95f);

            output[i * 2] = std::clamp(dry * (1.0f - mix) + delayedL * mix, -1.0f, 1.0f);
            output[i * 2 + 1] = std::clamp(dry * (1.0f - mix) + delayedR * mix, -1.0f, 1.0f);
            writeIndex = (writeIndex + 1) % static_cast<int>(delayLeft.size());
        }
    }

    static constexpr uint32_t kInputRingSize = 32768;
    float inputRing[kInputRingSize]{};
    std::atomic<uint32_t> inputRead{0};
    std::atomic<uint32_t> inputWrite{0};

    std::shared_ptr<oboe::AudioStream> inputStream;
    std::shared_ptr<oboe::AudioStream> outputStream;
    std::vector<float> delayLeft;
    std::vector<float> delayRight;
    int sampleRate = 48000;
    int writeIndex = 0;

    std::atomic<float> delayMs{800.0f};
    std::atomic<float> feedback{0.32f};
    std::atomic<float> wet{0.35f};
    std::atomic<bool> pingPong{false};
};

static SadaAudioEngine gEngine;

extern "C" JNIEXPORT jint JNICALL
Java_org_sadaemehfil_AudioEngine_start(JNIEnv*, jobject) {
    return static_cast<jint>(gEngine.start());
}

extern "C" JNIEXPORT void JNICALL
Java_org_sadaemehfil_AudioEngine_stop(JNIEnv*, jobject) {
    gEngine.stop();
}

extern "C" JNIEXPORT void JNICALL
Java_org_sadaemehfil_AudioEngine_setParameters(
        JNIEnv*, jobject, jfloat delay, jfloat feedback, jfloat wet, jboolean pingPong) {
    gEngine.setParameters(delay, feedback, wet, pingPong == JNI_TRUE);
}
