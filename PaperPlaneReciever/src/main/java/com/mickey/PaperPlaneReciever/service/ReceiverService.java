package com.mickey.PaperPlaneReciever.service;

import com.mickey.PaperPlaneReciever.entity.Email;
import jakarta.annotation.PostConstruct;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMultipart;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@Service
public class ReceiverService {
    private final List<Email> emailList = new ArrayList<>();
    @Value("${EMAIL}")
    private String email;
    @Value("${PASSWORD}")
    private String password;
    private int lastMessageCount = - 1;
    private boolean initialFetch = false;

    @PostConstruct
    public void initialMails() {
        fetchInitialInbox();
    }

    private Store connectToGmail() throws MessagingException {
        Properties prop = new Properties();

        prop.put("mail.store.protocol", "imap");
        prop.put("mail.imaps.host", "imap.gmail.com");
        prop.put("mail.imaps.port", "993");
        prop.put("mail.imaps.ssl.enable", "true");
        Session session = Session.getInstance(prop);

        Store store = session.getStore("imaps");
        store.connect("imap.gmail.com", email, password);

        return store;
    }

    private void fetchInitialInbox() {

        Store store = null;
        Folder folder = null;
        try {
            store = connectToGmail();
            folder = store.getFolder("INBOX");
            folder.open(Folder.READ_ONLY);
            int totalMessages = folder.getMessageCount();
            int start = Math.max(1, totalMessages - 9);
            Message[] messages;
            if (totalMessages == 0) {
                messages = new Message[0];
            } else {
                messages = folder.getMessages(start, totalMessages);
            }
            emailList.clear();
            List<Email> initialEmails = extractEmails(messages);

            for (int i = initialEmails.size() - 1; i >= 0; i--) {
                emailList.add(initialEmails.get(i));
            }
            lastMessageCount = totalMessages;
            initialFetch = true;
            System.out.println("Inbox initialized: " + emailList.size());
        } catch (Exception e) {
            System.out.println("Error fetching inbox: " + e.getMessage());
        } finally {
            closeResources(folder, store);
        }
    }

    public List<Email> getInboxEmails() {
        return new ArrayList<>(emailList);
    }

    public List<Email> getSentEmails() {
        return fetchFolderEmails("[Gmail]/Sent Mail");
    }

    public List<Email> getTrashEmails() {
        return fetchFolderEmails("[Gmail]/Trash");
    }

    private List<Email> fetchFolderEmails(String folderName) {
        List<Email> emails = new ArrayList<>();
        Store store = null;
        Folder folder = null;
        try {
            store = connectToGmail();
            folder = store.getFolder(folderName);
            if (! folder.exists()) {
                System.out.println("Folder not found: " + folderName);
                return emails;
            }
            folder.open(Folder.READ_ONLY);
            int totalMessages = folder.getMessageCount();
            int start = Math.max(1, totalMessages - 9);
            if (totalMessages > 0) {
                Message[] messages = folder.getMessages(start, totalMessages);
                emails.addAll(extractEmails(messages));
            }
        } catch (Exception e) {
            System.out.println("Error fetching " + folderName + ": " + e.getMessage());
        } finally {
            closeResources(folder, store);
        }
        return emails;
    }

    //    @Scheduled(fixedRate = 5000)
    @Scheduled(cron = "*/10 * * * * *")
    public void newlyReceivedMails() {
        if (! initialFetch) {
            fetchInitialInbox();
            return;
        }
        Store store = null;
        Folder folder = null;
        try {
            store = connectToGmail();
            folder = store.getFolder("INBOX");
            folder.open(Folder.READ_ONLY);
            int currentMailCount = folder.getMessageCount();
            if (currentMailCount > lastMessageCount) {
                Message[] newMessages = folder.getMessages(lastMessageCount + 1, currentMailCount);
                List<Email> newEmails = extractEmails(newMessages);
                for (Email newEmail : newEmails) {
                    emailList.addFirst(newEmail);
                }
                lastMessageCount = currentMailCount;
                System.out.println("New emails received: " + newEmails.size());
            } else {
                System.out.println("No new emails found");
            }
        } catch (Exception e) {
            System.out.println("Error checking new emails: " + e.getMessage());
        } finally {
            closeResources(folder, store);
        }
    }

    private List<Email> extractEmails(Message[] messages) throws MessagingException {
        List<Email> emails = new ArrayList<>();
        for (Message message : messages) {
            Email newEmail = new Email();
            newEmail.setFrom(InternetAddress.toString(message.getFrom()));
            newEmail.setSubject(message.getSubject());
            newEmail.setReceivedDate(message.getReceivedDate());
            newEmail.setContent(getMessageFromContent(message));
            emails.add(newEmail);
        }
        return emails;
    }


    private String getMessageFromContent(Message message) {
        try {
            if (message.isMimeType("text/plain")) {
                return message.getContent().toString();
            }
            if (message.isMimeType("multipart/*")) {
                MimeMultipart mimeMultipart = (MimeMultipart) message.getContent();
                StringBuilder builder = new StringBuilder();
                for (int i = 0; i < mimeMultipart.getCount(); i++) {
                    BodyPart bodyPart = mimeMultipart.getBodyPart(i);
                    if (bodyPart.isMimeType("text/plain")) {
                        builder.append(bodyPart.getContent());
                    }
                }
                return builder.toString();
            }
        } catch (Exception e) {
            System.out.println("Error fetching mail content: " + e.getMessage());
        }
        return "no-content";
    }

    private void closeResources(Folder folder, Store store) {
        try {
            if (folder != null && folder.isOpen()) {
                folder.close(false);
            }
        } catch (MessagingException e) {
            System.out.println("Error closing folder: " + e.getMessage());
        }
        try {
            if (store != null && store.isConnected()) {
                store.close();
            }
        } catch (MessagingException e) {
            System.out.println("Error closing Gmail connection: " + e.getMessage());
        }
    }

}
