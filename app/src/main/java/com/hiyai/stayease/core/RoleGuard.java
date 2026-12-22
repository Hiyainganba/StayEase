package com.hiyai.stayease.core;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.model.AccountStatus;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;

public class RoleGuard {
    private RoleGuard() {}

    public static void routeForUser(Context context, UserModel user) {
        if (user == null || user.getStatus() == AccountStatus.DISABLED) {
            AuthRepository repo = new AuthRepository(context);
            repo.logout();
            Intent intent = Routes.login(context);
            intent.putExtra("EXTRA_NOTICE", "Your account has been disabled.");
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
            return;
        }

        Intent intent;
        switch (user.getRole()) {
            case ADMIN:
                intent = Routes.adminDashboard(context);
                break;
            case STAFF:
                intent = Routes.staffDashboard(context);
                break;
            case GUEST:
            default:
                intent = Routes.guestDashboard(context);
                break;
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    public static boolean enforceRole(Activity activity, UserModel user, UserRole requiredRole) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        if (user == null || user.getStatus() == AccountStatus.DISABLED) {
            AuthRepository repo = new AuthRepository(activity);
            repo.logout();
            Intent intent = Routes.login(activity);
            intent.putExtra("EXTRA_NOTICE", "Your account has been disabled.");
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
            activity.finish();
            return false;
        }
        if (user.getRole() != requiredRole) {
            routeForUser(activity, user);
            activity.finish();
            return false;
        }
        return true;
    }
}
