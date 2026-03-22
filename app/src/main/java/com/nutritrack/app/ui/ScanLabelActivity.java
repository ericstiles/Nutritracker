package com.nutritrack.app.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.nutritrack.app.R;
import com.nutritrack.app.model.NutritionLabelData;
import com.nutritrack.app.service.NutritionLabelParser;

import java.io.File;
import java.io.IOException;

public class ScanLabelActivity extends AppCompatActivity {

    private static final String TAG = "ScanLabel";
    public static final String EXTRA_LABEL_DATA = "label_data";

    private ImageView imagePreview;
    private ProgressBar progressSpinner;
    private TextView textStatus;
    private Button btnRetry;

    private Uri capturedImageUri;
    private final NutritionLabelParser parser = new NutritionLabelParser();

    private final ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && capturedImageUri != null) {
                    Log.d(TAG, "camera: image captured");
                    processImage(capturedImageUri);
                } else {
                    Log.d(TAG, "camera: cancelled or failed");
                    finish();
                }
            });

    private final ActivityResultLauncher<PickVisualMediaRequest> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    Log.d(TAG, "gallery: image selected");
                    processImage(uri);
                } else {
                    Log.d(TAG, "gallery: cancelled");
                    finish();
                }
            });

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    showImageSourceChooser();
                } else {
                    Toast.makeText(this, R.string.scan_camera_permission, Toast.LENGTH_LONG).show();
                    finish();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_label);
        Log.d(TAG, "onCreate: starting");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ImageButton btnBack = findViewById(R.id.imgTitleBack);
        btnBack.setOnClickListener(v -> finish());
        TextView titleView = findViewById(R.id.textTitleName);
        titleView.setText(R.string.scan_label_button);

        imagePreview = findViewById(R.id.imagePreview);
        progressSpinner = findViewById(R.id.progressSpinner);
        textStatus = findViewById(R.id.textStatus);
        btnRetry = findViewById(R.id.btnRetry);

        progressSpinner.setVisibility(View.GONE);
        textStatus.setVisibility(View.GONE);

        btnRetry.setOnClickListener(v -> {
            btnRetry.setVisibility(View.GONE);
            showImageSourceChooser();
        });

        checkPermissionAndLaunch();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void checkPermissionAndLaunch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            showImageSourceChooser();
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void showImageSourceChooser() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.scan_chooser_title)
                .setItems(new CharSequence[]{"Camera", "Gallery"}, (dialog, which) -> {
                    if (which == 0) {
                        launchCamera();
                    } else {
                        launchGallery();
                    }
                })
                .setOnCancelListener(d -> finish())
                .show();
    }

    private void launchCamera() {
        File imageFile = new File(getCacheDir(), "scan_label_" + System.currentTimeMillis() + ".jpg");
        capturedImageUri = FileProvider.getUriForFile(this,
                getApplicationContext().getPackageName() + ".fileprovider", imageFile);
        cameraLauncher.launch(capturedImageUri);
    }

    private void launchGallery() {
        galleryLauncher.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    private void processImage(Uri imageUri) {
        imagePreview.setImageURI(imageUri);
        progressSpinner.setVisibility(View.VISIBLE);
        textStatus.setVisibility(View.VISIBLE);
        textStatus.setText(R.string.scan_processing);

        try {
            InputImage image = InputImage.fromFilePath(this, imageUri);
            TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

            recognizer.process(image)
                    .addOnSuccessListener(text -> {
                        String ocrText = text.getText();
                        Log.d(TAG, "OCR result: " + ocrText);

                        NutritionLabelData data = parser.parse(ocrText);
                        progressSpinner.setVisibility(View.GONE);

                        if (data.hasAnyValues()) {
                            Log.d(TAG, "parse: values extracted, returning result");
                            textStatus.setText("");
                            Intent result = new Intent();
                            result.putExtra(EXTRA_LABEL_DATA, data);
                            setResult(RESULT_OK, result);
                            finish();
                        } else {
                            Log.w(TAG, "parse: no nutrition values detected");
                            showError(getString(R.string.scan_no_values));
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "OCR failed", e);
                        progressSpinner.setVisibility(View.GONE);
                        showError(getString(R.string.scan_error));
                    });
        } catch (IOException e) {
            Log.e(TAG, "Failed to load image", e);
            progressSpinner.setVisibility(View.GONE);
            showError(getString(R.string.scan_error));
        }
    }

    private void showError(String message) {
        textStatus.setText(message);
        btnRetry.setVisibility(View.VISIBLE);
    }
}
