package io.github.itzispyder.clickcrystals.client.system;

import io.github.itzispyder.clickcrystals.Global;
import io.github.itzispyder.clickcrystals.gui.GuiElement;
import io.github.itzispyder.clickcrystals.gui.Positionable;
import io.github.itzispyder.clickcrystals.gui.elements.overviewmode.CategoryElement;
import io.github.itzispyder.clickcrystals.gui.elements.overviewmode.SearchCategoryElement;
import io.github.itzispyder.clickcrystals.gui.hud.Hud;
import io.github.itzispyder.clickcrystals.gui.screens.modulescreen.OverviewScreen;
import io.github.itzispyder.clickcrystals.modules.Module;
import io.github.itzispyder.clickcrystals.modules.ModuleData;
import io.github.itzispyder.clickcrystals.modules.ModuleFile;
import io.github.itzispyder.clickcrystals.modules.ModuleSetting;
import io.github.itzispyder.clickcrystals.modules.keybinds.Keybind;
import io.github.itzispyder.clickcrystals.modules.settings.SettingSection;
import io.github.itzispyder.clickcrystals.util.FileValidationUtils;
import io.github.itzispyder.clickcrystals.util.misc.Pair;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Config implements JsonSerializable<Config>, Global {

    public static final String PATH = "." + modId + "/";
    public static final String PATH_SCRIPTS = PATH + "scripts/";
    public static final String PATH_PROFILES = PATH + "profiles/";
    public static final String PATH_CONFIG_PROFILE = PATH + "profiles.json";
    public static final String PATH_CONFIG = PATH + "config.json";
    public static final String PATH_LOG = PATH + "current.log";
    public static final String PATH_DATA = PATH + ".data/";

    // keybind settings that can hold a legacy GLFW key code in configs saved before 26.3
    private static final Set<String> LEGACY_KEYBIND_SETTINGS = Set.of(
            "module-toggle-keybind",
            "message-resend-keybind",
            "zoom-key"
    );

    private boolean hasPlayedBefore;
    private boolean overviewMode;
    private boolean disableCustomLoading;
    private boolean disableModuleToggleBroadcast;
    private boolean disableScriptChatErrors;
    private boolean modMenuIntegration;
    private boolean devMode;
    private boolean keybindsMigrated;
    private int readAnnouncementCount;
    private final Map<String, Integer> keybindEntries;
    private final Map<String, Positionable.Dimension> positionEntries;
    private final Map<String, Pair<Positionable.Dimension, Boolean>> overviewScreenEntries;
    private final Map<String, ModuleFile> moduleEntries;
    private String customPath;

    public Config() {
        this.keybindEntries = new HashMap<>();
        this.positionEntries = new HashMap<>();
        this.overviewScreenEntries = new HashMap<>();
        this.moduleEntries = new HashMap<>();
    }

    public Config(String customPath) {
        this();
        this.customPath = customPath;
    }

    @Override
    public File getFile() {
        return new File(customPath != null && !customPath.isEmpty() ? customPath : PATH_CONFIG);
    }

    public void saveKeybind(Keybind bind) {
        keybindEntries.put(bind.getId(), bind.getKey());
    }

    public void saveHud(Hud hud) {
        positionEntries.put(hud.getId(), hud.getDimensions());
    }

    public void saveOverviewScreen(OverviewScreen screen) {
        for (GuiElement child : screen.getChildren()) {
            if (child instanceof CategoryElement e) {
                overviewScreenEntries.put(e.getCategory().name(), Pair.of(e.getDimensions(), e.isCollapsed()));
            }
            else if (child instanceof SearchCategoryElement e) {
                overviewScreenEntries.put("search-category-element", Pair.of(e.getDimensions(), false));
            }
        }
    }

    public void saveModule(Module module) {
        moduleEntries.put(module.getId(), new ModuleFile(module));
    }

    public void saveKeybinds() {
        this.keybindEntries.clear();
        system.keybinds().forEach(this::saveKeybind);
    }

    public void saveHuds() {
        this.positionEntries.clear();
        system.huds().values().forEach(this::saveHud);
    }

    public void saveModules() {
        this.moduleEntries.clear();
        system.collectModules().forEach(this::saveModule);
    }

    public void loadKeybinds() {
        for (Keybind b : system.keybinds()) {
            b.setKey(keybindEntries.getOrDefault(b.getId(), b.getDefaultKey()));
        }
    }

    public void loadHuds() {
        for (Hud h : system.huds().values()) {
            Positionable.Dimension d = positionEntries.getOrDefault(h.getId(), h.getDefaultDimension());
            h.setX(d.x);
            h.setY(d.y);
        }
    }

    public void setDevMode(boolean devMode) {
        this.devMode = devMode;
    }

    public boolean isDev() {
        return devMode;
    }

    public void loadModules() {
        system.collectModules().forEach(this::loadModule);
    }

    public void loadOverviewScreen(OverviewScreen screen) {
        for (GuiElement child : screen.getChildren()) {
            if (child instanceof CategoryElement e) {
                var d = overviewScreenEntries.get(e.getCategory().name());
                if (d != null) {
                    e.moveTo(d.left.x, d.left.y);
                    e.setCollapsed(d.right);
                }
            }
            else if (child instanceof SearchCategoryElement e) {
                var d = overviewScreenEntries.get("search-category-element");
                if (d != null) {
                    e.moveTo(d.left.x, d.left.y);
                }
            }
        }
    }

    public void loadModule(Module module) {
        ModuleFile f = moduleEntries.getOrDefault(module.getId(), new ModuleFile(module));

        if (f == null) {
            throw new IllegalStateException("Failed to load module '%s'".formatted(module.getId()));
        }
        else {
            ModuleData data = module.getData();
            for (SettingSection section : data.getSettingSections()) {
                for (ModuleSetting<?> setting : section.getSettings()) {
                    f.revert(setting);
                }
            }
        }
    }

    /**
     * Update fix for 26.3: keybinds used GLFW key codes before and use SDL scancodes now, so codes saved
     * by older versions are converted once, before any config is loaded. Called from ClickCrystals' static
     * "provide update fixes here" block, right after the old folder has been renamed. Profiles can also
     * appear while the game runs, so ProfileManager converts them before switching.
     */
    public static void migrateLegacyKeybinds() {
        migrateLegacyKeybinds(new File(PATH_CONFIG));

        File[] profiles = new File(PATH_PROFILES).listFiles(f -> f.getName().endsWith(".json"));
        if (profiles != null)
            for (File profile : profiles)
                migrateLegacyKeybinds(profile);
    }

    public static void migrateLegacyKeybinds(File file) {
        Config config = JsonSerializable.load(file, Config.class, new Config(file.getPath()));
        if (config.keybindsMigrated) {
            return;
        }

        config.keybindEntries.replaceAll((id, key) -> Keybind.fromLegacyKey(key));
        for (ModuleFile module : config.moduleEntries.values()) {
            module.getIntegerEntries().replaceAll((id, key) ->
                    LEGACY_KEYBIND_SETTINGS.contains(id) ? Keybind.fromLegacyKey(key) : key);
        }

        config.keybindsMigrated = true;
        FileValidationUtils.quickWrite(file, config.serialize(true));
    }

    public void loadEntireConfig() {
        this.loadKeybinds();
        this.loadHuds();
        this.loadModules();
    }

    public Map<String, Integer> getKeybindEntries() {
        return keybindEntries;
    }

    public Map<String, Positionable.Dimension> getPositionEntries() {
        return positionEntries;
    }

    public Map<String, Pair<Positionable.Dimension, Boolean>> getOverviewScreenEntries() {
        return overviewScreenEntries;
    }

    public Map<String, ModuleFile> getModuleEntries() {
        return moduleEntries;
    }

    public boolean hasPlayedBefore() {
        return hasPlayedBefore;
    }

    public void markPlayedBefore() {
        if (!hasPlayedBefore) {
            hasPlayedBefore = true;
            save();
        }
    }

    public boolean isOverviewMode() {
        return overviewMode;
    }

    public void setOverviewMode(boolean overviewMode) {
        this.overviewMode = overviewMode;
    }

    public boolean isDisableCustomLoading() {
        return disableCustomLoading;
    }

    public void setDisableCustomLoading(boolean disableCustomLoading) {
        this.disableCustomLoading = disableCustomLoading;
    }

    public void setDisableModMenuIntegration(boolean modMenuIntegration) {
        this.modMenuIntegration = modMenuIntegration;
    }

    public boolean isDisableModMenuIntegration() {
        return modMenuIntegration;
    }

    public boolean isDisableModuleToggleBroadcast() {
        return disableModuleToggleBroadcast;
    }

    public void setDisableModuleToggleBroadcast(boolean disableModuleToggleBroadcast) {
        this.disableModuleToggleBroadcast = disableModuleToggleBroadcast;
    }

    public boolean isDisableScriptChatErrors() {
        return disableScriptChatErrors;
    }

    public void setDisableScriptChatErrors(boolean disableScriptChatErrors) {
        this.disableScriptChatErrors = disableScriptChatErrors;
    }

    public String getCustomPath() {
        return customPath;
    }

    public void setCustomPath(String customPath) {
        this.customPath = customPath;
    }

    public int getReadAnnouncementCount() {
        return readAnnouncementCount;
    }

    public void setReadAnnouncementCount(int readAnnouncementCount) {
        this.readAnnouncementCount = readAnnouncementCount;
    }
}
