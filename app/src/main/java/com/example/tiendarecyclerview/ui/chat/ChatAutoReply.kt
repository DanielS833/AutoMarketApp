package com.example.tiendarecyclerview.ui.chat

import kotlin.random.Random

object ChatAutoReply {

    private val generic = listOf(
        "¡Buenas! Ahora mismo no puedo contestar, pero lo veo en un rato.",
        "Sigue disponible, sí.",
        "¿Qué quieres saber exactamente?",
        "Pásame tu horario y lo vemos.",
        "Si te interesa de verdad, hablamos por aquí sin problema."
    )

    fun pick(userText: String): String {
        val lower = userText.lowercase()
        return when {
            "precio" in lower || "€" in lower -> "El precio está en el anuncio. Si vienes a verlo, se puede hablar un poco."
            "rebaja" in lower || "negoci" in lower -> "Algo se puede negociar, pero sin magia."
            "km" in lower || "kilomet" in lower -> "Los kilómetros son los del anuncio. Está bastante cuidado."
            "hola" in lower || "buenas" in lower -> "¡Buenas! Dime."
            else -> generic[Random.nextInt(generic.size)]
        }
    }
}