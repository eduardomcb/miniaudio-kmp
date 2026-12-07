package io.github.eduardomcb.miniaudio

public sealed class AudioException(message: String, cause: Throwable? = null) : RuntimeException(message, cause) {
    public class InitializationException(message: String) : AudioException(message)
    public class FileNotFoundException(message: String) : AudioException(message)
    public class InvalidFormatException(message: String) : AudioException(message)
    public class NativeAudioException(public val errorCode: Int, message: String) : AudioException(message)
}
