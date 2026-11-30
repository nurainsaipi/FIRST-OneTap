package com.kuatkuat.first.data.repository;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.kuatkuat.first.data.model.EmergencyContact;
import com.kuatkuat.first.data.model.User;
import com.kuatkuat.first.utils.AppConfig;
import com.kuatkuat.first.utils.SampleData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ProfileRepository {

    public interface ProfileCallback {
        void onSuccess(User user);
        void onError(Exception e);
    }

    public interface ContactsCallback {
        void onSuccess(List<EmergencyContact> contacts);
        void onError(Exception e);
    }

    public interface ActionCallback {
        void onSuccess();
        void onError(Exception e);
    }

    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private ListenerRegistration contactsRegistration;

    private static List<EmergencyContact> sampleContactsCache = null;

    public ProfileRepository() {
        this.db = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
    }

    public void getUserProfile(ProfileCallback callback) {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            callback.onError(new Exception("No authenticated user"));
            return;
        }

        db.collection("users").document(currentUser.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc != null && doc.exists()) {
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            user.setUid(doc.getId());
                            callback.onSuccess(user);
                            return;
                        }
                    }
                    // Fallback to user from auth without dummy mock names
                    String displayName = currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()
                            ? currentUser.getDisplayName()
                            : (currentUser.getEmail() != null ? currentUser.getEmail().split("@")[0] : "Warga");
                    String email = currentUser.getEmail() != null ? currentUser.getEmail() : "";
                    String phone = currentUser.getPhoneNumber() != null ? currentUser.getPhoneNumber() : "";
                    User fallback = new User(
                            currentUser.getUid(),
                            displayName,
                            email,
                            phone,
                            "+62",
                            "citizen",
                            System.currentTimeMillis(),
                            "",
                            "-"
                    );
                    callback.onSuccess(fallback);
                })
                .addOnFailureListener(callback::onError);
    }

    public void updateUserProfile(Map<String, Object> fields, ActionCallback callback) {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            callback.onError(new Exception("No authenticated user"));
            return;
        }

        db.collection("users").document(currentUser.getUid())
                .set(fields, SetOptions.merge())
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(callback::onError);
    }

    public void listenEmergencyContacts(ContactsCallback callback) {
        if (AppConfig.USE_SAMPLE_DATA) {
            if (sampleContactsCache == null) {
                sampleContactsCache = new ArrayList<>(SampleData.getSampleEmergencyContacts());
            }
            callback.onSuccess(new ArrayList<>(sampleContactsCache));
            return;
        }

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            callback.onSuccess(new ArrayList<>());
            return;
        }

        contactsRegistration = db.collection("users").document(currentUser.getUid())
                .collection("emergency_contacts")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                        if (e != null) {
                            callback.onError(e);
                            return;
                        }

                        List<EmergencyContact> list = new ArrayList<>();
                        if (snapshots != null) {
                            for (QueryDocumentSnapshot doc : snapshots) {
                                EmergencyContact c = doc.toObject(EmergencyContact.class);
                                c.setId(doc.getId());
                                list.add(c);
                            }
                        }
                        callback.onSuccess(list);
                    }
                });
    }

    public void addEmergencyContact(EmergencyContact contact, ActionCallback callback) {
        if (AppConfig.USE_SAMPLE_DATA) {
            if (sampleContactsCache == null) {
                sampleContactsCache = new ArrayList<>(SampleData.getSampleEmergencyContacts());
            }
            contact.setId("contact-" + (sampleContactsCache.size() + 1));
            sampleContactsCache.add(contact);
            callback.onSuccess();
            return;
        }

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            callback.onError(new Exception("No authenticated user"));
            return;
        }

        db.collection("users").document(currentUser.getUid())
                .collection("emergency_contacts")
                .add(contact.toMap())
                .addOnSuccessListener(docRef -> callback.onSuccess())
                .addOnFailureListener(callback::onError);
    }

    public void deleteEmergencyContact(String contactId, ActionCallback callback) {
        if (AppConfig.USE_SAMPLE_DATA) {
            if (sampleContactsCache != null) {
                for (int i = 0; i < sampleContactsCache.size(); i++) {
                    if (sampleContactsCache.get(i).getId().equals(contactId)) {
                        sampleContactsCache.remove(i);
                        break;
                    }
                }
            }
            callback.onSuccess();
            return;
        }

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            callback.onError(new Exception("No authenticated user"));
            return;
        }

        db.collection("users").document(currentUser.getUid())
                .collection("emergency_contacts")
                .document(contactId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(callback::onError);
    }

    public void removeListener() {
        if (contactsRegistration != null) {
            contactsRegistration.remove();
            contactsRegistration = null;
        }
    }
}
