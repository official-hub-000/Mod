package com.modstudio.app.patcher

import org.mozilla.javascript.BaseFunction
import org.mozilla.javascript.ClassShutter
import org.mozilla.javascript.Context
import org.mozilla.javascript.ContextFactory
import org.mozilla.javascript.Function
import org.mozilla.javascript.RhinoException
import org.mozilla.javascript.Scriptable
import org.mozilla.javascript.ScriptableObject
import java.security.MessageDigest

/** Evaluates user modules in a restricted Rhino context with no Java class access. */
object ScriptRuntime {
    private const val MAX_INSTRUCTIONS = 250_000
    private const val OBSERVER_THRESHOLD = 10_000

    private class LimitedContext(factory: ContextFactory) : Context(factory) {
        var instructions = 0
    }

    private class InstructionLimit : Error("Module exceeded the instruction limit")

    private val contextFactory = object : ContextFactory() {
        override fun makeContext(): Context = LimitedContext(this).apply {
            optimizationLevel = -1
            languageVersion = Context.VERSION_ES6
            setClassShutter(ClassShutter { false })
            instructionObserverThreshold = OBSERVER_THRESHOLD
        }

        override fun observeInstructionCount(cx: Context, count: Int) {
            val limited = cx as LimitedContext
            limited.instructions += count
            if (limited.instructions > MAX_INSTRUCTIONS) throw InstructionLimit()
        }
    }

    fun execute(module: ScriptModule, state: ScriptApkState) {
        require(module.source.isNotBlank()) { "Module ${module.id} has an empty script" }
        require(module.source.toByteArray(Charsets.UTF_8).size <= com.modstudio.app.model.CustomModule.MAX_SCRIPT_BYTES) {
            "Module ${module.id} script is too large"
        }
        val cx = contextFactory.enterContext()
        try {
            cx.optimizationLevel = -1
            cx.languageVersion = Context.VERSION_ES6
            cx.instructionObserverThreshold = OBSERVER_THRESHOLD
            val scope = cx.initSafeStandardObjects()
            val api = cx.newObject(scope) as ScriptableObject

            fun bind(name: String, body: (Context, Scriptable, Array<out Any?>?) -> Any?) {
                ScriptableObject.putProperty(api, name, object : BaseFunction() {
                    override fun call(
                        cx: Context,
                        scope: Scriptable,
                        thisObj: Scriptable,
                        args: Array<out Any?>?,
                    ): Any? = body(cx, scope, args)
                })
            }

            bind("list") { cx, _, _ -> cx.newArray(scope, state.entryNames.toTypedArray()) }
            bind("has") { _, _, args -> state.has(stringArg(args, 0, "entry name")) }
            bind("readBase64") { _, _, args -> state.read(stringArg(args, 0, "entry name")).toBase64String() }
            bind("readText") { _, _, args -> state.readText(stringArg(args, 0, "entry name")) }
            bind("writeBase64") { _, _, args ->
                state.write(
                    stringArg(args, 0, "entry name"),
                    stringArg(args, 1, "base64 data").base64ToBytes(),
                )
                null
            }
            bind("writeText") { _, _, args ->
                state.writeText(stringArg(args, 0, "entry name"), stringArg(args, 1, "text"))
                null
            }
            bind("addBase64") { _, _, args ->
                state.write(
                    stringArg(args, 0, "entry name"),
                    stringArg(args, 1, "base64 data").base64ToBytes(),
                )
                null
            }
            bind("addText") { _, _, args ->
                state.writeText(stringArg(args, 0, "entry name"), stringArg(args, 1, "text"))
                null
            }
            bind("delete") { _, _, args ->
                state.delete(stringArg(args, 0, "entry name"))
                null
            }
            bind("rename") { _, _, args ->
                val from = stringArg(args, 0, "old entry name")
                val to = stringArg(args, 1, "new entry name")
                val bytes = state.read(from)
                state.write(to, bytes)
                state.delete(from)
                null
            }
            bind("replaceHex") { _, _, args ->
                state.replaceHex(
                    name = stringArg(args, 0, "entry name"),
                    searchHex = stringArg(args, 1, "search hex"),
                    replacementHex = stringArg(args, 2, "replacement hex"),
                    replaceAll = args?.getOrNull(3) as? Boolean ?: false,
                )
                null
            }
            bind("sha256") { _, _, args ->
                MessageDigest.getInstance("SHA-256")
                    .digest(state.read(stringArg(args, 0, "entry name")))
                    .joinToString("") { "%02x".format(it) }
            }
            bind("copy") { _, _, args ->
                val from = stringArg(args, 0, "source entry name")
                val to = stringArg(args, 1, "destination entry name")
                state.write(to, state.read(from))
                null
            }
            bind("replaceText") { _, _, args ->
                state.replaceText(
                    name = stringArg(args, 0, "entry name"),
                    search = stringArg(args, 1, "search text"),
                    replacement = stringArg(args, 2, "replacement text"),
                    replaceAll = args?.getOrNull(3) as? Boolean ?: false,
                )
                null
            }
            bind("findHex") { cx, _, args ->
                val offsets = state.findHex(
                    stringArg(args, 0, "entry name"),
                    stringArg(args, 1, "search hex"),
                )
                cx.newArray(scope, offsets.map { it.toDouble() }.toTypedArray())
            }
            bind("textToHex") { _, _, args ->
                stringArg(args, 0, "text").toByteArray(Charsets.UTF_8)
                    .joinToString("") { "%02x".format(it) }
            }
            bind("hexToText") { _, _, args ->
                String(stringArg(args, 0, "hex").chunked(2).map { it.toInt(16).toByte() }.toByteArray(), Charsets.UTF_8)
            }
            bind("hexToBase64") { _, _, args ->
                stringArg(args, 0, "hex").chunked(2).map { it.toInt(16).toByte() }.toByteArray().toBase64String()
            }
            bind("base64ToHex") { _, _, args ->
                stringArg(args, 0, "base64").base64ToBytes().joinToString("") { "%02x".format(it) }
            }
            bind("info") { cx, _, args ->
                val info = state.info(stringArg(args, 0, "entry name"))
                val result = cx.newObject(scope)
                ScriptableObject.putProperty(result, "name", info.name)
                ScriptableObject.putProperty(result, "size", info.size.toDouble())
                ScriptableObject.putProperty(result, "compressedSize", info.compressedSize.toDouble())
                ScriptableObject.putProperty(result, "method", info.method.toDouble())
                ScriptableObject.putProperty(result, "crc", info.crc.toDouble())
                result
            }
            bind("apiVersion") { _, _, _ -> 1 }

            val script = compile(cx, module)
            script.exec(cx, scope)
            val apply = ScriptableObject.getProperty(scope, "apply") as? Function
                ?: error("Module ${module.id} must define function apply(api)")
            apply.call(cx, scope, scope, arrayOf(api))
        } catch (error: RhinoException) {
            throw IllegalArgumentException("Module ${module.id}: ${describe(error)}", error)
        } catch (error: IllegalArgumentException) {
            val detail = error.message ?: buildString {
                append(error.javaClass.simpleName)
                append(" at ")
                append(
                    error.stackTraceToString().lineSequence()
                        .firstOrNull { it.contains("at com.modstudio") }?.trim().orEmpty(),
                )
            }
            throw IllegalArgumentException("Module ${module.id}: $detail", error)
        } catch (error: Throwable) {
            throw IllegalArgumentException("Module ${module.id}: ${error.message ?: error.javaClass.simpleName}", error)
        } finally {
            Context.exit()
        }
    }

    /** Compiles a script without running it, for the editor's Check script action. */
    fun validate(module: ScriptModule) {
        require(module.source.isNotBlank()) { "Script must not be empty" }
        require(module.source.toByteArray(Charsets.UTF_8).size <= com.modstudio.app.model.CustomModule.MAX_SCRIPT_BYTES) {
            "Script must be at most 256 KiB"
        }
        val cx = contextFactory.enterContext()
        try {
            cx.optimizationLevel = -1
            cx.languageVersion = Context.VERSION_ES6
            cx.instructionObserverThreshold = OBSERVER_THRESHOLD
            compile(cx, module)
        } catch (error: RhinoException) {
            throw IllegalArgumentException(describe(error), error)
        } finally {
            Context.exit()
        }
    }

    private fun compile(cx: Context, module: ScriptModule): org.mozilla.javascript.Script =
        cx.compileString(module.source, module.id, 1, null)

    private fun describe(error: RhinoException): String =
        error.details()?.takeIf { it.isNotBlank() } ?: error.toString()

    private fun stringArg(args: Array<out Any?>?, index: Int, label: String): String =
        args?.getOrNull(index) as? String ?: error("Argument ${index + 1} must be a $label")
}
