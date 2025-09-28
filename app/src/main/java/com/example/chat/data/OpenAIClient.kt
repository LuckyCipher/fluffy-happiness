package com.example.chat.data

import kotlinx.serialization.json.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources

class OpenAIClient(
    private val apiKeyProvider: () -> String,
    private val baseUrl: String,
    private val model: String
) {

    private val client = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .build()
    private val factory = EventSources.createFactory(client)

    private val json = Json { ignoreUnknownKeys = true }

    fun startChatStream(
        messages: List<Pair<String,String>>,
        onDelta: (String) -> Unit,
        onComplete: (String) -> Unit,
        onError: (Throwable) -> Unit
    ): EventSource {
        val req = Request.Builder()
            .url("$baseUrl/v1/responses")
            .addHeader("Authorization", "Bearer ${apiKeyProvider()}")
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "text/event-stream")
            .post(buildBody(messages).toRequestBody("application/json".toMediaType()))
            .build()

        val sb = StringBuilder()
        return factory.newEventSource(req, object: EventSourceListener() {
            override fun onEvent(es: EventSource, id: String?, type: String?, data: String) {
                try {
                    val obj = json.parseToJsonElement(data).jsonObject
                    val evtType = obj["type"]?.jsonPrimitive?.content ?: type.orEmpty()
                    when (evtType) {
                        "response.output_text.delta" -> {
                            val delta = obj["delta"]?.jsonPrimitive?.content ?: ""
                            if (delta.isNotEmpty()) {
                                sb.append(delta)
                                onDelta(delta)
                            }
                        }
                        "response.completed" -> {
                            onComplete(sb.toString())
                            es.cancel()
                        }
                    }
                } catch (t: Throwable) {
                    onError(t)
                }
            }
            override fun onFailure(es: EventSource, t: Throwable?, response: Response?) {
                val code = response?.code
                onError(t ?: RuntimeException("Stream failed${if (code!=null) ": HTTP $code" else ""}"))
            }
        })
    }

    private fun buildBody(messages: List<Pair<String,String>>): String {
        val arr = buildJsonArray {
            messages.forEach { (role, content) ->
                add(buildJsonObject {
                    put("role", role)
                    put("content", content)
                })
            }
        }
        val body = buildJsonObject {
            put("model", model)
            put("input", arr)
            put("stream", true)
        }
        return body.toString()
    }
}
