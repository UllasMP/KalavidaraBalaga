package com.kalavidara;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class UserPreferences {

    private static final String PREFS_NAME = "kalavidara_auth";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_ADDRESS = "address";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_ARTIST_NAME = "artist_name";
    private static final String KEY_ARTIST_CATEGORY = "artist_category";
    private static final String KEY_ARTIST_DISTRICT = "artist_district";
    private static final String KEY_ARTIST_PHONE = "artist_phone";
    private static final String KEY_ARTIST_MEMBERS = "artist_members";
    private static final String KEY_ARTIST_OWN_SOUND = "artist_own_sound";
    private static final String KEY_ARTIST_INSTRUMENTS = "artist_instruments";
    private static final String KEY_ARTIST_SERVICE_AREA = "artist_service_area";
    private static final String KEY_ARTIST_GALLERY_URLS = "artist_gallery_urls";
    private static final String KEY_ARTIST_BIO = "artist_bio";
    private static final String KEY_BOOKINGS = "bookings";

    private final SharedPreferences sharedPreferences;

    public UserPreferences(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveUser(String username, String address, String phone, String email, String password) {
        sharedPreferences.edit()
                .putString(KEY_USERNAME, username)
                .putString(KEY_ADDRESS, address)
                .putString(KEY_PHONE, phone)
                .putString(KEY_EMAIL, email)
                .putString(KEY_PASSWORD, password)
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .apply();
    }

    public boolean validateCredentials(String phone, String password) {
        return phone.equals(sharedPreferences.getString(KEY_PHONE, ""))
                && password.equals(sharedPreferences.getString(KEY_PASSWORD, ""));
    }

    public boolean isUserRegistered() {
        return !sharedPreferences.getString(KEY_PHONE, "").isEmpty();
    }

    public void setLoggedIn(boolean isLoggedIn) {
        sharedPreferences.edit().putBoolean(KEY_IS_LOGGED_IN, isLoggedIn).apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void logout() {
        sharedPreferences.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply();
    }

    public String getUsername() {
        return sharedPreferences.getString(KEY_USERNAME, "");
    }

    public String getAddress() {
        return sharedPreferences.getString(KEY_ADDRESS, "");
    }

    public String getPhone() {
        return sharedPreferences.getString(KEY_PHONE, "");
    }

    public String getEmail() {
        return sharedPreferences.getString(KEY_EMAIL, "");
    }

    public void saveArtistProfile(String name, String category, String district, String phone,
                                  int members, boolean ownSound, String instruments,
                                  String serviceArea, String galleryUrls, String bio) {
        sharedPreferences.edit()
                .putString(KEY_ARTIST_NAME, name)
                .putString(KEY_ARTIST_CATEGORY, category)
                .putString(KEY_ARTIST_DISTRICT, district)
                .putString(KEY_ARTIST_PHONE, phone)
                .putInt(KEY_ARTIST_MEMBERS, members)
                .putBoolean(KEY_ARTIST_OWN_SOUND, ownSound)
                .putString(KEY_ARTIST_INSTRUMENTS, instruments)
                .putString(KEY_ARTIST_SERVICE_AREA, serviceArea)
                .putString(KEY_ARTIST_GALLERY_URLS, galleryUrls)
                .putString(KEY_ARTIST_BIO, bio)
                .apply();
    }

    public boolean hasArtistProfile() {
        return !sharedPreferences.getString(KEY_ARTIST_NAME, "").isEmpty();
    }

    public String getArtistName() {
        return sharedPreferences.getString(KEY_ARTIST_NAME, "");
    }

    public String getArtistCategory() {
        return sharedPreferences.getString(KEY_ARTIST_CATEGORY, "");
    }

    public String getArtistDistrict() {
        return sharedPreferences.getString(KEY_ARTIST_DISTRICT, "");
    }

    public String getArtistPhone() {
        return sharedPreferences.getString(KEY_ARTIST_PHONE, getPhone());
    }

    public int getArtistMembers() {
        return sharedPreferences.getInt(KEY_ARTIST_MEMBERS, 1);
    }

    public boolean getArtistOwnSound() {
        return sharedPreferences.getBoolean(KEY_ARTIST_OWN_SOUND, false);
    }

    public String getArtistInstruments() {
        return sharedPreferences.getString(KEY_ARTIST_INSTRUMENTS, "");
    }

    public String getArtistServiceArea() {
        return sharedPreferences.getString(KEY_ARTIST_SERVICE_AREA, "");
    }

    public String getArtistImageUrl() {
        String gallery = getArtistGalleryUrls();
        if (gallery.isEmpty()) {
            return "";
        }
        return gallery.split("\\|")[0];
    }

    public String getArtistGalleryUrls() {
        return sharedPreferences.getString(KEY_ARTIST_GALLERY_URLS, "");
    }

    public String getArtistBio() {
        return sharedPreferences.getString(KEY_ARTIST_BIO, "");
    }

    public void saveBooking(String eventName, String eventDate, String location, String district,
                            String artType, String contactName, String phone) {
        try {
            JSONArray bookings = new JSONArray(sharedPreferences.getString(KEY_BOOKINGS, "[]"));
            JSONObject item = new JSONObject();
            item.put("event_name", eventName);
            item.put("event_date", eventDate);
            item.put("location", location);
            item.put("district", district);
            item.put("art_type", artType);
            item.put("contact_name", contactName);
            item.put("phone", phone);
            bookings.put(item);
            sharedPreferences.edit().putString(KEY_BOOKINGS, bookings.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public List<BookingRecord> getBookings() {
        List<BookingRecord> records = new ArrayList<>();
        try {
            JSONArray bookings = new JSONArray(sharedPreferences.getString(KEY_BOOKINGS, "[]"));
            for (int i = 0; i < bookings.length(); i++) {
                JSONObject item = bookings.getJSONObject(i);
                records.add(new BookingRecord(
                        item.optString("event_name"),
                        item.optString("event_date"),
                        item.optString("location"),
                        item.optString("district"),
                        item.optString("art_type"),
                        item.optString("contact_name"),
                        item.optString("phone")
                ));
            }
        } catch (Exception ignored) {
        }
        return records;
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
    }
}
