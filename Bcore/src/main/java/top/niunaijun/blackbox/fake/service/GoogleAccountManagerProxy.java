package top.niunaijun.blackbox.fake.service;

import android.accounts.AccountManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import java.lang.reflect.Method;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.fake.hook.ClassInvocationStub;
import top.niunaijun.blackbox.fake.hook.MethodHook;
import top.niunaijun.blackbox.fake.hook.ProxyMethod;
import top.niunaijun.blackbox.utils.Slog;

/**
 * Google AccountManager proxy: passthrough + force Google login UI toward MicroG.
 * MicroG typically occupies com.google.android.gms inside the virtual user.
 */
public class GoogleAccountManagerProxy extends ClassInvocationStub {
    public static final String TAG = "GoogleAccountManagerProxy";

    private static final String[] MICROG_PACKAGES = new String[] {
            "com.google.android.gms",           // MicroG GmsCore (preferred when installed in VM)
            "com.google.android.gsf",
            "org.microg.gms.droidguard",
            "org.microg.gms",
            "com.mgoogle.android.gms"
    };

    public GoogleAccountManagerProxy() {
        super();
    }

    @Override
    protected Object getWho() {
        try {
            Context context = BlackBoxCore.getContext();
            if (context != null) {
                return AccountManager.get(context);
            }
        } catch (Exception e) {
            Slog.w(TAG, "Failed to get AccountManager instance", e);
        }
        return null;
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {
    }

    @Override
    public boolean isBadEnv() {
        return false;
    }

    private static Object passthrough(Object who, Method method, Object[] args) throws Throwable {
        return method.invoke(who, args);
    }

    /** Launch MicroG account UI when a Google login is requested. */
    public static boolean launchMicroGLogin(Context ctx) {
        if (ctx == null) return false;
        PackageManager pm = ctx.getPackageManager();
        String[] actions = new String[] {
                "com.google.android.gms.auth.LOGIN",
                AccountManager.ACTION_AUTHENTICATOR_INTENT,
                "android.settings.ADD_ACCOUNT_SETTINGS"
        };
        for (String pkg : MICROG_PACKAGES) {
            try {
                pm.getPackageInfo(pkg, 0);
            } catch (PackageManager.NameNotFoundException e) {
                continue;
            }
            // Try known MicroG login components
            String[][] components = new String[][] {
                    { pkg, "org.microg.gms.auth.login.LoginActivity" },
                    { pkg, "org.microg.gms.ui.MainSettingsActivity" },
                    { pkg, "org.microg.gms.ui.SettingsActivity" },
                    { pkg, "com.google.android.gms.auth.uiflows.minutemaid.MinuteMaidActivity" }
            };
            for (String[] c : components) {
                try {
                    Intent i = new Intent();
                    i.setComponent(new ComponentName(c[0], c[1]));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    i.putExtra(AccountManager.KEY_ACCOUNT_TYPE, "com.google");
                    ctx.startActivity(i);
                    Slog.d(TAG, "Launched MicroG login: " + c[0] + "/" + c[1]);
                    return true;
                } catch (Exception ignored) {
                }
            }
            // Package exists — open its launcher
            try {
                Intent launch = pm.getLaunchIntentForPackage(pkg);
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    ctx.startActivity(launch);
                    Slog.d(TAG, "Launched MicroG package launcher: " + pkg);
                    return true;
                }
            } catch (Exception ignored) {
            }
        }
        Slog.w(TAG, "No MicroG package found in this environment for Google login redirect");
        return false;
    }

    private static boolean isGoogleType(Object[] args) {
        if (args == null) return false;
        for (Object a : args) {
            if (a instanceof String && "com.google".equals(a)) return true;
        }
        return false;
    }

    @ProxyMethod("getAccounts")
    public static class GetAccounts extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            return passthrough(who, method, args);
        }
    }

    @ProxyMethod("getAccountsByType")
    public static class GetAccountsByType extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            return passthrough(who, method, args);
        }
    }

    @ProxyMethod("getPassword")
    public static class GetPassword extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            return passthrough(who, method, args);
        }
    }

    @ProxyMethod("getUserData")
    public static class GetUserData extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            return passthrough(who, method, args);
        }
    }

    @ProxyMethod("addAccount")
    public static class AddAccount extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            if (isGoogleType(args)) {
                Context ctx = BlackBoxCore.getContext();
                if (launchMicroGLogin(ctx)) {
                    Slog.d(TAG, "addAccount: redirected Google login to MicroG");
                }
            }
            return passthrough(who, method, args);
        }
    }

    @ProxyMethod("getAuthToken")
    public static class GetAuthToken extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            return passthrough(who, method, args);
        }
    }

    @ProxyMethod("peekAuthToken")
    public static class PeekAuthToken extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            return passthrough(who, method, args);
        }
    }

    @ProxyMethod("getAuthenticatorTypes")
    public static class GetAuthenticatorTypes extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            return passthrough(who, method, args);
        }
    }

    @ProxyMethod("hasFeatures")
    public static class HasFeatures extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            return passthrough(who, method, args);
        }
    }

    @ProxyMethod("removeAccount")
    public static class RemoveAccount extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            return passthrough(who, method, args);
        }
    }
}
