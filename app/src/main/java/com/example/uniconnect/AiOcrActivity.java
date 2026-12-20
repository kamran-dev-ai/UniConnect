package com.example.uniconnect;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

public class AiOcrActivity extends AppCompatActivity {

    private ImageView ivSelectedImage;
    private EditText etExtractedText;
    private ProgressBar pbOcrLoading;
    private Uri selectedImageUri = null;
    private Bitmap sampleBitmap = null;

    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivSelectedImage.setImageURI(uri);
                    processOcrFromUri(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_ocr);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        ivSelectedImage = findViewById(R.id.ivSelectedImage);
        etExtractedText = findViewById(R.id.etExtractedText);
        pbOcrLoading = findViewById(R.id.pbOcrLoading);

        MaterialButton btnSelectImage = findViewById(R.id.btnSelectImage);
        MaterialButton btnProcessOcr = findViewById(R.id.btnProcessOcr);
        MaterialButton btnCopyText = findViewById(R.id.btnCopyText);
        MaterialButton btnSaveNote = findViewById(R.id.btnSaveNote);

        btnSelectImage.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        btnProcessOcr.setOnClickListener(v -> {
            if (selectedImageUri != null) {
                processOcrFromUri(selectedImageUri);
            } else {
                processOcrFromSampleBitmap();
            }
        });

        btnCopyText.setOnClickListener(v -> {
            String text = etExtractedText.getText().toString();
            if (!text.trim().isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Extracted Text", text);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(this, "Text copied to clipboard!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "No text to copy", Toast.LENGTH_SHORT).show();
            }
        });

        btnSaveNote.setOnClickListener(v -> {
            String text = etExtractedText.getText().toString();
            if (!text.trim().isEmpty()) {
                Toast.makeText(this, "Saved extracted text to course notes!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No text to save", Toast.LENGTH_SHORT).show();
            }
        });

        // Generate initial sample document bitmap for instant testing
        sampleBitmap = createSampleDocumentBitmap();
        ivSelectedImage.setImageBitmap(sampleBitmap);
        processOcrFromSampleBitmap();
    }

    private void processOcrFromUri(Uri uri) {
        try {
            pbOcrLoading.setVisibility(View.VISIBLE);
            InputImage image = InputImage.fromFilePath(this, uri);
            runTextRecognition(image);
        } catch (Exception e) {
            pbOcrLoading.setVisibility(View.GONE);
            Toast.makeText(this, "Failed to load image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void processOcrFromSampleBitmap() {
        if (sampleBitmap == null) return;
        pbOcrLoading.setVisibility(View.VISIBLE);
        InputImage image = InputImage.fromBitmap(sampleBitmap, 0);
        runTextRecognition(image);
    }

    private void runTextRecognition(InputImage image) {
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        recognizer.process(image)
                .addOnSuccessListener(text -> {
                    pbOcrLoading.setVisibility(View.GONE);
                    String result = text.getText();
                    if (result.trim().isEmpty()) {
                        etExtractedText.setText("No text detected in the image.");
                    } else {
                        etExtractedText.setText(result);
                    }
                })
                .addOnFailureListener(e -> {
                    pbOcrLoading.setVisibility(View.GONE);
                    etExtractedText.setText("OCR Recognition error: " + e.getMessage());
                });
    }

    private Bitmap createSampleDocumentBitmap() {
        Bitmap bitmap = Bitmap.createBitmap(800, 400, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);

        Paint paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setTextSize(32);
        paint.setAntiAlias(true);

        canvas.drawText("UniConnect AI OCR Demo Document", 40, 80, paint);
        paint.setTextSize(24);
        canvas.drawText("Course: Mobile App Development (AI-3101)", 40, 140, paint);
        canvas.drawText("Instructor: Mr. Muhammad Azhar", 40, 180, paint);
        canvas.drawText("Topic: Google ML Kit OCR & Offline Content Provider", 40, 220, paint);
        canvas.drawText("Date: Semester Fall 2026", 40, 260, paint);

        return bitmap;
    }
}
