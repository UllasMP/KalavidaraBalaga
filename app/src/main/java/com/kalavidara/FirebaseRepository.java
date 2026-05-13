package com.kalavidara;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseRepository {

    public interface OperationCallback {
        void onSuccess();
        void onError(@NonNull String message);
    }

    public interface DataCallback<T> {
        void onSuccess(@Nullable T data);
        void onError(@NonNull String message);
    }

    public static class UserProfile {
        public final String username;
        public final String address;
        public final String phone;
        public final String email;

        public UserProfile(String username, String address, String phone, String email) {
            this.username = username;
            this.address = address;
            this.phone = phone;
            this.email = email;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> data = new HashMap<>();
            data.put("username", username);
            data.put("address", address);
            data.put("phone", phone);
            data.put("email", email);
            data.put("updatedAt", FieldValue.serverTimestamp());
            return data;
        }
    }

    public static class ArtistProfile {
        public final String name;
        public final String category;
        public final String district;
        public final String phone;
        public final int members;
        public final boolean ownSound;
        public final String instruments;
        public final String serviceArea;
        public final ArrayList<String> galleryUrls;
        public final String bio;

        public ArtistProfile(String name, String category, String district, String phone, int members,
                             boolean ownSound, String instruments, String serviceArea,
                             ArrayList<String> galleryUrls, String bio) {
            this.name = name;
            this.category = category;
            this.district = district;
            this.phone = phone;
            this.members = members;
            this.ownSound = ownSound;
            this.instruments = instruments;
            this.serviceArea = serviceArea;
            this.galleryUrls = galleryUrls;
            this.bio = bio;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> data = new HashMap<>();
            data.put("hasProfile", true);
            data.put("name", name);
            data.put("category", category);
            data.put("district", district);
            data.put("phone", phone);
            data.put("members", members);
            data.put("ownSound", ownSound);
            data.put("instruments", instruments);
            data.put("serviceArea", serviceArea);
            data.put("galleryUrls", galleryUrls);
            data.put("bio", bio);
            data.put("updatedAt", FieldValue.serverTimestamp());
            return data;
        }
    }

    public static class BookingRecord {
        public final String eventName;
        public final String eventDate;
        public final String location;
        public final String district;
        public final String artType;
        public final String contactName;
        public final String phone;

        public BookingRecord(String eventName, String eventDate, String location, String district,
                             String artType, String contactName, String phone) {
            this.eventName = eventName;
            this.eventDate = eventDate;
            this.location = location;
            this.district = district;
            this.artType = artType;
            this.contactName = contactName;
            this.phone = phone;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> data = new HashMap<>();
            data.put("eventName", eventName);
            data.put("eventDate", eventDate);
            data.put("location", location);
            data.put("district", district);
            data.put("artType", artType);
            data.put("contactName", contactName);
            data.put("phone", phone);
            data.put("createdAt", Timestamp.now());
            return data;
        }
    }

    private final FirebaseAuth auth;
    private final FirebaseFirestore firestore;

    public FirebaseRepository() {
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    @Nullable
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public void signOut() {
        auth.signOut();
    }

    public void registerUser(String email, String password, UserProfile profile, OperationCallback callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        callback.onError("Could not create user");
                        return;
                    }
                    String uid = user.getUid();
                    WriteBatch batch = firestore.batch();
                    batch.set(getUserProfileDoc(uid), profile.toMap());

                    Map<String, Object> bookingDoc = new HashMap<>();
                    bookingDoc.put("items", new ArrayList<>());
                    bookingDoc.put("updatedAt", FieldValue.serverTimestamp());
                    batch.set(getBookingsDoc(uid), bookingDoc, SetOptions.merge());

                    Map<String, Object> artistDoc = new HashMap<>();
                    artistDoc.put("hasProfile", false);
                    artistDoc.put("galleryUrls", new ArrayList<>());
                    artistDoc.put("updatedAt", FieldValue.serverTimestamp());
                    batch.set(getArtistDoc(uid), artistDoc, SetOptions.merge());

                    batch.commit()
                            .addOnSuccessListener(unused -> callback.onSuccess())
                            .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Failed to save user profile" : e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Signup failed" : e.getMessage()));
    }

    public void saveCurrentUserProfile(UserProfile profile, OperationCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError("Please login first");
            return;
        }
        getUserProfileDoc(user.getUid()).set(profile.toMap(), SetOptions.merge())
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Failed to save user profile" : e.getMessage()));
    }

    public void loginUser(String email, String password, OperationCallback callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Login failed" : e.getMessage()));
    }

    public void loadCurrentUserProfile(DataCallback<UserProfile> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onSuccess(null);
            return;
        }
        getUserProfileDoc(user.getUid()).get()
                .addOnSuccessListener(snapshot -> {
                    UserProfile profile = parseUserProfile(snapshot);
                    if (profile != null) {
                        callback.onSuccess(profile);
                        return;
                    }

                    String email = user.getEmail() == null ? "" : user.getEmail();
                    String fallbackName = email.contains("@") ? email.substring(0, email.indexOf('@')) : "User";
                    UserProfile fallbackProfile = new UserProfile(fallbackName, "", "", email);

                    getUserProfileDoc(user.getUid()).set(fallbackProfile.toMap(), SetOptions.merge())
                            .addOnSuccessListener(unused -> callback.onSuccess(fallbackProfile))
                            .addOnFailureListener(e -> callback.onSuccess(fallbackProfile));
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Failed to load user profile" : e.getMessage()));
    }

    public void loadCurrentArtistProfile(DataCallback<ArtistProfile> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onSuccess(null);
            return;
        }
        getArtistDoc(user.getUid()).get()
                .addOnSuccessListener(snapshot -> callback.onSuccess(parseArtistProfile(snapshot)))
                .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Failed to load artist profile" : e.getMessage()));
    }

    public void loadCurrentBookings(DataCallback<List<BookingRecord>> callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onSuccess(new ArrayList<>());
            return;
        }
        getBookingsDoc(user.getUid()).get()
                .addOnSuccessListener(snapshot -> callback.onSuccess(parseBookings(snapshot)))
                .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Failed to load bookings" : e.getMessage()));
    }

    public void saveArtistProfile(ArtistProfile profile, OperationCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError("Please login first");
            return;
        }
        getArtistDoc(user.getUid()).set(profile.toMap(), SetOptions.merge())
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Failed to save artist profile" : e.getMessage()));
    }

    public void saveBooking(BookingRecord bookingRecord, OperationCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onError("Please login first");
            return;
        }
        Map<String, Object> update = new HashMap<>();
        update.put("items", FieldValue.arrayUnion(bookingRecord.toMap()));
        update.put("updatedAt", FieldValue.serverTimestamp());
        getBookingsDoc(user.getUid()).set(update, SetOptions.merge())
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Failed to save booking" : e.getMessage()));
    }

    private DocumentReference getUserProfileDoc(String uid) {
        return firestore.collection("users").document(uid);
    }

    private DocumentReference getBookingsDoc(String uid) {
        return firestore.collection("users").document(uid).collection("storage").document("bookings");
    }

    private DocumentReference getArtistDoc(String uid) {
        return firestore.collection("users").document(uid).collection("storage").document("artist");
    }

    @Nullable
    private UserProfile parseUserProfile(DocumentSnapshot snapshot) {
        if (!snapshot.exists()) {
            return null;
        }
        return new UserProfile(
                snapshot.getString("username") == null ? "" : snapshot.getString("username"),
                snapshot.getString("address") == null ? "" : snapshot.getString("address"),
                snapshot.getString("phone") == null ? "" : snapshot.getString("phone"),
                snapshot.getString("email") == null ? "" : snapshot.getString("email")
        );
    }

    @Nullable
    private ArtistProfile parseArtistProfile(DocumentSnapshot snapshot) {
        if (!snapshot.exists() || !Boolean.TRUE.equals(snapshot.getBoolean("hasProfile"))) {
            return null;
        }
        List<String> gallery = (List<String>) snapshot.get("galleryUrls");
        return new ArtistProfile(
                stringValue(snapshot, "name"),
                stringValue(snapshot, "category"),
                stringValue(snapshot, "district"),
                stringValue(snapshot, "phone"),
                intValue(snapshot, "members"),
                Boolean.TRUE.equals(snapshot.getBoolean("ownSound")),
                stringValue(snapshot, "instruments"),
                stringValue(snapshot, "serviceArea"),
                gallery == null ? new ArrayList<>() : new ArrayList<>(gallery),
                stringValue(snapshot, "bio")
        );
    }

    private List<BookingRecord> parseBookings(DocumentSnapshot snapshot) {
        ArrayList<BookingRecord> records = new ArrayList<>();
        if (!snapshot.exists()) {
            return records;
        }
        List<Map<String, Object>> items = (List<Map<String, Object>>) snapshot.get("items");
        if (items == null) {
            return records;
        }
        for (Map<String, Object> item : items) {
            records.add(new BookingRecord(
                    stringFromMap(item, "eventName"),
                    stringFromMap(item, "eventDate"),
                    stringFromMap(item, "location"),
                    stringFromMap(item, "district"),
                    stringFromMap(item, "artType"),
                    stringFromMap(item, "contactName"),
                    stringFromMap(item, "phone")
            ));
        }
        return records;
    }

    private String stringValue(DocumentSnapshot snapshot, String key) {
        String value = snapshot.getString(key);
        return value == null ? "" : value;
    }

    private int intValue(DocumentSnapshot snapshot, String key) {
        Long value = snapshot.getLong(key);
        return value == null ? 0 : value.intValue();
    }

    private String stringFromMap(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value == null ? "" : String.valueOf(value);
    }
}
