package io.github.eduardomcb.miniaudio

/**
 * Motor central de reprodução de áudio. Gerencia o dispositivo de saída e alocação de sons.
 */
public interface AudioEngine : AutoCloseable {

    /** Volume master global de 0.0f a 1.0f (ou acima para ganho extra). */
    public var masterVolume: Float

    /**
     * Carrega um som a partir de um caminho de arquivo local ou relativo.
     * @throws AudioException se o arquivo não existir ou o formato for inválido.
     */
    public fun loadSound(filePath: String): Sound

    /**
     * Carrega um som a partir de um array de bytes (WAV, MP3, FLAC).
     */
    public fun loadSound(byteArray: ByteArray): Sound

    /**
     * Encerra o dispositivo de áudio e libera todos os recursos nativos.
     */
    override fun close()

    public companion object {
        /** Cria uma nova instância da AudioEngine para a plataforma atual. */
        public fun create(): AudioEngine = createPlatformAudioEngine()
    }
}

internal expect fun createPlatformAudioEngine(): AudioEngine
