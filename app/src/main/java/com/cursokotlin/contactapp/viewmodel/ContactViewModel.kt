package com.cursokotlin.contactapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.contactapp.data.ContactDao
import com.cursokotlin.contactapp.model.Contact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ContactViewModel(private val dao: ContactDao) : ViewModel() {

    val contacts: Flow<List<Contact>> = dao.getAllContacts()

    fun searchContacts(query: String): Flow<List<Contact>> {
        return dao.searchContacts(query)
    }

    fun getContactById(id: Int, onResult: (Contact?) -> Unit) {
        viewModelScope.launch {
            onResult(dao.getContactById(id))
        }
    }

    fun addContact(name: String, phone: String, email: String, photoUri: String) {
        viewModelScope.launch {
            dao.insertContact(Contact(name = name, phone = phone, email = email, photoUri = photoUri))
        }
    }

    fun updateContact(contact: Contact, newName: String, newPhone: String, newEmail: String) {
        viewModelScope.launch {
            dao.updateContact(contact.copy(name = newName, phone = newPhone, email = newEmail))
        }
    }

    fun deleteContact(contact: Contact) {
        viewModelScope.launch {
            dao.deleteContact(contact)
        }
    }
}