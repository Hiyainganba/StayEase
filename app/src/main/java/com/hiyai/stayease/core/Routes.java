package com.hiyai.stayease.core;

import android.content.Context;
import android.content.Intent;

import com.hiyai.stayease.ui.admin.AdminDashboardActivity;
import com.hiyai.stayease.ui.admin.UserManagementActivity;
import com.hiyai.stayease.ui.auth.ForgotPasswordActivity;
import com.hiyai.stayease.ui.auth.LoginActivity;
import com.hiyai.stayease.ui.auth.RegisterActivity;
import com.hiyai.stayease.ui.dashboard.GuestDashboardActivity;
import com.hiyai.stayease.ui.dashboard.StaffDashboardActivity;
import com.hiyai.stayease.ui.profile.EditProfileActivity;

public class Routes {
    private Routes() {}

    public static Intent login(Context context) {
        return new Intent(context, LoginActivity.class);
    }

    public static Intent register(Context context) {
        return new Intent(context, RegisterActivity.class);
    }

    public static Intent forgotPassword(Context context) {
        return new Intent(context, ForgotPasswordActivity.class);
    }

    public static Intent editProfile(Context context) {
        return new Intent(context, EditProfileActivity.class);
    }

    public static Intent guestDashboard(Context context) {
        return new Intent(context, GuestDashboardActivity.class);
    }

    public static Intent staffDashboard(Context context) {
        return new Intent(context, StaffDashboardActivity.class);
    }

    public static Intent adminDashboard(Context context) {
        return new Intent(context, AdminDashboardActivity.class);
    }

    public static Intent userManagement(Context context) {
        return new Intent(context, UserManagementActivity.class);
    }
}
