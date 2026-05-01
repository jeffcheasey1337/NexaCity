// ════════════════════════════════════════════════════════
// DeepLinkHandler.java — обработка nexacity:// ссылок
// ════════════════════════════════════════════════════════
package com.nexacity.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.navigation.*;
import androidx.navigation.fragment.NavHostFragment;

public class DeepLinkHandler {

    // Схема: nexacity://app/{module}/{id}
    // Примеры:
    //   nexacity://app/orders/42
    //   nexacity://app/rides/10
    //   nexacity://app/products/100
    //   nexacity://app/events/5
    //   nexacity://app/chats/3
    //   nexacity://app/profile

    private final NavController navController;

    public DeepLinkHandler(NavController navController) {
        this.navController = navController;
    }

    public boolean handle(Uri uri) {
        if (uri == null) return false;
        if (!"nexacity".equals(uri.getScheme())) return false;

        String path = uri.getPath(); // "/orders/42"
        if (path == null) return false;

        String[] segments = path.replaceFirst("^/", "").split("/");
        if (segments.length == 0) return false;

        String module = segments[0];
        long id = segments.length > 1 ? parseLong(segments[1]) : 0;

        return navigate(module, id, uri);
    }

    private boolean navigate(String module, long id, Uri uri) {
        Bundle args = new Bundle();
        if (id > 0) args.putLong("id", id);

        try {
            switch (module) {
                case "orders" -> {
                    args.putLong("orderId", id);
                    navController.navigate(R.id.orderTrackingFragment, args);
                }
                case "rides" -> {
                    args.putLong("rideId", id);
                    navController.navigate(R.id.rideTrackingFragment, args);
                }
                case "products" -> {
                    args.putLong("productId", id);
                    navController.navigate(R.id.productDetailFragment, args);
                }
                case "events" -> {
                    args.putLong("eventId", id);
                    navController.navigate(R.id.eventDetailFragment, args);
                }
                case "chats" -> {
                    args.putLong("chatId", id);
                    navController.navigate(R.id.chatFragment, args);
                }
                case "tickets" -> {
                    navController.navigate(R.id.homeFragment, args);
                }
                case "courses" -> {
                    args.putLong("courseId", id);
                    navController.navigate(R.id.courseDetailFragment, args);
                }
                case "rentals" -> {
                    args.putLong("rentalId", id);
                    navController.navigate(R.id.rentalDetailFragment, args);
                }
                case "profile" -> {
                    navController.navigate(R.id.profileFragment);
                }
                case "promo" -> {
                    // Открыть маркет с промокодом
                    args.putString("promoCode", uri.getQueryParameter("code"));
                    navController.navigate(R.id.marketFragment, args);
                }
                default -> { return false; }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s); }
        catch (NumberFormatException e) { return 0; }
    }

    // ── Построить Deep Link URI ───────────────────────────
    public static Uri order(long orderId) {
        return Uri.parse("nexacity://app/orders/" + orderId);
    }
    public static Uri ride(long rideId) {
        return Uri.parse("nexacity://app/rides/" + rideId);
    }
    public static Uri product(long productId) {
        return Uri.parse("nexacity://app/products/" + productId);
    }
    public static Uri event(long eventId) {
        return Uri.parse("nexacity://app/events/" + eventId);
    }
    public static Uri chat(long chatId) {
        return Uri.parse("nexacity://app/chats/" + chatId);
    }
    public static Uri promo(String code) {
        return Uri.parse("nexacity://app/promo?code=" + code);
    }
}

// ════════════════════════════════════════════════════════
// PushNavigationService.java — FCM push → deep link навигация
// ════════════════════════════════════════════════════════