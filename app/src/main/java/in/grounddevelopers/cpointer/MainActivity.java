package in.grounddevelopers.cpointer;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText inputAmount, inputInterestPercent;
    private AppCompatButton btnCalculate, btnCopyResult, btnShareResult, btnResetResult;
    private CardView resultCard;
    private TextView textInterestResult, textTotalResult;

    private String interestFormatted = "";
    private String totalFormatted = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputAmount = findViewById(R.id.inputAmount);
        inputInterestPercent = findViewById(R.id.inputInterestPercent);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopyResult = findViewById(R.id.btnCopyResult);
        btnShareResult = findViewById(R.id.btnShareResult);
        btnResetResult = findViewById(R.id.btnResetResult);
        resultCard = findViewById(R.id.resultCardInterestCut);
        textInterestResult = findViewById(R.id.textInterestResult);
        textTotalResult = findViewById(R.id.textTotalResult);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateInterest();
            }
        });

        btnCopyResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyResults();
            }
        });

        btnShareResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shareResults();
            }
        });

        btnResetResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetAll();
            }
        });
    }

    private void calculateInterest() {
        String amountStr = inputAmount.getText().toString().trim();
        String percentStr = inputInterestPercent.getText().toString().trim();

        if (amountStr.isEmpty() || percentStr.isEmpty()) {
            Toast.makeText(this, "Enter both amount and interest %", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        double percent;
        try {
            amount = Double.parseDouble(amountStr);
            percent = Double.parseDouble(percentStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount < 0 || percent < 0) {
            Toast.makeText(this, "Values must be non-negative", Toast.LENGTH_SHORT).show();
            return;
        }

        double interest = amount * percent / 100.0;
        double total = amount + interest;

        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.getDefault());
        interestFormatted = currency.format(interest);
        totalFormatted = currency.format(total);

        textInterestResult.setText("Interest: " + interestFormatted);
        textTotalResult.setText("Total: " + totalFormatted);
        resultCard.setVisibility(View.VISIBLE);
    }

    private void copyResults() {
        if (interestFormatted.isEmpty() || totalFormatted.isEmpty()) {
            Toast.makeText(this, "Nothing to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        String text = "Interest: " + interestFormatted + "\nTotal: " + totalFormatted;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("InterestCut Result", text);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Clipboard not available", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareResults() {
        if (interestFormatted.isEmpty() || totalFormatted.isEmpty()) {
            Toast.makeText(this, "Nothing to share", Toast.LENGTH_SHORT).show();
            return;
        }
        String text = "Interest: " + interestFormatted + "\nTotal: " + totalFormatted;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(shareIntent, "Share InterestCut Result"));
    }

    private void resetAll() {
        inputAmount.setText("");
        inputInterestPercent.setText("");
        interestFormatted = "";
        totalFormatted = "";
        textInterestResult.setText("Interest: 0.00");
        textTotalResult.setText("Total: 0.00");
        resultCard.setVisibility(View.GONE);
    }
}