package com.nexacity.app.share;

import android.content.Context;
import android.content.Intent;
import android.graphics.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import com.bumptech.glide.Glide;
import com.nexacity.app.model.*;
import java.io.*;
import java.util.concurrent.ExecutionException;

/**
 * ShareManager — генерирует красивую превью-карточку и шарит через системный ShareSheet.
 *
 * Использование:
 *   ShareManager.get(context).shareProduct(product);
 *   ShareManager.get(context).shareEvent(event);
 *   ShareManager.get(context).sharePromo("NEXA30", 30);
 *   ShareManager.get(context).shareRental(rental);
 */
public class ShareManager {

    private static volatile ShareManager INSTANCE;
    private final Context ctx;

    private ShareManager(Context ctx) { this.ctx = ctx.getApplicationContext(); }

    public static ShareManager get(Context ctx) {
        if (INSTANCE == null) synchronized (ShareManager.class) {
            if (INSTANCE == null) INSTANCE = new ShareManager(ctx.getApplicationContext());
        }
        return INSTANCE;
    }

    // ── Поделиться товаром ────────────────────────────────
    public void shareProduct(ProductModel product) {
        String text = buildProductText(product);
        shareWithImageAsync(product.imageUrls != null && !product.imageUrls.isEmpty()
            ? product.imageUrls.get(0) : null, text);
    }

    private String buildProductText(ProductModel p) {
        StringBuilder sb = new StringBuilder();
        sb.append("🛍️ ").append(p.title).append("\n");
        sb.append("💰 ").append(String.format("%.0f ₽", p.price));
        if (p.oldPrice > 0 && p.oldPrice > p.price) {
            int pct = (int)(100 - p.price / p.oldPrice * 100);
            sb.append(" (-").append(pct).append("%)");
        }
        sb.append("\n");
        if (p.rating > 0) sb.append("⭐ ").append(p.rating).append("\n");
        sb.append("\n📲 Открыть в NexaCity:\n");
        sb.append("nexacity://app/products/").append(p.id);
        return sb.toString();
    }

    // ── Поделиться событием ───────────────────────────────
    public void shareEvent(EventModel event) {
        StringBuilder sb = new StringBuilder();
        sb.append("🎭 ").append(event.title).append("\n");
        sb.append("📍 ").append(event.venue).append(", ").append(event.city).append("\n");
        if (event.minPrice > 0)
            sb.append("🎟 от ").append(String.format("%.0f ₽", event.minPrice)).append("\n");
        sb.append("\n📲 nexacity://app/events/").append(event.id);
        shareWithImageAsync(event.imageUrl, sb.toString());
    }

    // ── Поделиться промокодом ─────────────────────────────
    public void sharePromo(String code, int discountPct) {
        String text = "🎁 Получи скидку " + discountPct + "% в NexaCity!\n\n"
            + "Промокод: " + code + "\n\n"
            + "📲 Скачай приложение NexaCity и применяй промокод при оформлении заказа.\n"
            + "nexacity://app/promo?code=" + code;
        shareText(text);
    }

    // ── Поделиться арендой ────────────────────────────────
    public void shareRental(RentalModel rental) {
        StringBuilder sb = new StringBuilder();
        sb.append("🏠 ").append(rental.title).append("\n");
        sb.append("📍 ").append(rental.city).append("\n");
        sb.append("💰 ").append(String.format("%.0f ₽/ночь", rental.pricePerNight)).append("\n");
        if (rental.rooms > 0) sb.append("🚪 ").append(rental.rooms).append(" комн. · ");
        if (rental.areaSqm > 0) sb.append(String.format("%.0f м²", rental.areaSqm)).append("\n");
        sb.append("\n📲 nexacity://app/rentals/").append(rental.id);
        shareWithImageAsync(
            rental.imageUrls != null && !rental.imageUrls.isEmpty()
                ? rental.imageUrls.get(0) : null,
            sb.toString()
        );
    }

    // ── Поделиться курсом ─────────────────────────────────
    public void shareCourse(CourseModel course) {
        StringBuilder sb = new StringBuilder();
        sb.append("📚 ").append(course.title).append("\n");
        sb.append("🎓 Уровень: ").append(course.level).append("\n");
        if (course.isFree) sb.append("✅ Бесплатно!\n");
        else sb.append("💰 ").append(String.format("%.0f ₽", course.price)).append("\n");
        sb.append("⭐ ").append(course.rating).append(" · ")
          .append(course.studentsCount).append(" студентов\n");
        sb.append("\n📲 nexacity://app/courses/").append(course.id);
        shareWithImageAsync(course.imageUrl, sb.toString());
    }

    // ── Внутренние методы ─────────────────────────────────

    /** Простой текстовый шаринг без изображения */
    public void shareText(String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        ctx.startActivity(Intent.createChooser(intent, "Поделиться через")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    /** Шаринг с изображением — загружает картинку в фоне */
    private void shareWithImageAsync(@androidx.annotation.Nullable String imageUrl,
                                      String text) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            shareText(text);
            return;
        }

        new Thread(() -> {
            try {
                // Скачать bitmap через Glide (синхронно, мы уже в фоновом потоке)
                Bitmap bitmap = Glide.with(ctx)
                    .asBitmap()
                    .load(imageUrl)
                    .submit(512, 512)
                    .get();

                // Сохранить во временный файл
                File cacheFile = new File(ctx.getCacheDir(), "share_image.jpg");
                FileOutputStream fos = new FileOutputStream(cacheFile);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                fos.flush(); fos.close();
                bitmap.recycle();

                Uri imageUri = FileProvider.getUriForFile(ctx,
                    ctx.getPackageName() + ".provider", cacheFile);

                // Запустить Intent из main thread
                android.os.Handler mainHandler =
                    new android.os.Handler(android.os.Looper.getMainLooper());
                mainHandler.post(() -> {
                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("image/jpeg");
                    intent.putExtra(Intent.EXTRA_TEXT, text);
                    intent.putExtra(Intent.EXTRA_STREAM, imageUri);
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    ctx.startActivity(Intent.createChooser(intent, "Поделиться через")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                });

            } catch (InterruptedException | ExecutionException | IOException e) {
                // Fallback: шарим без изображения
                android.os.Handler mainHandler =
                    new android.os.Handler(android.os.Looper.getMainLooper());
                mainHandler.post(() -> shareText(text));
            }
        }).start();
    }
}
