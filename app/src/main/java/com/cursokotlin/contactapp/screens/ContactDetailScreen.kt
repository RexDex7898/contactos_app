package com.cursokotlin.contactapp.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Call
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.cursokotlin.contactapp.model.Contact
import com.cursokotlin.contactapp.viewmodel.ContactViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(
    navController: NavController,
    viewModel: ContactViewModel,
    contactId: Int
) {
    // Obtenemos el contexto actual para poder lanzar los Intents de llamada/correo
    val context = LocalContext.current
    var contact by remember { mutableStateOf<Contact?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(contactId) {
        viewModel.getContactById(contactId) { result ->
            contact = result
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar contacto") },
            text = { Text("¿Estás seguro de que deseas eliminar este contacto?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        contact?.let { viewModel.deleteContact(it) }
                        showDeleteDialog = false
                        navController.popBackStack()
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("edit/$contactId") }) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        contact?.let { currentContact ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // Lógica de la imagen (igual que antes)
                if (currentContact.photoUri.isNotEmpty() && currentContact.photoUri != "null") {
                    AsyncImage(
                        model = currentContact.photoUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(150.dp)
                            .clip(CircleShape)
                    )
                } else {
                    val contactInitial = if (currentContact.name.isNotBlank()) {
                        currentContact.name.take(1).uppercase()
                    } else {
                        "?"
                    }

                    Surface(
                        modifier = Modifier.size(150.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = contactInitial,
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = currentContact.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(24.dp))

                // --- NUEVA SECCIÓN: BOTONES DE ACCIÓN RÁPIDA ---
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Botón de Llamar
                    FilledTonalIconButton(
                        onClick = {
                            // Lanza el marcador telefónico con el número precargado
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:${currentContact.phone}")
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Llamar")
                    }

                    // Botón de Correo (Solo se muestra si tiene email)
                    if (currentContact.email.isNotBlank()) {
                        Spacer(modifier = Modifier.width(24.dp))
                        FilledTonalIconButton(
                            onClick = {
                                // Abre la app de correo con el destinatario precargado
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:${currentContact.email}")
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(Icons.Default.Email, contentDescription = "Enviar correo")
                        }
                    }
                }
                // -------------------------------------------------

                Spacer(modifier = Modifier.height(32.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phone, contentDescription = null)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(text = currentContact.phone, style = MaterialTheme.typography.bodyLarge)
                                Text(text = "Móvil", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        if (currentContact.email.isNotBlank()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Email, contentDescription = null)
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(text = currentContact.email, style = MaterialTheme.typography.bodyLarge)
                                    Text(text = "Trabajo", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}