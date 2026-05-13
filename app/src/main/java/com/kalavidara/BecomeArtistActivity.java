package com.kalavidara;

import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class BecomeArtistActivity extends AppCompatActivity {

    private FirebaseRepository firebaseRepository;
    private TextInputEditText etArtistName;
    private AutoCompleteTextView etArtistCategory;
    private TextInputEditText etArtistDistrict;
    private TextInputEditText etArtistPhone;
    private TextInputEditText etArtistMembers;
    private TextInputEditText etArtistInstruments;
    private TextInputEditText etArtistServiceArea;
    private TextInputEditText etArtistImageUrl1;
    private TextInputEditText etArtistImageUrl2;
    private TextInputEditText etArtistImageUrl3;
    private TextInputEditText etArtistImageUrl4;
    private TextInputEditText etArtistImageUrl5;
    private TextInputEditText etArtistBio;
    private SwitchMaterial switchOwnSound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_become_artist);

        firebaseRepository = new FirebaseRepository();
        setupToolbar();
        bindViews();
        setupCategoryDropdown();
        prefillUserData();

        MaterialButton btnSaveArtist = findViewById(R.id.btnSaveArtistProfile);
        btnSaveArtist.setOnClickListener(v -> saveArtistProfile());
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
    }

    private void bindViews() {
        etArtistName = findViewById(R.id.etArtistName);
        etArtistCategory = findViewById(R.id.etArtistCategory);
        etArtistDistrict = findViewById(R.id.etArtistDistrict);
        etArtistPhone = findViewById(R.id.etArtistPhone);
        etArtistMembers = findViewById(R.id.etArtistMembers);
        etArtistInstruments = findViewById(R.id.etArtistInstruments);
        etArtistServiceArea = findViewById(R.id.etArtistServiceArea);
        etArtistImageUrl1 = findViewById(R.id.etArtistImageUrl1);
        etArtistImageUrl2 = findViewById(R.id.etArtistImageUrl2);
        etArtistImageUrl3 = findViewById(R.id.etArtistImageUrl3);
        etArtistImageUrl4 = findViewById(R.id.etArtistImageUrl4);
        etArtistImageUrl5 = findViewById(R.id.etArtistImageUrl5);
        etArtistBio = findViewById(R.id.etArtistBio);
        switchOwnSound = findViewById(R.id.switchOwnSound);
    }

    private void setupCategoryDropdown() {
        String[] categories = {
                "Goravara Kunitha",
                "Dollu Kunitha",
                "Yakshagana",
                "Veeragase",
                "Beedhi Nataka",
                "Suggi Kunitha",
                "Bhootha Kola",
                "Nagamandala"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categories
        );
        etArtistCategory.setAdapter(adapter);
        etArtistCategory.setInputType(InputType.TYPE_NULL);
        etArtistCategory.setKeyListener(null);
        etArtistCategory.setOnClickListener(v -> etArtistCategory.showDropDown());
        etArtistCategory.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                etArtistCategory.showDropDown();
            }
        });
    }

    private void prefillUserData() {
        firebaseRepository.loadCurrentUserProfile(new FirebaseRepository.DataCallback<FirebaseRepository.UserProfile>() {
            @Override
            public void onSuccess(FirebaseRepository.UserProfile data) {
                if (data != null) {
                    etArtistName.setText(data.username);
                    etArtistDistrict.setText(data.address);
                    etArtistPhone.setText(data.phone);
                }
                firebaseRepository.loadCurrentArtistProfile(new FirebaseRepository.DataCallback<FirebaseRepository.ArtistProfile>() {
                    @Override
                    public void onSuccess(FirebaseRepository.ArtistProfile data) {
                        if (data == null) {
                            return;
                        }
                        etArtistName.setText(data.name);
                        etArtistCategory.setText(data.category, false);
                        etArtistDistrict.setText(data.district);
                        etArtistPhone.setText(data.phone);
                        etArtistMembers.setText(String.valueOf(data.members));
                        etArtistInstruments.setText(data.instruments);
                        etArtistServiceArea.setText(data.serviceArea);
                        applySavedGallery(data.galleryUrls);
                        etArtistBio.setText(data.bio);
                        switchOwnSound.setChecked(data.ownSound);
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(BecomeArtistActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String message) {
                Toast.makeText(BecomeArtistActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applySavedGallery(ArrayList<String> urls) {
        if (urls.size() > 0) etArtistImageUrl1.setText(urls.get(0));
        if (urls.size() > 1) etArtistImageUrl2.setText(urls.get(1));
        if (urls.size() > 2) etArtistImageUrl3.setText(urls.get(2));
        if (urls.size() > 3) etArtistImageUrl4.setText(urls.get(3));
        if (urls.size() > 4) etArtistImageUrl5.setText(urls.get(4));
    }

    private void saveArtistProfile() {
        if (!firebaseRepository.isLoggedIn()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String name = getValue(etArtistName);
        String category = getValue(etArtistCategory);
        String district = getValue(etArtistDistrict);
        String phone = getValue(etArtistPhone);
        String membersText = getValue(etArtistMembers);
        String instruments = getValue(etArtistInstruments);
        String serviceArea = getValue(etArtistServiceArea);
        String imageUrl1 = getValue(etArtistImageUrl1);
        String imageUrl2 = getValue(etArtistImageUrl2);
        String imageUrl3 = getValue(etArtistImageUrl3);
        String imageUrl4 = getValue(etArtistImageUrl4);
        String imageUrl5 = getValue(etArtistImageUrl5);
        String bio = getValue(etArtistBio);

        if (name.isEmpty()) {
            etArtistName.setError("Enter artist or troupe name");
            etArtistName.requestFocus();
            return;
        }
        if (category.isEmpty()) {
            etArtistCategory.setError("Select an art category");
            etArtistCategory.requestFocus();
            return;
        }
        if (district.isEmpty()) {
            etArtistDistrict.setError("Enter district");
            etArtistDistrict.requestFocus();
            return;
        }
        if (phone.length() != 10) {
            etArtistPhone.setError("Enter a valid 10-digit phone number");
            etArtistPhone.requestFocus();
            return;
        }
        if (membersText.isEmpty()) {
            etArtistMembers.setError("Enter number of members");
            etArtistMembers.requestFocus();
            return;
        }
        if (instruments.isEmpty()) {
            etArtistInstruments.setError("Enter instruments used");
            etArtistInstruments.requestFocus();
            return;
        }
        if (serviceArea.isEmpty()) {
            etArtistServiceArea.setError("Enter service area");
            etArtistServiceArea.requestFocus();
            return;
        }
        if (!isValidUrl(imageUrl1) || !isValidUrl(imageUrl2) || !isValidUrl(imageUrl3) || !isValidUrl(imageUrl4)) {
            Toast.makeText(this, "Please add 4 valid gallery image URLs", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!imageUrl5.isEmpty() && !isValidUrl(imageUrl5)) {
            etArtistImageUrl5.setError("Enter a valid image URL");
            etArtistImageUrl5.requestFocus();
            return;
        }
        if (bio.isEmpty()) {
            etArtistBio.setError("Add a short artist description");
            etArtistBio.requestFocus();
            return;
        }

        ArrayList<String> gallery = buildGallery(imageUrl1, imageUrl2, imageUrl3, imageUrl4, imageUrl5);
        FirebaseRepository.ArtistProfile profile = new FirebaseRepository.ArtistProfile(
                name,
                category,
                district,
                phone,
                Integer.parseInt(membersText),
                switchOwnSound.isChecked(),
                instruments,
                serviceArea,
                gallery,
                bio
        );
        firebaseRepository.saveArtistProfile(profile, new FirebaseRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(BecomeArtistActivity.this, "Artist profile saved", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(BecomeArtistActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean isValidUrl(String value) {
        return value.startsWith("http://") || value.startsWith("https://");
    }

    private ArrayList<String> buildGallery(String... urls) {
        ArrayList<String> gallery = new ArrayList<>();
        for (String url : urls) {
            if (!url.isEmpty()) {
                gallery.add(url);
            }
        }
        return gallery;
    }

    private String getValue(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private String getValue(AutoCompleteTextView editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
