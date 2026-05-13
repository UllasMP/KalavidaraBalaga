package com.kalavidara;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    static class Troupe {
        String name;
        String artType;
        String district;
        String phone;
        int members;
        boolean ownSound;
        String instruments;
        String serviceArea;
        ArrayList<String> galleryUrls;
        String bio;

        Troupe(String name, String artType, String district, String phone, int members, boolean ownSound,
               String instruments, String serviceArea, ArrayList<String> galleryUrls, String bio) {
            this.name = name;
            this.artType = artType;
            this.district = district;
            this.phone = phone;
            this.members = members;
            this.ownSound = ownSound;
            this.instruments = instruments;
            this.serviceArea = serviceArea;
            this.galleryUrls = galleryUrls;
            this.bio = bio;
        }
    }

    private final List<Troupe> troupeList = new ArrayList<>();
    private LinearLayout llTroupeList;
    private LinearLayout llCategoryContainer;
    private TextView tvAuthStatus;
    private MaterialButton btnLogin;
    private MaterialButton btnSignup;
    private MaterialButton btnBecomeArtist;
    private FirebaseRepository firebaseRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        firebaseRepository = new FirebaseRepository();
        tvAuthStatus = findViewById(R.id.tvAuthStatus);
        llTroupeList = findViewById(R.id.llTroupeList);
        llCategoryContainer = findViewById(R.id.llCategoryContainer);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignup = findViewById(R.id.btnSignup);
        btnBecomeArtist = findViewById(R.id.btnBecomeArtist);

        btnSignup.setOnClickListener(v -> startActivity(new Intent(this, SignupActivity.class)));
        btnLogin.setOnClickListener(v -> startActivity(new Intent(this, LoginActivity.class)));
        btnBecomeArtist.setOnClickListener(v -> {
            if (firebaseRepository.isLoggedIn()) {
                startActivity(new Intent(this, BecomeArtistActivity.class));
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
        });

        findViewById(R.id.btnNotification).setOnClickListener(v ->
                Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show());

        MaterialCardView cardBook = findViewById(R.id.cardBookArtist);
        cardBook.setOnClickListener(v -> startActivity(new Intent(this, BookingActivity.class)));

        MaterialCardView cardExplore = findViewById(R.id.cardExploreTroupes);
        cardExplore.setOnClickListener(v ->
                Toast.makeText(this, "Browse artists and categories below", Toast.LENGTH_SHORT).show());

        MaterialCardView cardProfile = findViewById(R.id.cardMyProfile);
        cardProfile.setOnClickListener(v -> openProfileOrLogin());

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            }
            if (id == R.id.nav_explore) {
                Toast.makeText(this, "Explore Artists", Toast.LENGTH_SHORT).show();
                return true;
            }
            if (id == R.id.nav_book) {
                startActivity(new Intent(this, BookingActivity.class));
                return true;
            }
            if (id == R.id.nav_profile) {
                openProfileOrLogin();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateTopBarActions();
        loadHomeData();
    }

    private void loadHomeData() {
        troupeList.clear();
        troupeList.addAll(getDemoTroupes());

        if (!firebaseRepository.isLoggedIn()) {
            tvAuthStatus.setText(R.string.auth_status_guest);
            renderHome();
            return;
        }

        firebaseRepository.loadCurrentUserProfile(new FirebaseRepository.DataCallback<FirebaseRepository.UserProfile>() {
            @Override
            public void onSuccess(FirebaseRepository.UserProfile data) {
                if (data != null) {
                    tvAuthStatus.setText(getString(R.string.logged_in_as, data.username));
                }
            }

            @Override
            public void onError(String message) {
                tvAuthStatus.setText(R.string.auth_status_guest);
            }
        });

        firebaseRepository.loadCurrentArtistProfile(new FirebaseRepository.DataCallback<FirebaseRepository.ArtistProfile>() {
            @Override
            public void onSuccess(FirebaseRepository.ArtistProfile data) {
                if (data != null) {
                    troupeList.add(0, new Troupe(
                            data.name,
                            data.category,
                            data.district,
                            data.phone,
                            data.members,
                            data.ownSound,
                            data.instruments,
                            data.serviceArea,
                            data.galleryUrls,
                            data.bio
                    ));
                    tvAuthStatus.setText(getString(R.string.artist_status, data.name));
                }
                renderHome();
            }

            @Override
            public void onError(String message) {
                renderHome();
            }
        });
    }

    private List<Troupe> getDemoTroupes() {
        ArrayList<Troupe> items = new ArrayList<>();
        items.add(new Troupe(
                "Goravara Kunitha Sanga",
                "Goravara Kunitha",
                "Mysuru",
                "9876543210",
                10,
                true,
                "Dhol, Tasha, Nagara, Shehnai",
                "Mysuru, Mandya, Kodagu",
                demoGallery(
                        "https://images.unsplash.com/photo-1516280440614-37939bbacd81?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1506157786151-b8491531f063?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1515169067868-5387ec356754?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1511379938547-c1f69419868d?auto=format&fit=crop&w=900&q=80"
                ),
                "Traditional devotional performers with vibrant stage presence."
        ));
        items.add(new Troupe(
                "Dollu Kunitha Mela",
                "Dollu Kunitha",
                "Tumkur",
                "9845012345",
                14,
                true,
                "Dollu drums, cymbals, harmonium",
                "Tumkur, Bengaluru Rural, Hassan",
                demoGallery(
                        "https://images.unsplash.com/photo-1503095396549-807759245b35?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1493225457124-a3eb161ffa5f?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1459749411175-04bf5292ceea?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1507874457470-272b3c8d8ee2?auto=format&fit=crop&w=900&q=80"
                ),
                "Energetic drum ensemble ideal for festivals and large celebrations."
        ));
        items.add(new Troupe(
                "Yakshagana Kala Kendra",
                "Yakshagana",
                "Udupi",
                "9731234567",
                8,
                false,
                "Chande, Maddale, Harmonium, Flute",
                "Udupi, Mangaluru, Kundapura",
                demoGallery(
                        "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1504609813442-a8924e83f76e?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1521334884684-d80222895322?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1460723237483-7a6dc9d0b212?auto=format&fit=crop&w=900&q=80"
                ),
                "Mythological theatre performances with costume, music, and dance."
        ));
        items.add(new Troupe(
                "Beedhi Nataka Tanda",
                "Beedhi Nataka",
                "Dharwad",
                "9900112233",
                12,
                true,
                "Dholak, taal, harmonium, veena",
                "Dharwad, Hubballi, Belagavi",
                demoGallery(
                        "https://images.unsplash.com/photo-1501386761578-eac5c94b800a?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1518998053901-5348d3961a04?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1489515217757-5fd1be406fef?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1465847899084-d164df4dedc6?auto=format&fit=crop&w=900&q=80"
                ),
                "Street theatre team focused on social storytelling and community events."
        ));
        return items;
    }

    private ArrayList<String> demoGallery(String... urls) {
        ArrayList<String> gallery = new ArrayList<>();
        for (String url : urls) {
            gallery.add(url);
        }
        return gallery;
    }

    private void renderHome() {
        llTroupeList.removeAllViews();
        for (Troupe troupe : troupeList) {
            addTroupeCard(troupe);
        }
        renderCategoryChips();
    }

    private void addTroupeCard(Troupe troupe) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_troupe_card, llTroupeList, false);

        ((TextView) card.findViewById(R.id.tvTroupeName)).setText(troupe.name);
        ((TextView) card.findViewById(R.id.tvArtType)).setText(troupe.artType + " - " + troupe.district);
        ((TextView) card.findViewById(R.id.tvDistrict)).setText(troupe.district);
        ((TextView) card.findViewById(R.id.tvMemberCount)).setText(String.valueOf(troupe.members));
        ((TextView) card.findViewById(R.id.tvOwnSound)).setText(troupe.ownSound ? "Yes" : "No");
        ((TextView) card.findViewById(R.id.tvAvailability)).setText("Open");
        ((TextView) card.findViewById(R.id.tvShortBio)).setText(troupe.bio);

        ImageView imageView = card.findViewById(R.id.ivTroupeImage);
        ProgressBar progressBar = card.findViewById(R.id.progressImage);
        if (!troupe.galleryUrls.isEmpty()) {
            new ImageLoader(imageView, progressBar).execute(troupe.galleryUrls.get(0));
        }

        card.findViewById(R.id.btnCall).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + troupe.phone));
            startActivity(intent);
        });

        card.findViewById(R.id.btnPortfolio).setOnClickListener(v -> openTroupeDetail(troupe));
        card.findViewById(R.id.btnBook).setOnClickListener(v ->
                startActivity(new Intent(this, BookingActivity.class)));
        card.setOnClickListener(v -> openTroupeDetail(troupe));

        llTroupeList.addView(card);
    }

    private void openTroupeDetail(Troupe troupe) {
        Intent intent = new Intent(this, TroupeDetailActivity.class);
        intent.putExtra("troupe_name", troupe.name);
        intent.putExtra("art_type", troupe.artType);
        intent.putExtra("district", troupe.district);
        intent.putExtra("phone", troupe.phone);
        intent.putExtra("members", troupe.members);
        intent.putExtra("own_sound", troupe.ownSound);
        intent.putExtra("instruments", troupe.instruments);
        intent.putExtra("service_area", troupe.serviceArea);
        intent.putStringArrayListExtra("gallery_urls", troupe.galleryUrls);
        intent.putExtra("bio", troupe.bio);
        startActivity(intent);
    }

    private void renderCategoryChips() {
        llCategoryContainer.removeAllViews();
        Set<String> categories = new LinkedHashSet<>();
        for (Troupe troupe : troupeList) {
            categories.add(troupe.artType);
        }

        for (String category : categories) {
            View chip = LayoutInflater.from(this).inflate(R.layout.item_category_chip, llCategoryContainer, false);
            ((TextView) chip.findViewById(R.id.tvCategoryName)).setText(category);
            ((TextView) chip.findViewById(R.id.tvCategoryTag)).setText(getCategoryTag(category));
            chip.setOnClickListener(v ->
                    Toast.makeText(this, category + " artists are listed below", Toast.LENGTH_SHORT).show());
            llCategoryContainer.addView(chip);
        }
    }

    private String getCategoryTag(String category) {
        if ("Yakshagana".equals(category)) {
            return "Theatre";
        }
        if ("Dollu Kunitha".equals(category)) {
            return "Drums";
        }
        if ("Goravara Kunitha".equals(category)) {
            return "Devotional";
        }
        if ("Beedhi Nataka".equals(category)) {
            return "Street Play";
        }
        return "Folk";
    }

    private void openProfileOrLogin() {
        if (firebaseRepository.isLoggedIn()) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else {
            Toast.makeText(this, "Please log in to view your profile", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
        }
    }

    private void updateTopBarActions() {
        if (firebaseRepository.isLoggedIn()) {
            btnLogin.setVisibility(View.GONE);
            btnSignup.setVisibility(View.GONE);
            btnBecomeArtist.setVisibility(View.VISIBLE);
        } else {
            btnLogin.setVisibility(View.VISIBLE);
            btnSignup.setVisibility(View.VISIBLE);
            btnBecomeArtist.setVisibility(View.GONE);
        }
    }
}
