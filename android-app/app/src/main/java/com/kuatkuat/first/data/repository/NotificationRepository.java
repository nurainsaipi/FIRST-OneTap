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
import com.google.firebase.firestore.WriteBatch;
import com.kuatkuat.first.data.model.AppNotification;
import com.kuatkuat.first.utils.AppConfig;
import com.kuatkuat.first.utils.SampleData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificationRepository {

    public interface NotificationsCallback {
        void onSuccess(List<AppNotification> notifications);
        void onError(Exception e);
    }

    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private ListenerRegistration listenerRegistration;

    // In-memory cache for sample mode operations
    private static List<AppNotification> sampleCache = null;

    public NotificationRepository() {
        this.db = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
    }

    public void listenNotifications(NotificationsCallback callback) {
        if (AppConfig.USE_SAMPLE_DATA) {
            if (sampleCache == null) {
                sampleCache = new ArrayList<>(SampleData.getSampleNotifications());
            }
            List<AppNotification> visible = new ArrayList<>();
            for (AppNotification notif : sampleCache) {
                if (!notif.isDismissed()) {
                    visible.add(notif);
                }
            }
            callback.onSuccess(visible);
            return;
        }

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onSuccess(new ArrayList<>());
            return;
        }

        // Hard Rule: Filter in query without orderBy, sort on client.
        listenerRegistration = db.collection("notifications")
                .whereEqualTo("userUid", user.getUid())
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                        if (e != null) {
                            callback.onError(e);
                            return;
                        }

                        List<AppNotification> list = new ArrayList<>();
                        if (snapshots != null) {
                            for (QueryDocumentSnapshot doc : snapshots) {
                                AppNotification n = doc.toObject(AppNotification.class);
                                n.setId(doc.getId());
                                if (!n.isDismissed()) {
                                    list.add(n);
                                }
                            }
                        }

                        // Client-side sort by createdAt descending
                        Collections.sort(list, (a, b) -> {
                            if (a.getCreatedAt() == null || b.getCreatedAt() == null) return 0;
                            return b.getCreatedAt().compareTo(a.getCreatedAt());
                        });

                        callback.onSuccess(list);
                    }
                });
    }

    public void markAllRead(@Nullable Runnable onComplete) {
        if (AppConfig.USE_SAMPLE_DATA) {
            if (sampleCache != null) {
                for (AppNotification n : sampleCache) {
                    n.setRead(true);
                }
            }
            if (onComplete != null) onComplete.run();
            return;
        }

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        db.collection("notifications")
                .whereEqualTo("userUid", user.getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    WriteBatch batch = db.batch();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        batch.update(doc.getReference(), "isRead", true);
                    }
                    batch.commit().addOnCompleteListener(task -> {
                        if (onComplete != null) onComplete.run();
                    });
                });
    }

    public void markAsRead(String notificationId) {
        if (AppConfig.USE_SAMPLE_DATA) {
            if (sampleCache != null) {
                for (AppNotification n : sampleCache) {
                    if (n.getId().equals(notificationId)) {
                        n.setRead(true);
                        break;
                    }
                }
            }
            return;
        }

        if (notificationId != null) {
            db.collection("notifications").document(notificationId)
                    .update("isRead", true);
        }
    }

    public void dismiss(String notificationId, @Nullable Runnable onComplete) {
        if (AppConfig.USE_SAMPLE_DATA) {
            if (sampleCache != null) {
                for (AppNotification n : sampleCache) {
                    if (n.getId().equals(notificationId)) {
                        n.setDismissed(true);
                        break;
                    }
                }
            }
            if (onComplete != null) onComplete.run();
            return;
        }

        if (notificationId != null) {
            db.collection("notifications").document(notificationId)
                    .update("dismissed", true)
                    .addOnCompleteListener(task -> {
                        if (onComplete != null) onComplete.run();
                    });
        }
    }

    public void removeListener() {
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
    }
}
