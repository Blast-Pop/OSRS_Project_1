package com.aibot.dreambot.world;

import com.aibot.dreambot.util.BotLogger;
import org.dreambot.api.methods.container.impl.Inventory;
import org.dreambot.api.wrappers.items.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Tracks the local player's inventory contents.
 */
public class InventoryTracker {

    private static final BotLogger LOG = BotLogger.get(InventoryTracker.class);

    private final List<InventoryItemSnapshot> cachedItems = new ArrayList<>();
    private int lastKnownCount = -1;

    /**
     * Fetch the latest inventory state from DreamBot.
     */
    public void refreshInventory() {
        List<Item> all = Inventory.all();
        if (all == null) {
            LOG.debug("Inventory refresh skipped: DreamBot inventory not yet available.");
            return;
        }

        cachedItems.clear();
        for (Item item : all) {
            if (item == null) {
                continue;
            }
            cachedItems.add(new InventoryItemSnapshot(
                    item.getSlot(),
                    sanitize(item.getName()),
                    item.getID(),
                    Math.max(1, item.getAmount()),
                    item.isStackable(),
                    item.isNoted()));
        }

        int currentCount = cachedItems.size();
        if (currentCount != lastKnownCount) {
            LOG.info("Inventory updated: " + currentCount + " slots occupied.");
            lastKnownCount = currentCount;
        } else {
            LOG.trace("Inventory refresh: " + currentCount + " items detected (unchanged).");
        }
    }

    /**
     * Retrieve the full list of inventory items.
     */
    public List<InventoryItemSnapshot> getCachedItems() {
        return Collections.unmodifiableList(cachedItems);
    }

    /**
     * Attempt to locate an item by its name in the cached inventory.
     */
    public Optional<InventoryItemSnapshot> findItemByName(String itemName) {
        if (itemName == null || itemName.isEmpty()) {
            return Optional.empty();
        }
        String target = itemName.toLowerCase(Locale.ENGLISH);
        return cachedItems.stream()
                .filter(item -> item.getName() != null && item.getName().toLowerCase(Locale.ENGLISH).equals(target))
                .findFirst();
    }

    /**
     * Check whether an item with the specified ID is present.
     */
    public boolean hasItemById(int itemId) {
        return cachedItems.stream().anyMatch(item -> item.getId() == itemId);
    }

    /**
     * Reset inventory tracking data between sessions.
     */
    public void reset() {
        cachedItems.clear();
        lastKnownCount = -1;
        LOG.debug("Inventory tracker reset.");
    }

    private String sanitize(String raw) {
        return raw == null ? "" : raw.trim();
    }
}
