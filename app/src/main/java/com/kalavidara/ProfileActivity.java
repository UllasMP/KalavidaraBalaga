package com.kalavidara;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseRepository firebaseRepository;
    private UserPreferences userPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        firebaseRepository = new FirebaseRepository();
        userPreferences = new UserPreferences(this);
        if (!firebaseRepository.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setupToolbar();
        loadProfileData();

        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            firebaseRepository.signOut();
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileData();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
    }

    private void loadProfileData() {
        firebaseRepository.loadCurrentUserProfile(new FirebaseRepository.DataCallback<FirebaseRepository.UserProfile>() {
            @Override
            public void onSuccess(FirebaseRepository.UserProfile data) {
                if (data != null) {
                    String address = data.address == null || data.address.isEmpty()
                            ? userPreferences.getAddress() : data.address;
                    String phone = data.phone == null || data.phone.isEmpty()
                            ? userPreferences.getPhone() : data.phone;

                    ((TextView) findViewById(R.id.tvProfileUsername)).setText(data.username);
                    ((TextView) findViewById(R.id.tvProfileAddress)).setText(address);
                    ((TextView) findViewById(R.id.tvProfilePhone)).setText(phone);
                    ((TextView) findViewById(R.id.tvProfileEmail)).setText(data.email);

                    if ((!address.isEmpty() && !address.equals(data.address))
                            || (!phone.isEmpty() && !phone.equals(data.phone))) {
                        FirebaseRepository.UserProfile mergedProfile =
                                new FirebaseRepository.UserProfile(data.username, address, phone, data.email);
                        firebaseRepository.saveCurrentUserProfile(mergedProfile, new FirebaseRepository.OperationCallback() {
                            @Override
                            public void onSuccess() {
                            }

                            @Override
                            public void onError(String message) {
                            }
                        });
                    }
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });

        firebaseRepository.loadCurrentBookings(new FirebaseRepository.DataCallback<List<FirebaseRepository.BookingRecord>>() {
            @Override
            public void onSuccess(List<FirebaseRepository.BookingRecord> data) {
                bindBookingHistory(data);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });

        firebaseRepository.loadCurrentArtistProfile(new FirebaseRepository.DataCallback<FirebaseRepository.ArtistProfile>() {
            @Override
            public void onSuccess(FirebaseRepository.ArtistProfile data) {
                bindArtistSection(data);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindBookingHistory(List<FirebaseRepository.BookingRecord> bookings) {
        LinearLayout container = findViewById(R.id.llBookingHistory);
        TextView empty = findViewById(R.id.tvBookingEmpty);
        container.removeAllViews();

        if (bookings == null || bookings.isEmpty()) {
            empty.setVisibility(View.VISIBLE);
            return;
        }

        empty.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (FirebaseRepository.BookingRecord booking : bookings) {
            View item = inflater.inflate(R.layout.item_booking_history, container, false);
            ((TextView) item.findViewById(R.id.tvBookingTitle)).setText(booking.eventName);
            ((TextView) item.findViewById(R.id.tvBookingSubtitle)).setText(
                    booking.artType + " - " + booking.location + ", " + booking.district
            );
            ((TextView) item.findViewById(R.id.tvBookingStatus)).setText(getBookingStatus(booking.eventDate));
            ((TextView) item.findViewById(R.id.tvBookingDate)).setText(booking.eventDate);
            container.addView(item);
        }
    }

    private String getBookingStatus(String eventDate) {
        try {
            SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date bookingDate = formatter.parse(eventDate);
            Date today = formatter.parse(formatter.format(new Date()));
            if (bookingDate != null && today != null && bookingDate.before(today)) {
                return "Completed";
            }
            return "Scheduled";
        } catch (Exception ignored) {
            return "Scheduled";
        }
    }

    private void bindArtistSection(FirebaseRepository.ArtistProfile data) {
        TextView title = findViewById(R.id.tvArtistProfileTitle);
        TextView details = findViewById(R.id.tvArtistProfileDetails);
        MaterialButton btnArtistAction = findViewById(R.id.btnArtistAction);

        if (data != null) {
            title.setText(data.name);
            details.setText(data.category + "\n" + data.district + "\n" + data.serviceArea);
            btnArtistAction.setText(R.string.edit_artist_profile);
        } else {
            title.setText(R.string.no_artist_profile);
            details.setText(R.string.add_artist_profile_message);
            btnArtistAction.setText(R.string.become_artist);
        }

        btnArtistAction.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, BecomeArtistActivity.class)));
    }
}
