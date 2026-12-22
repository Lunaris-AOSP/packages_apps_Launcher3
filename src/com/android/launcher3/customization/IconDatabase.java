package com.android.launcher3.customization;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

import com.android.launcher3.BuildConfig;
import com.android.launcher3.LauncherPrefs;
import com.android.launcher3.R;
import com.android.launcher3.icons.pack.IconPackManager;
import com.android.launcher3.util.ComponentKey;

public class IconDatabase {

    private static final String PREF_FILE_NAME = BuildConfig.APPLICATION_ID + ".ICON_DATABASE";
    public static final String KEY_ICON_PACK = "pref_icon_pack";
    public static final String KEY_DRAWER_ICON_PACK = "pref_drawer_icon_pack";
    public static final String VALUE_DEFAULT = "";
    public static final String VALUE_THEMED = "@themed";
    public static final String VALUE_GLOBAL = "@global";
    public static final String VALUE_SAME_AS_HOME = "@same";
    private static final String DRAWABLE_SEPARATOR = "::";

    public static String getGlobal(Context context) {
        return LauncherPrefs.getPrefs(context).getString(KEY_ICON_PACK, VALUE_DEFAULT);
    }

    public static String getSelection(Context context, IconSurface surface) {
        return surface == IconSurface.DRAWER
                ? LauncherPrefs.getPrefs(context)
                        .getString(KEY_DRAWER_ICON_PACK, VALUE_SAME_AS_HOME)
                : getGlobal(context);
    }

    public static void setSelection(Context context, IconSurface surface, String value) {
        if (surface == IconSurface.HOME) {
            setGlobal(context, value);
        } else if (VALUE_SAME_AS_HOME.equals(value)) {
            resetDrawer(context);
        } else {
            LauncherPrefs.getPrefs(context).edit().putString(KEY_DRAWER_ICON_PACK, value).apply();
        }
    }

    public static void resetDrawer(Context context) {
        LauncherPrefs.getPrefs(context).edit().remove(KEY_DRAWER_ICON_PACK).apply();
    }

    public static String getPack(Context context, IconSurface surface) {
        String selection = getSelection(context, surface);
        return VALUE_SAME_AS_HOME.equals(selection) ? getGlobal(context) : selection;
    }

    public static boolean isDrawerPackSeparate(Context context) {
        String selection = getSelection(context, IconSurface.DRAWER);
        return !VALUE_SAME_AS_HOME.equals(selection) && !selection.equals(getGlobal(context));
    }

    public static String getDrawerLabel(Context context) {
        String selection = getSelection(context, IconSurface.DRAWER);
        return VALUE_SAME_AS_HOME.equals(selection)
                ? context.getString(R.string.icon_surface_same_as_home)
                : getPackLabel(context, selection);
    }

    public static String getGlobalLabel(Context context) {
        if (context == null) return "Default";
        return getPackLabel(context, getGlobal(context));
    }

    private static String getPackLabel(Context context, String pkgName) {
        final String defaultLabel = context.getString(R.string.icon_pack_default_label);
        if (VALUE_DEFAULT.equals(pkgName)) {
            return defaultLabel;
        }

        final PackageManager pm = context.getPackageManager();
        try {
            final ApplicationInfo ai = pm.getApplicationInfo(pkgName, 0);
            return (String) pm.getApplicationLabel(ai);
        } catch (PackageManager.NameNotFoundException e) {
            return defaultLabel;
        }
    }

    public static void setGlobal(Context context, String value) {
        LauncherPrefs.getPrefs(context).edit().putString(KEY_ICON_PACK, value).apply();
    }

    public static void resetGlobal(Context context) {
        LauncherPrefs.getPrefs(context).edit().remove(KEY_ICON_PACK).apply();
    }

    public static String getByComponent(Context context, ComponentKey key, IconSurface surface) {
        String selection = getSelectionForComponent(context, key);
        if (VALUE_GLOBAL.equals(selection)) {
            return getPack(context, surface);
        }
        return VALUE_THEMED.equals(selection) ? VALUE_DEFAULT : selection;
    }

    public static String getSelectionForComponent(Context context, ComponentKey key) {
        String raw = getIconPackPrefs(context).getString(key.toString(), VALUE_GLOBAL);
        int idx = raw.indexOf(DRAWABLE_SEPARATOR);
        return idx == -1 ? raw : raw.substring(0, idx);
    }

    public static boolean shouldUseThemedIcon(
            Context context, ComponentKey key, IconSurface surface, boolean launcherSetting) {
        String selection = getSelectionForComponent(context, key);
        if (VALUE_DEFAULT.equals(selection)) return false;
        if (VALUE_THEMED.equals(selection)) return true;
        if (VALUE_GLOBAL.equals(selection) && launcherSetting) return true;
        return IconPackManager.get(context).supportsThemedIcon(key, surface);
    }

    public static void setForComponent(Context context, ComponentKey key, String value) {
        if (VALUE_GLOBAL.equals(value)) {
            resetForComponent(context, key);
            return;
        }
        getIconPackPrefs(context).edit().putString(key.toString(), value).apply();
    }
    
    public static void setExplicitIconForComponent(
            Context context, ComponentKey key, String packPackage, String drawableName) {
        getIconPackPrefs(context).edit()
                .putString(key.toString(), packPackage + DRAWABLE_SEPARATOR + drawableName)
                .apply();
    }

    public static String getExplicitDrawableForComponent(Context context, ComponentKey key) {
        String raw = getIconPackPrefs(context).getString(key.toString(), null);
        if (raw == null) return null;
        int idx = raw.indexOf(DRAWABLE_SEPARATOR);
        return idx == -1 ? null : raw.substring(idx + DRAWABLE_SEPARATOR.length());
    }

    public static void resetForComponent(Context context, ComponentKey key) {
        getIconPackPrefs(context).edit().remove(key.toString()).apply();
    }

    private static SharedPreferences getIconPackPrefs(Context context) {
        return context.getSharedPreferences(PREF_FILE_NAME, Context.MODE_PRIVATE);
    }
}
