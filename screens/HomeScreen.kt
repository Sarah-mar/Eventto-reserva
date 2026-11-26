package com.fourbasis.eventto.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fourbasis.eventto.data.models.Event
import com.fourbasis.eventto.data.repositories.AuthRepository
import com.fourbasis.eventto.data.repositories.EventRepository
import java.text.NumberFormat
import java.util.Locale

private val currency: NumberFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCreateEvent: () -> Unit,
    onLogout: () -> Unit
) {
    val user by AuthRepository.currentUser.collectAsState()
    val allEvents by EventRepository.events.collectAsState()
    val events = remember(allEvents, user) { allEvents.filter { it.ownerId == user?.id } }
    var pendingDelete by remember { mutableStateOf<Event?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { BrandLogo() },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sair")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateEvent,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Novo evento") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                val firstName = user?.name?.substringBefore(" ").orEmpty()
                Text(
                    "Olá, $firstName",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Seu evento, do primeiro plano ao último detalhe.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
            }

            if (events.isEmpty()) {
                item { EmptyState(onCreateEvent) }
            } else {
                item { SummaryRow(events) }
                items(events, key = { it.id }) { event ->
                    EventCard(event = event, onDelete = { pendingDelete = event })
                }
            }
        }
    }

    pendingDelete?.let { event ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Excluir evento?") },
            text = { Text("\"${event.name}\" e todos os seus dados serão removidos.") },
            confirmButton = {
                TextButton(onClick = {
                    EventRepository.deleteEvent(event.id)
                    pendingDelete = null
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun EmptyState(onCreateEvent: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("✨", style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(8.dp))
            Text("Nenhum evento ainda", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                "Organize cardápio, fornecedores, orçamento e convidados em um só lugar.",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = onCreateEvent) { Text("Planejar meu primeiro evento") }
        }
    }
}

@Composable
private fun SummaryRow(events: List<Event>) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        StatTile("Eventos", events.size.toString(), Modifier.weight(1f))
        StatTile("Convidados", events.sumOf { it.guests.size }.toString(), Modifier.weight(1f))
        StatTile("Fornecedores", events.sumOf { it.suppliers.size }.toString(), Modifier.weight(1f))
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EventCard(event: Event, onDelete: () -> Unit) {
    var expanded by rememberSaveable(event.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            Modifier
                .clickable { expanded = !expanded }
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        event.type.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        event.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(6.dp))
            InfoLine(Icons.Filled.DateRange, event.date)
            InfoLine(Icons.Filled.Place, event.location)

            Spacer(Modifier.height(14.dp))
            Row {
                Text("Orçamento", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(
                    "${currency.format(event.spent)} de ${currency.format(event.budget)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { event.budgetProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = if (event.spent > event.budget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "${event.confirmedGuests} de ${event.expectedGuests} convidados confirmados",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (expanded) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                EventPlanner(event)
            } else {
                Text(
                    "Toque para planejar os detalhes",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoLine(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Abas de planejamento: convidados, fornecedores e cardápio. */
@Composable
private fun EventPlanner(event: Event) {
    var tab by rememberSaveable(event.id) { mutableIntStateOf(0) }
    val tabs = listOf("Convidados", "Fornecedores", "Cardápio")

    TabRow(
        selectedTabIndex = tab,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.padding(top = 4.dp)
    ) {
        tabs.forEachIndexed { i, title ->
            Tab(selected = tab == i, onClick = { tab = i }, text = { Text(title, maxLines = 1) })
        }
    }
    Spacer(Modifier.height(10.dp))

    when (tab) {
        0 -> {
            event.guests.forEach { guest ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { EventRepository.toggleGuest(event.id, guest.id) }
                        .padding(vertical = 6.dp)
                ) {
                    if (guest.confirmed) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Confirmado", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    } else {
                        Box(
                            Modifier
                                .size(20.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(guest.name, modifier = Modifier.weight(1f))
                    Text(
                        if (guest.confirmed) "Confirmado" else "Pendente",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            QuickAdd(placeholder = "Nome do convidado") { EventRepository.addGuest(event.id, it) }
        }

        1 -> {
            event.suppliers.forEach { s ->
                Row(Modifier.padding(vertical = 6.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(s.name)
                        Text(s.category, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(currency.format(s.cost), style = MaterialTheme.typography.bodyMedium)
                }
            }
            SupplierAdd { name, category, cost -> EventRepository.addSupplier(event.id, name, category, cost) }
        }

        else -> {
            val courses = listOf("Entrada", "Prato principal", "Sobremesa", "Bebida")
            var course by rememberSaveable { mutableStateOf(courses[1]) }
            courses.forEach { c ->
                val items = event.menu.filter { it.course == c }
                if (items.isNotEmpty()) {
                    Text(c, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
                    items.forEach { Text("• ${it.name}", modifier = Modifier.padding(start = 8.dp, top = 2.dp)) }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .horizontalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                courses.forEach { c ->
                    androidx.compose.material3.FilterChip(
                        selected = course == c,
                        onClick = { course = c },
                        label = { Text(c, style = MaterialTheme.typography.bodyMedium, maxLines = 1) }
                    )
                }
            }
            QuickAdd(placeholder = "Item do cardápio") { EventRepository.addMenuItem(event.id, it, course) }
        }
    }
}

@Composable
private fun QuickAdd(placeholder: String, onAdd: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text(placeholder) },
            singleLine = true,
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.medium
        )
        IconButton(
            onClick = { if (text.isNotBlank()) { onAdd(text); text = "" } },
            enabled = text.isNotBlank()
        ) { Icon(Icons.Filled.Add, contentDescription = "Adicionar") }
    }
}

@Composable
private fun SupplierAdd(onAdd: (String, String, Double) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var cost by rememberSaveable { mutableStateOf("") }
    val costValue = cost.replace(",", ".").toDoubleOrNull()
    val valid = name.isNotBlank() && costValue != null

    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
        OutlinedTextField(
            value = name, onValueChange = { name = it },
            placeholder = { Text("Fornecedor") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = category, onValueChange = { category = it },
                placeholder = { Text("Categoria") }, singleLine = true,
                modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.medium
            )
            OutlinedTextField(
                value = cost, onValueChange = { v -> cost = v.filter { it.isDigit() || it == ',' || it == '.' } },
                placeholder = { Text("Valor") }, prefix = { Text("R$ ") }, singleLine = true,
                modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.medium,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                )
            )
            IconButton(
                onClick = {
                    onAdd(name, category.ifBlank { "Geral" }, costValue ?: 0.0)
                    name = ""; category = ""; cost = ""
                },
                enabled = valid
            ) { Icon(Icons.Filled.Add, contentDescription = "Adicionar") }
        }
    }
}
