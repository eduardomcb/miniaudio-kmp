package io.github.eduardomcb.miniaudio

/**
 * Representa uma instância de áudio carregada pronta para reprodução.
 */
public interface Sound : AutoCloseable {
    /** Volume local do som (0.0f a 1.0f). */
    public var volume: Float

    /** Pitch / Velocidade de reprodução (1.0f = normal, 2.0f = dobro da velocidade). */
    public var pitch: Float

    /** Define se o som deve reiniciar automaticamente ao chegar ao fim. */
    public var isLooping: Boolean

    /** Indica se o som está reproduzindo no momento. */
    public val isPlaying: Boolean

    /** Inicia ou retoma a reprodução. */
    public fun play()

    /** Pausa a reprodução mantendo a posição atual do cursor. */
    public fun pause()

    /** Interrompe a reprodução e rebobina para o início (tempo 0). */
    public fun stop()

    /** Define o cursor de reprodução em milissegundos. */
    public fun seekTo(positionMs: Long)

    /** Retorna a duração total do som em milissegundos. */
    public val durationMs: Long

    /** Libera a memória alocada para este som na engine nativa. */
    override fun close()
}
