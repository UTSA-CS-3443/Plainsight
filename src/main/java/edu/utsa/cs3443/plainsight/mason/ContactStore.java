package edu.utsa.cs3443.plainsight.mason;

import edu.utsa.cs3443.plainsight.brandon.Contact;
import edu.utsa.cs3443.plainsight.brandon.ContactService;

import java.util.*;

/**
 * Integration helper: keep Brandon's contacts separately for each local user.
 */
public class ContactStore {
    public ContactService load(String username) {
        ContactService service = new ContactService();
        List<List<String>> rows = CsvFiles.read(CsvFiles.dataFile("friends").resolve(username + ".csv"));
        for (int i = 1; i < rows.size(); i++)
            if (!rows.get(i).isEmpty()) service.addContact(new Contact(rows.get(i).getFirst(), false));
        return service;
    }

    public void save(String username, ContactService service) {
        List<List<String>> rows = new ArrayList<>();
        rows.add(List.of("username"));
        for (Contact contact : service.getContacts()) rows.add(List.of(contact.getUsername()));
        CsvFiles.write(CsvFiles.dataFile("friends").resolve(username + ".csv"), rows);
    }
}
