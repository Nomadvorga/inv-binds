package dev.invb.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;

final class InvBindsConfig {
    static final int BIND_COUNT = 10;
    static final int DISABLED_SLOT = -1;
    static final int MIN_SLOT = 9;
    static final int MAX_SLOT = 45;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("invbinds.json");

    int[] slots = {
            22,
            DISABLED_SLOT, DISABLED_SLOT, DISABLED_SLOT, DISABLED_SLOT,
            DISABLED_SLOT, DISABLED_SLOT, DISABLED_SLOT, DISABLED_SLOT, DISABLED_SLOT
    };
    boolean showSlotNumbers;

    static InvBindsConfig load() {
        if (!Files.isRegularFile(PATH)) {
            InvBindsConfig config = new InvBindsConfig();
            config.save();
            return config;
        }

        try (Reader reader = Files.newBufferedReader(PATH)) {
            InvBindsConfig loaded = GSON.fromJson(reader, InvBindsConfig.class);
            if (loaded == null) {
                return new InvBindsConfig();
            }
            loaded.normalize();
            return loaded;
        } catch (Exception ignored) {
            return new InvBindsConfig();
        }
    }

    void save() {
        normalize();
        Path temporary = PATH.resolveSibling(PATH.getFileName() + ".tmp");
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(temporary)) {
                GSON.toJson(this, writer);
            }
            try {
                Files.move(temporary, PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicMoveUnsupported) {
                Files.move(temporary, PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ignored) {
            // A failed save must not crash the game.
        }
    }

    int slot(int index) {
        return slots[index];
    }

    void setSlot(int index, int slot) {
        slots[index] = isValidOrDisabled(slot) ? slot : DISABLED_SLOT;
    }

    boolean showSlotNumbers() {
        return showSlotNumbers;
    }

    void setShowSlotNumbers(boolean showSlotNumbers) {
        this.showSlotNumbers = showSlotNumbers;
    }

    private void normalize() {
        if (slots == null) {
            slots = new int[BIND_COUNT];
            Arrays.fill(slots, DISABLED_SLOT);
        } else if (slots.length != BIND_COUNT) {
            int[] normalized = new int[BIND_COUNT];
            Arrays.fill(normalized, DISABLED_SLOT);
            System.arraycopy(slots, 0, normalized, 0, Math.min(slots.length, BIND_COUNT));
            slots = normalized;
        }

        for (int i = 0; i < slots.length; i++) {
            if (!isValidOrDisabled(slots[i])) {
                slots[i] = DISABLED_SLOT;
            }
        }
    }

    private static boolean isValidOrDisabled(int slot) {
        return slot == DISABLED_SLOT || slot >= MIN_SLOT && slot <= MAX_SLOT;
    }
}
