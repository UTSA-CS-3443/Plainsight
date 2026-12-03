
package edu.utsa.cs3443.plainsight.brandon;

import java.util.ArrayList;

public class ContactService {

    private final ArrayList<Contact> contacts;

    public ContactService() {
        contacts = new ArrayList<>();
    }

    // Add a contact if the username is not already in the list
    public boolean addContact(Contact contact) {
        if (contact == null || contact.getUsername() == null) {
            return false;
        }

        if (findContact(contact.getUsername()) != null) {
            return false;
        }

        contacts.add(contact);
        return true;
    }

    // Remove a contact by username
    public boolean removeContact(String username) {
        Contact contact = findContact(username);

        if (contact != null) {
            contacts.remove(contact);
            return true;
        }

        return false;
    }

    // Search for a contact by username
    public Contact findContact(String username) {
        if (username == null) {
            return null;
        }

        for (Contact contact : contacts) {
            if (contact.getUsername().equalsIgnoreCase(username)) {
                return contact;
            }
        }

        return null;
    }

    // Return a copy of the contacts list
    public ArrayList<Contact> getContacts() {
        return new ArrayList<>(contacts);
    }

    // Update a contact's online status
    public boolean updateOnlineStatus(String username, boolean online) {
        Contact contact = findContact(username);

        if (contact != null) {
            contact.setOnline(online);
            return true;
        }

        return false;
    }
}
