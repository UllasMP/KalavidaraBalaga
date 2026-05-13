package com.kalavidara;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class BookingActivity extends AppCompatActivity {

    private FirebaseRepository firebaseRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);
        firebaseRepository = new FirebaseRepository();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        String[] districts = {
                "Mysuru", "Bengaluru", "Tumkur", "Mandya", "Chamarajanagar",
                "Udupi", "Mangaluru", "Dharwad", "Hubballi", "Belagavi",
                "Kodagu", "Hassan", "Chikkamagaluru", "Shivamogga"
        };
        AutoCompleteTextView spinnerDistrict = findViewById(R.id.spinnerDistrict);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, districts);
        spinnerDistrict.setAdapter(adapter);

        MaterialButton btnSubmit = findViewById(R.id.btnSubmitBooking);
        btnSubmit.setOnClickListener(v -> submitBooking());
    }

    private void submitBooking() {
        if (!firebaseRepository.isLoggedIn()) {
            Toast.makeText(this, "Please login to save booking history", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }

        TextInputEditText etEventName = findViewById(R.id.etEventName);
        TextInputEditText etEventDate = findViewById(R.id.etEventDate);
        TextInputEditText etLocation = findViewById(R.id.etLocation);
        AutoCompleteTextView spinnerDistrict = findViewById(R.id.spinnerDistrict);
        TextInputEditText etContactName = findViewById(R.id.etContactName);
        TextInputEditText etPhone = findViewById(R.id.etPhone);
        RadioGroup rgArtType = findViewById(R.id.rgArtType);

        String eventName = getValue(etEventName);
        String eventDate = getValue(etEventDate);
        String location = getValue(etLocation);
        String district = spinnerDistrict.getText() == null ? "" : spinnerDistrict.getText().toString().trim();
        String contactName = getValue(etContactName);
        String phone = getValue(etPhone);

        if (eventName.isEmpty()) {
            etEventName.setError("Please enter event name");
            return;
        }
        if (eventDate.isEmpty()) {
            etEventDate.setError("Please enter event date");
            return;
        }
        if (location.isEmpty()) {
            etLocation.setError("Please enter location");
            return;
        }
        if (district.isEmpty()) {
            spinnerDistrict.setError("Please select district");
            return;
        }
        if (contactName.isEmpty()) {
            etContactName.setError("Please enter your name");
            return;
        }
        if (phone.isEmpty() || phone.length() < 10) {
            etPhone.setError("Please enter valid phone number");
            return;
        }
        if (rgArtType.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select an art type", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedRadio = findViewById(rgArtType.getCheckedRadioButtonId());
        String artType = selectedRadio.getText().toString();

        FirebaseRepository.BookingRecord record = new FirebaseRepository.BookingRecord(
                eventName, eventDate, location, district, artType, contactName, phone
        );
        firebaseRepository.saveBooking(record, new FirebaseRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(BookingActivity.this, "Booking inquiry submitted successfully", Toast.LENGTH_LONG).show();
                finish();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(BookingActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String getValue(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
