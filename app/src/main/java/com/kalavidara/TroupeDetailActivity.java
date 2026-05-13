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

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class TroupeDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_troupe_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        String name = getIntent().getStringExtra("troupe_name");
        String artType = getIntent().getStringExtra("art_type");
        String district = getIntent().getStringExtra("district");
        String phone = getIntent().getStringExtra("phone");
        int members = getIntent().getIntExtra("members", 0);
        boolean ownSound = getIntent().getBooleanExtra("own_sound", false);
        String instruments = getIntent().getStringExtra("instruments");
        String serviceArea = getIntent().getStringExtra("service_area");
        ArrayList<String> galleryUrls = getIntent().getStringArrayListExtra("gallery_urls");
        String bio = getIntent().getStringExtra("bio");

        ((TextView) findViewById(R.id.tvTroupeNameDetail)).setText(name != null ? name : "Artist");
        ((TextView) findViewById(R.id.tvArtTypeDetail)).setText(
                (artType != null ? artType : "") + " - " + (district != null ? district : "")
        );
        ((TextView) findViewById(R.id.tvServiceArea)).setText(serviceArea != null ? serviceArea : district);
        ((TextView) findViewById(R.id.tvInstruments)).setText(
                instruments != null && !instruments.isEmpty() ? instruments : getInstrumentsFor(artType)
        );
        ((TextView) findViewById(R.id.tvArtistBio)).setText(
                bio != null && !bio.isEmpty() ? bio : "Traditional folk artist profile."
        );
        ((TextView) findViewById(R.id.tvMemberValue)).setText(String.valueOf(members));
        ((TextView) findViewById(R.id.tvOwnSoundValue)).setText(ownSound ? "Available" : "Bring your own setup");

        if (galleryUrls == null) {
            galleryUrls = new ArrayList<>();
        }

        ImageView imageView = findViewById(R.id.ivPortfolioImage);
        ProgressBar progressBar = findViewById(R.id.progressPortfolioImage);
        if (!galleryUrls.isEmpty()) {
            new ImageLoader(imageView, progressBar).execute(galleryUrls.get(0));
        }

        renderGallery(galleryUrls);

        MaterialButton btnCall = findViewById(R.id.btnCallTroupe);
        btnCall.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phone));
            startActivity(intent);
        });

        MaterialButton btnBook = findViewById(R.id.btnBookTroupe);
        btnBook.setOnClickListener(v -> startActivity(new Intent(this, BookingActivity.class)));
    }

    private void renderGallery(ArrayList<String> galleryUrls) {
        LinearLayout container = findViewById(R.id.llPortfolioGallery);
        container.removeAllViews();

        for (String url : galleryUrls) {
            View galleryItem = LayoutInflater.from(this).inflate(R.layout.item_gallery_image, container, false);
            ImageView imageView = galleryItem.findViewById(R.id.ivGalleryImage);
            ProgressBar progressBar = galleryItem.findViewById(R.id.progressGalleryImage);
            new ImageLoader(imageView, progressBar).execute(url);
            container.addView(galleryItem);
        }
    }

    private String getInstrumentsFor(String artType) {
        if (artType == null) {
            return "Traditional instruments";
        }
        switch (artType) {
            case "Goravara Kunitha":
                return "Dhol, Tasha, Nagara, Shehnai";
            case "Dollu Kunitha":
                return "Dollu drums, cymbals, harmonium";
            case "Yakshagana":
                return "Chande, Maddale, Harmonium, Flute";
            case "Beedhi Nataka":
                return "Dholak, Taal, Harmonium, Veena";
            default:
                return "Traditional Karnataka instruments";
        }
    }
}
