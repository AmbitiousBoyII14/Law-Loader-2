package top.niunaijun.blackbox.core;

import android.content.pm.PackageManager;

import java.util.HashSet;
import java.util.Set;
import top.niunaijun.blackbox.utils.Slog;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.entity.pm.InstallResult;


public class GmsCore {
    private static final String TAG = "GmsCore";

    private static final HashSet<String> GOOGLE_APP = new HashSet<>();
    private static final HashSet<String> GOOGLE_SERVICE = new HashSet<>();
    public static final String GMS_PKG = "com.google.android.gms";
    public static final String GSF_PKG = "com.google.android.gsf";
    public static final String VENDING_PKG = "com.android.vending";

    static {
        GOOGLE_APP.add(VENDING_PKG);
        GOOGLE_APP.add("com.google.android.play.games");
        GOOGLE_APP.add("com.google.android.wearable.app");
        GOOGLE_APP.add("com.google.android.wearable.app.cn");

        
        GOOGLE_SERVICE.add(GMS_PKG);
        GOOGLE_SERVICE.add(GSF_PKG);
        GOOGLE_SERVICE.add("com.google.android.gsf.login");
        GOOGLE_SERVICE.add("com.google.android.backuptransport");
        GOOGLE_SERVICE.add("com.google.android.backup");
        GOOGLE_SERVICE.add("com.google.android.configupdater");
        GOOGLE_SERVICE.add("com.google.android.syncadapters.contacts");
        GOOGLE_SERVICE.add("com.google.android.feedback");
        GOOGLE_SERVICE.add("com.google.android.onetimeinitializer");
        GOOGLE_SERVICE.add("com.google.android.partnersetup");
        GOOGLE_SERVICE.add("com.google.android.setupwizard");
        GOOGLE_SERVICE.add("com.google.android.syncadapters.calendar");
    }

    public static boolean isGoogleService(String packageName) {
        return GOOGLE_SERVICE.contains(packageName);
    }

    public static boolean isGoogleAppOrService(String str) {
        return GOOGLE_APP.contains(str) || GOOGLE_SERVICE.contains(str);
    }

    /**
     * Install the host device's Google packages into one virtual user.
     * GMS and GSF are required; Play Store and the remaining Google apps are optional.
     * Never report success when the required host APKs are unavailable.
     */
    private static InstallResult installPackages(int userId) {
        BlackBoxCore core = BlackBoxCore.get();
        String[] required = new String[]{GMS_PKG, GSF_PKG};
        String[] optional = new String[]{
                VENDING_PKG,
                "com.google.android.play.games",
                "com.google.android.wearable.app",
                "com.google.android.wearable.app.cn",
                "com.google.android.gsf.login",
                "com.google.android.backuptransport",
                "com.google.android.backup",
                "com.google.android.configupdater",
                "com.google.android.syncadapters.contacts",
                "com.google.android.feedback",
                "com.google.android.onetimeinitializer",
                "com.google.android.partnersetup",
                "com.google.android.setupwizard",
                "com.google.android.syncadapters.calendar"
        };

        for (String packageName : required) {
            if (!isAvailableOnHost(packageName)) {
                return new InstallResult().installError(packageName,
                        "Required Google package is missing from the host device: " + packageName
                                + ". Install a compatible Google Mobile Services package on Android first.");
            }
        }

        java.util.ArrayList<String> newlyInstalled = new java.util.ArrayList<>();
        for (String packageName : required) {
            if (core.isInstalled(packageName, userId)) {
                continue;
            }
            InstallResult result = core.installPackageAsUser(packageName, userId);
            if (!result.success) {
                rollback(core, newlyInstalled, userId);
                return new InstallResult().installError(packageName,
                        "Failed to install " + packageName + ": " + safeMessage(result.msg));
            }
            newlyInstalled.add(packageName);
        }

        for (String packageName : optional) {
            if (!isAvailableOnHost(packageName) || core.isInstalled(packageName, userId)) {
                continue;
            }
            InstallResult result = core.installPackageAsUser(packageName, userId);
            if (result.success) {
                newlyInstalled.add(packageName);
            } else {
                // Optional companion apps must not make the core GMS installation fail.
                Slog.w(TAG, "Optional Google package could not be installed: " + packageName
                        + ": " + safeMessage(result.msg));
            }
        }
        return new InstallResult();
    }

    private static boolean isAvailableOnHost(String packageName) {
        try {
            BlackBoxCore.getContext().getPackageManager().getApplicationInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException ignored) {
            return false;
        }
    }

    private static String safeMessage(String message) {
        return message == null || message.length() == 0 ? "Unknown package installation error" : message;
    }

    private static void rollback(BlackBoxCore core, java.util.List<String> installed, int userId) {
        for (String packageName : installed) {
            try {
                core.uninstallPackageAsUser(packageName, userId);
            } catch (Throwable ignored) {
                Slog.w(TAG, "Could not roll back " + packageName);
            }
        }
    }

    public static InstallResult installGApps(int userId) {
        return installPackages(userId);
    }

    public static void uninstallGApps(int userId) {
        BlackBoxCore core = BlackBoxCore.get();
        for (String packageName : GOOGLE_SERVICE) {
            core.uninstallPackageAsUser(packageName, userId);
        }
        for (String packageName : GOOGLE_APP) {
            core.uninstallPackageAsUser(packageName, userId);
        }
    }

    public static void remove(String packageName) {
        GOOGLE_SERVICE.remove(packageName);
        GOOGLE_APP.remove(packageName);
    }


    public static boolean isSupportGms() {
        try {
            BlackBoxCore.getPackageManager().getPackageInfo(GMS_PKG, 0);
            return true;
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        return false;
    }

    public static boolean isInstalledGoogleService(int userId) {
        BlackBoxCore core = BlackBoxCore.get();
        return core.isInstalled(GMS_PKG, userId) && core.isInstalled(GSF_PKG, userId);
    }
}