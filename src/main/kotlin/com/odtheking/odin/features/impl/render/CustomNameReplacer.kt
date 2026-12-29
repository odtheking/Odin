package com.odtheking.odin.features.impl.render

import com.google.gson.JsonParser
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.serialization.JsonOps
import com.odtheking.odin.OdinMod.mc
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.Style
import net.minecraft.util.StringDecomposer
import java.util.Optional
import kotlin.collections.ArrayDeque
import kotlin.collections.ArrayList
import kotlin.collections.Collection
import kotlin.collections.HashMap
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.arrayListOf
import kotlin.collections.fill
import kotlin.collections.filter
import kotlin.collections.indices
import kotlin.collections.isNotEmpty
import kotlin.collections.plusAssign
import kotlin.collections.set

object CustomNameReplacer {
    private class Name(val plain: String, val drawn: Drawn)

    @Volatile private var names: Names? = null

    fun rebuild(players: Collection<PlayerSize.RandomPlayer>) {
        val byName = HashMap<String, Name>()
        for ((customName, name) in players) {
            if (name.isEmpty() || !name.all(::isWord)) continue
            val json = customName?.trim()?.takeIf { it.isNotEmpty() } ?: continue
            val element = runCatching { JsonParser.parseString(json) }.getOrNull() ?: continue
            val parsed = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, element).result().orElse(null) ?: continue
            byName[name] = Name(parsed.string, Drawn(parsed))
        }
        setNames(if (byName.isEmpty()) null else Names(byName))
    }

    fun clear() = setNames(null)

    private fun setNames(new: Names?) {
        names = new
        mc.schedule { mc.gui.hud.chat.rescaleChat() }
    }

    @JvmStatic
    fun replaceStringIfNeeded(text: String): String {
        val names = names ?: return text
        if (names.scan(text, 0) >= 0) return text
        val out = StringBuilder(text.length + 16)
        var done = 0
        var i = 0
        while (i < text.length) {
            if (text[i] == '§') i += 2
            else if (!isWord(text[i])) i++
            else {
                val start = i
                while (i < text.length && isWord(text[i])) i++
                val name = names.byName[text.substring(start, i)] ?: continue
                out.append(text, done, start).append(name.plain)
                done = i
            }
        }
        return if (done == 0) text else out.append(text, done, text.length).toString()
    }

    @JvmStatic
    fun replaceTextIfNeeded(text: FormattedText): FormattedText {
        val names = names ?: return text
        if (measuredWith === names && RenderSystem.isOnRenderThread())
            for (i in measured.indices) if (measured[i] === text) return measuredAs[i]!!
        return replace(names, text)
    }

    @JvmStatic
    fun replaceMeasuredText(text: FormattedText): FormattedText {
        val names = names ?: return text
        val replaced = replace(names, text)
        if (RenderSystem.isOnRenderThread()) {
            if (measuredWith !== names) {
                measured.fill(null)
                measuredAs.fill(null)
                measuredWith = names
            }
            measured[nextMeasured] = text
            measuredAs[nextMeasured] = replaced
            nextMeasured = (nextMeasured + 1) % measured.size
        }
        return replaced
    }

    private val measured = arrayOfNulls<FormattedText>(64)
    private val measuredAs = arrayOfNulls<FormattedText>(64)
    private var nextMeasured = 0
    private var measuredWith: Names? = null

    private fun replace(names: Names, text: FormattedText): FormattedText {
        if (!text.visitUnbounded(Check(names)).isPresent) return text

        val drawn = Drawn(text)
        val chars = drawn.chars
        var out: MutableList<FormattedText>? = null
        var done = 0
        var i = 0
        while (i < chars.length) {
            if (!isWord(chars[i])) { i++; continue }
            val start = i
            val style = drawn.styles[i]
            while (i < chars.length && isWord(chars[i]) && drawn.styles[i] == style) i++
            val name = names.byName[chars.substring(start, i)] ?: continue
            if (out == null) out = ArrayList()
            drawn.appendTo(out, done, start)
            name.drawn.appendTo(out) { it.applyTo(style) }
            done = i
        }
        if (out == null) return text
        drawn.appendTo(out, done)
        return FormattedText.composite(out)
    }

    private fun isWord(c: Char) = c in 'a'..'z' || c in 'A'..'Z' || c in '0'..'9' || c == '_'

    private val FOUND = Optional.of(Unit)

    private class Check(private val names: Names) : FormattedText.ContentConsumer<Unit> {
        private var state = 0

        override fun accept(contents: String): Optional<Unit> {
            state = names.scan(contents, state)
            return if (state < 0) FOUND else Optional.empty()
        }
    }

    private class Drawn(text: FormattedText) {
        val chars = StringBuilder()
        val styles = ArrayList<Style>()

        init {
            text.visitUnbounded({ style, contents ->
                StringDecomposer.iterateFormatted(contents, style) { _, charStyle, codePoint ->
                    chars.appendCodePoint(codePoint)
                    repeat(Character.charCount(codePoint)) { styles += charStyle }
                    true
                }
                Optional.empty<Unit>()
            }, Style.EMPTY)
        }

        fun appendTo(out: MutableList<FormattedText>, from: Int = 0, to: Int = chars.length, restyle: (Style) -> Style = { it }) {
            var start = from
            while (start < to) {
                var end = start + 1
                while (end < to && styles[end] == styles[start]) end++
                out += FormattedText.of(chars.substring(start, end), restyle(styles[start]))
                start = end
            }
        }
    }

    private const val SPAN = 'z' - '0' + 1

    private class Names(val byName: Map<String, Name>) {
        private val next: IntArray

        init {
            val goto = arrayListOf(IntArray(SPAN))
            val ends = arrayListOf(false)
            for (name in byName.keys) {
                var state = 0
                for (c in name) {
                    if (goto[state][c - '0'] == 0) {
                        goto[state][c - '0'] = goto.size
                        goto += IntArray(SPAN)
                        ends += false
                    }
                    state = goto[state][c - '0']
                }
                ends[state] = true
            }
            val fallback = IntArray(goto.size)
            val queue = ArrayDeque(goto[0].filter { it != 0 })
            while (queue.isNotEmpty()) {
                val state = queue.removeFirst()
                ends[state] = ends[state] || ends[fallback[state]]
                for (k in 0 until SPAN) {
                    val child = goto[state][k]
                    if (child == 0) goto[state][k] = goto[fallback[state]][k]
                    else {
                        fallback[child] = goto[fallback[state]][k]
                        queue += child
                    }
                }
            }
            next = IntArray(goto.size * SPAN) { goto[it / SPAN][it % SPAN].let { state -> if (ends[state]) -1 else state } }
        }

        fun scan(text: String, from: Int): Int {
            var state = from
            var i = 0
            while (i < text.length) {
                val c = text[i]
                if (c == '§') { i += 2; continue }
                state = if (c in '0'..'z') next[state * SPAN + (c - '0')] else 0
                if (state < 0) return -1
                i++
            }
            return state
        }
    }
}