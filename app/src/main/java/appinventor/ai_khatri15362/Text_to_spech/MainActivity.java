package appinventor.ai_khatri15362.Text_to_spech;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextBagWeight, editTextBagLimit;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textBagWeightResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextBagWeight = findViewById(R.id.editTextBagWeight);
        editTextBagLimit = findViewById(R.id.editTextBagLimit);
        btnCalculate = findViewById(R.id.btnCalculateBagStatus);
        btnCopy = findViewById(R.id.btnCopyBagWeight);
        btnShare = findViewById(R.id.btnShareBagWeight);
        btnReset = findViewById(R.id.btnResetBagWeight);
        resultCard = findViewById(R.id.resultCardBagWeightCheck);
        textBagWeightResult = findViewById(R.id.textBagWeightCheckResult);

        resultCard.setVisibility(View.VISIBLE);
        textBagWeightResult.setText("Bag status will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateBagStatus());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateBagStatus() {
        String weightStr = editTextBagWeight.getText().toString().trim();
        String limitStr = editTextBagLimit.getText().toString().trim();

        if (weightStr.isEmpty() || limitStr.isEmpty()) {
            Toast.makeText(this, "Enter both bag weight and limit.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float weight = Float.parseFloat(weightStr);
            float limit = Float.parseFloat(limitStr);

            if (weight < 0 || limit <= 0) {
                resultText = "Enter positive values, limit must be > 0.";
            } else if (weight > limit) {
                resultText = "Status: Over limit by " + String.format("%.2f", weight - limit) + " kg!";
            } else if (weight < limit) {
                resultText = "Status: Under limit by " + String.format("%.2f", limit - weight) + " kg.";
            } else {
                resultText = "Status: Exactly at the limit!";
            }

            textBagWeightResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Status:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Status:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textBagWeightResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Status:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("BagWeightCheck Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Status:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextBagWeight.setText("");
        editTextBagLimit.setText("");
        resultText = "";
        textBagWeightResult.setText("Bag status will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
