package io.github.brunogonzalezlla.faro.audio

import java.util.concurrent.Executor

/**
 * Walks the TV's volume to a level one step at a time, like its remote does.
 *
 * Setting a level directly is not an option everywhere: an NVIDIA Shield over HDMI answers it
 * by jumping to full volume. Steps can be slow (0.2 s each there), so they run on [executor],
 * and a new goal redirects a walk that is under way.
 */
class VolumeStepper(
    private val current: () -> Int,
    private val step: (direction: Int) -> Unit,
    private val executor: Executor,
) {
    private val lock = Any()
    private var walking = false
    private var works = true
    private var ownChanges = 0

    /** Where the volume is heading; null when it is not being moved. */
    var goal: Int? = null
        get() = synchronized(lock) { field }
        private set

    fun walkTo(level: Int) {
        synchronized(lock) {
            if (!works) return
            goal = level
            if (walking) return
            walking = true
        }
        executor.execute(::walk)
    }

    /** Volume that would not move is left alone (each try may reach the TV as a key press) until this. */
    fun retry() = synchronized(lock) { works = true }

    /** To call for every volume change the system reports: true if it was one of ours. */
    fun consumeOwnChange(): Boolean = synchronized(lock) {
        if (ownChanges == 0) return false
        ownChanges--
        true
    }

    private fun walk() {
        var moved = false
        var lastGoal: Int? = null
        var lastDirection = 0
        while (true) {
            val cur = current()
            val direction = synchronized(lock) {
                val target = goal ?: cur
                val dir = target.compareTo(cur)
                // a coarse step that went past the goal is close enough: don't bounce around it
                val passed = target == lastGoal && dir != lastDirection
                if (dir == 0 || passed) return finish()
                lastGoal = target
                lastDirection = dir
                // counted before the step: the system may report it before step() returns
                ownChanges++
                dir
            }
            step(direction)
            val next = current()
            synchronized(lock) {
                if (next == cur) {
                    ownChanges--
                    if (!moved) works = false
                    return finish()
                }
                // someone is moving it the other way: don't fight over it
                if (next.compareTo(cur) != direction) return finish()
            }
            moved = true
        }
    }

    private fun finish() {
        goal = null
        walking = false
    }
}
