package com.github.debris.debrisclient.feat;

import com.github.debris.debrisclient.DebrisClient;
import com.github.debris.debrisclient.Platform;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public final class DesiredItem {
    public static final int CAPACITY = 6 * 9;
    private static final Path PATH = Platform.getConfigDir().resolve(DebrisClient.MOD_ID).resolve("desired_item.nbt");
    private static final ItemStackHandler TEMPLATES = new ItemStackHandler(CAPACITY);
    // Pickup and glow checks run per entity. Skip empty slots in these hot paths.
    private static final List<ItemStack> ACTIVE = new ArrayList<>();

    private DesiredItem() {
    }

    public static IItemHandler templates() {
        return TEMPLATES;
    }

    public static boolean matches(ItemStack stack) {
        return ACTIVE.isEmpty() || contains(stack);
    }

    private static boolean contains(ItemStack stack) {
        for (ItemStack template : ACTIVE) {
            if (ItemStack.areItemsEqual(template, stack) && ItemStack.areItemStackTagsEqual(template, stack)) return true;
        }
        return false;
    }

    public static int size() {
        return ACTIVE.size();
    }

    private static void refresh() {
        ACTIVE.clear();
        for (int i = 0; i < CAPACITY; i++) {
            ItemStack stack = TEMPLATES.getStackInSlot(i);
            if (!stack.isEmpty()) ACTIVE.add(stack);
        }
    }

    public static void add(ItemStack stack) {
        for (int i = 0; i < CAPACITY; i++) {
            if (TEMPLATES.getStackInSlot(i).isEmpty()) {
                set(i, stack);
                return;
            }
        }
    }

    public static void set(int slot, ItemStack stack) {
        if (stack.isEmpty() ? TEMPLATES.getStackInSlot(slot).isEmpty() : contains(stack)) return;
        TEMPLATES.setStackInSlot(slot, stack.isEmpty() ? ItemStack.EMPTY : ItemHandlerHelper.copyStackWithSize(stack, 1));
        refresh();
        save();
    }

    public static void load() {
        if (Files.notExists(PATH)) {
            TEMPLATES.setSize(CAPACITY);
            ACTIVE.clear();
            return;
        }
        try (InputStream input = Files.newInputStream(PATH)) {
            NBTTagCompound tag = CompressedStreamTools.readCompressed(input);
            tag.setInteger("Size", CAPACITY);
            TEMPLATES.deserializeNBT(tag);
            refresh();
        } catch (IOException | RuntimeException e) {
            DebrisClient.LOGGER.error("Failed to load item templates from " + PATH, e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Path temp = PATH.resolveSibling(PATH.getFileName() + ".tmp");
            CompressedStreamTools.writeCompressed(TEMPLATES.serializeNBT(), Files.newOutputStream(temp));
            Files.move(temp, PATH, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            DebrisClient.LOGGER.error("Failed to save item templates to " + PATH, e);
        }
    }
}
