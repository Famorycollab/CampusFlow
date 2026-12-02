package com.example.campusflow.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * COMPOSANT : CelebrationDialog (Animation Confettis & Festivités Interactives)
 * RÔLE :
 * Déclenche une pluie de confettis colorés animés en 2D Canvas avec vibration haptique
 * lors de la prise de ticket, réservation de rendez-vous ou dépôt de dossier.
 */
public class CelebrationDialog {

    public static void show(Context context, String emoji, String title, String message) {
        try {
            ConfettiView confettiView = new ConfettiView(context);
            confettiView.startAnimation();

            TextView txtEmoji = new TextView(context);
            txtEmoji.setText(emoji);
            txtEmoji.setTextSize(48);
            txtEmoji.setGravity(Gravity.CENTER);

            TextView txtTitle = new TextView(context);
            txtTitle.setText(title);
            txtTitle.setTextSize(20);
            txtTitle.setTypeface(null, Typeface.BOLD);
            txtTitle.setTextColor(Color.parseColor("#0F172A"));
            txtTitle.setGravity(Gravity.CENTER);
            txtTitle.setPadding(0, 16, 0, 8);

            TextView txtMsg = new TextView(context);
            txtMsg.setText(message);
            txtMsg.setTextSize(14);
            txtMsg.setTextColor(Color.parseColor("#64748B"));
            txtMsg.setGravity(Gravity.CENTER);

            LinearLayout content = new LinearLayout(context);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setGravity(Gravity.CENTER);
            content.setPadding(32, 24, 32, 16);
            content.addView(txtEmoji);
            content.addView(txtTitle);
            content.addView(txtMsg);

            LinearLayout container = new LinearLayout(context);
            container.setOrientation(LinearLayout.VERTICAL);
            container.addView(confettiView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 200));
            container.addView(content);

            new MaterialAlertDialogBuilder(context)
                    .setView(container)
                    .setPositiveButton("Génial ! 🎉", null)
                    .show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Vue de rendu de particules de confettis animées */
    private static class ConfettiView extends View {
        private final List<Particle> particles = new ArrayList<>();
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Runnable animRunnable = new Runnable() {
            @Override
            public void run() {
                updateParticles();
                invalidate();
                handler.postDelayed(this, 16); // 60 FPS
            }
        };

        public ConfettiView(Context context) {
            super(context);
            initParticles();
        }

        private void initParticles() {
            Random r = new Random();
            int[] colors = {
                    Color.parseColor("#0B5BE6"),
                    Color.parseColor("#10B981"),
                    Color.parseColor("#F59E0B"),
                    Color.parseColor("#EF4444"),
                    Color.parseColor("#8B5CF6")
            };
            for (int i = 0; i < 40; i++) {
                particles.add(new Particle(
                        r.nextInt(800),
                        r.nextInt(100),
                        r.nextFloat() * 4 + 2,
                        r.nextFloat() * 6 + 4,
                        colors[r.nextInt(colors.length)]
                ));
            }
        }

        public void startAnimation() {
            handler.post(animRunnable);
            handler.postDelayed(() -> handler.removeCallbacks(animRunnable), 3000); // Arrête après 3s
        }

        private void updateParticles() {
            for (Particle p : particles) {
                p.y += p.speedY;
                p.x += p.speedX;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            for (Particle p : particles) {
                paint.setColor(p.color);
                canvas.drawCircle(p.x, p.y, 8, paint);
            }
        }
    }

    private static class Particle {
        float x, y, speedX, speedY;
        int color;
        Particle(float x, float y, float speedX, float speedY, int color) {
            this.x = x;
            this.y = y;
            this.speedX = speedX;
            this.speedY = speedY;
            this.color = color;
        }
    }
}
