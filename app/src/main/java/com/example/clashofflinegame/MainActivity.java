package com.example.clashofflinegame;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

public class MainActivity extends AppCompatActivity {
    private GameView gameView;
    private TextView tvGold, tvElixir, tvGems, tvShards, tvPlayerId;
    private Button btnCopyId, btnShop;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gameView = findViewById(R.id.gameView);
        tvGold = findViewById(R.id.tvGold);
        tvElixir = findViewById(R.id.tvElixir);
        tvGems = findViewById(R.id.tvGems);
        tvShards = findViewById(R.id.tvShards);
        tvPlayerId = findViewById(R.id.tvPlayerId);
        btnCopyId = findViewById(R.id.btnCopyId);
        btnShop = findViewById(R.id.btnShop);

        // عرض الـ ID
        tvPlayerId.setText("ID: " + gameView.getPlayer().getId());

        btnCopyId.setOnClickListener(v -> copyPlayerId());
        btnShop.setOnClickListener(v -> openShop());

        updateResourcesUI();
    }

    private void copyPlayerId() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Player ID", gameView.getPlayer().getId());
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "تم نسخ الـ ID!", Toast.LENGTH_SHORT).show();
    }

    private void openShop() {
        copyPlayerId(); // نسخ الـ ID تلقائياً عند فتح المتجر
        try {
            // محاولة فتح تطبيق جيب (Jaib)
            Intent intent = getPackageManager().getLaunchIntentForPackage("com.jaib.app");
            if (intent != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "تطبيق جيب غير مثبت!", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "حدث خطأ أثناء فتح التطبيق", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateResourcesUI() {
        // تحديث الواجهة كل ثانية (يمكن استخدام Handler)
        tvGold.setText("الذهب: " + gameView.getPlayer().getGold());
        tvElixir.setText("الإكسير: " + gameView.getPlayer().getElixir());
        tvGems.setText("الجواهر: " + gameView.getPlayer().getGems());
        tvShards.setText("الشدات: " + gameView.getPlayer().getShards());
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameView.resume();
        // تحديث الموارد عند العودة للشاشة
        updateResourcesUI();
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameView.pause();
    }
}