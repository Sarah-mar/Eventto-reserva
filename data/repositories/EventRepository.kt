package com.fourbasis.eventto.data.repositories

import com.fourbasis.eventto.data.models.Event
import com.fourbasis.eventto.data.models.EventType
import com.fourbasis.eventto.data.models.Guest
import com.fourbasis.eventto.data.models.MenuItem
import com.fourbasis.eventto.data.models.Supplier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Fonte de dados dos eventos, mantida em memória.
 * Pode ser substituída por Room ou uma API sem alterar as telas.
 */
object EventRepository {

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()

    fun eventsFor(userId: String): List<Event> =
        _events.value.filter { it.ownerId == userId }

    fun addEvent(
        ownerId: String,
        name: String,
        type: EventType,
        date: String,
        location: String,
        budget: Double,
        expectedGuests: Int,
        notes: String
    ): Event {
        val event = Event(
            id = UUID.randomUUID().toString(),
            ownerId = ownerId,
            name = name.trim(),
            type = type,
            date = date.trim(),
            location = location.trim(),
            budget = budget,
            expectedGuests = expectedGuests,
            notes = notes.trim()
        )
        _events.update { it + event }
        return event
    }

    fun deleteEvent(id: String) {
        _events.update { list -> list.filterNot { it.id == id } }
    }

    fun addGuest(eventId: String, name: String) = edit(eventId) {
        it.copy(guests = it.guests + Guest(UUID.randomUUID().toString(), name.trim()))
    }

    fun toggleGuest(eventId: String, guestId: String) = edit(eventId) { e ->
        e.copy(guests = e.guests.map { if (it.id == guestId) it.copy(confirmed = !it.confirmed) else it })
    }

    fun addSupplier(eventId: String, name: String, category: String, cost: Double) = edit(eventId) {
        it.copy(suppliers = it.suppliers + Supplier(UUID.randomUUID().toString(), name.trim(), category.trim(), cost))
    }

    fun addMenuItem(eventId: String, name: String, course: String) = edit(eventId) {
        it.copy(menu = it.menu + MenuItem(UUID.randomUUID().toString(), name.trim(), course))
    }

    private fun edit(eventId: String, transform: (Event) -> Event) {
        _events.update { list -> list.map { if (it.id == eventId) transform(it) else it } }
    }
}
