package com.fourbasis.eventto.data.models

/** Tipos de evento oferecidos no cadastro. */
enum class EventType(val label: String) {
    WEDDING("Casamento"),
    BIRTHDAY("Aniversário"),
    CORPORATE("Corporativo"),
    GRADUATION("Formatura"),
    PARTY("Festa"),
    OTHER("Outro")
}

data class Guest(
    val id: String,
    val name: String,
    val confirmed: Boolean = false
)

data class Supplier(
    val id: String,
    val name: String,
    val category: String,
    val cost: Double
)

data class MenuItem(
    val id: String,
    val name: String,
    val course: String // Entrada, Prato principal, Sobremesa, Bebida
)

/**
 * Evento planejado pelo usuário. Reúne cardápio, fornecedores,
 * orçamento e lista de convidados em um só lugar.
 */
data class Event(
    val id: String,
    val ownerId: String,
    val name: String,
    val type: EventType,
    val date: String,          // dd/MM/aaaa
    val location: String,
    val budget: Double,
    val expectedGuests: Int,
    val notes: String = "",
    val guests: List<Guest> = emptyList(),
    val suppliers: List<Supplier> = emptyList(),
    val menu: List<MenuItem> = emptyList()
) {
    val spent: Double get() = suppliers.sumOf { it.cost }
    val confirmedGuests: Int get() = guests.count { it.confirmed }
    val budgetProgress: Float
        get() = if (budget <= 0) 0f else (spent / budget).toFloat().coerceIn(0f, 1f)
}
