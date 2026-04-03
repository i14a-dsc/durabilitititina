package dev.i14a.durabititina;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

public class DurabititinaConfigScreen extends Screen {

    private static final int PADDING    = 8;
    private static final int HEADER_H   = 50;
    private static final int FOOTER_H   = 36;
    private static final int ROW_H      = 24;
    private static final int CAT_BTN_W  = 36;

    private final Screen parent;

    private record ItemEntry(String id, ItemStack stack) {}

    private static class Category {
        final String modId;
        final List<ItemEntry> items = new ArrayList<>();
        boolean collapsed = false;

        Category(String modId) { this.modId = modId; }

        List<ItemEntry> filtered(String query) {
            if (query.isEmpty()) return items;
            return items.stream()
                .filter(e -> e.id().contains(query)
                          || e.stack().getHoverName().getString().toLowerCase(Locale.ROOT).contains(query))
                .toList();
        }
    }

    private final List<Category> categories = new ArrayList<>();

    private EditBox searchBox;
    private String searchQuery = "";
    private int scrollOffset = 0;
    private int maxScroll    = 0;

    public DurabititinaConfigScreen(Screen parent) {
        super(Component.literal("Durabititina Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        buildCategories();

        searchBox = new EditBox(font, PADDING, HEADER_H - 22, width - PADDING * 2, 18,
                                Component.literal("Search..."));
        searchBox.setMaxLength(64);
        searchBox.setHint(Component.literal("Search items..."));
        searchBox.setValue(searchQuery);
        searchBox.setResponder(s -> {
            searchQuery = s.toLowerCase(Locale.ROOT);
            recalcScroll();
        });
        addRenderableWidget(searchBox);

        addRenderableWidget(Button.builder(Component.literal("Done"), btn -> save())
            .bounds(width / 2 - 75, height - FOOTER_H + 8, 150, 20).build());

        recalcScroll();
    }

    private void buildCategories() {
        Map<String, Boolean> prevCollapsed = new HashMap<>();
        for (Category c : categories) prevCollapsed.put(c.modId, c.collapsed);

        categories.clear();
        for (Map.Entry<String, List<String>> entry : DurabititinaItemRegistry.INSTANCE.getItemsByMod().entrySet()) {
            Category cat = new Category(entry.getKey());
            cat.collapsed = prevCollapsed.getOrDefault(entry.getKey(), false);
            for (String id : entry.getValue()) {
                Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
                if (item != null) cat.items.add(new ItemEntry(id, new ItemStack(item)));
            }
            if (!cat.items.isEmpty()) categories.add(cat);
        }
    }

    private void recalcScroll() {
        int total = countVisibleRows();
        int visibleH = height - HEADER_H - FOOTER_H;
        maxScroll = Math.max(0, total * ROW_H - visibleH);
        scrollOffset = Math.min(scrollOffset, maxScroll);
    }

    
    private int countVisibleRows() {
        int rows = 0;
        for (Category cat : categories) {
            List<ItemEntry> filtered = cat.filtered(searchQuery);
            if (filtered.isEmpty()) continue;
            rows++;
            if (!cat.collapsed) rows += filtered.size();
        }
        return rows;
    }

   
   
   
    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        renderBackground(gfx);
        gfx.drawCenteredString(font, title, width / 2, 10, 0xFFFFFF);

        int listTop    = HEADER_H;
        int listBottom = height - FOOTER_H;
        int listH      = listBottom - listTop;

       
        int y = listTop - scrollOffset;
        for (Category cat : categories) {
            List<ItemEntry> filtered = cat.filtered(searchQuery);
            if (filtered.isEmpty()) continue;

           
            if (y + ROW_H > listTop && y < listBottom) {
                renderCategoryHeader(gfx, cat, filtered, y, mouseX, mouseY);
            }
            y += ROW_H;

            if (!cat.collapsed) {
                for (ItemEntry entry : filtered) {
                    if (y + ROW_H > listTop && y < listBottom) {
                        renderItemRow(gfx, entry, y, mouseX, mouseY);
                    }
                    y += ROW_H;
                }
            }
        }

       
        if (maxScroll > 0) {
            int barH = Math.max(20, (int) ((float) listH / (listH + maxScroll) * listH));
            int barY = listTop + (int) ((float) scrollOffset / maxScroll * (listH - barH));
            gfx.fill(width - 6, listTop, width - 2, listBottom, 0x44FFFFFF);
            gfx.fill(width - 6, barY, width - 2, barY + barH, 0xAAFFFFFF);
        }

        super.render(gfx, mouseX, mouseY, partialTick);
    }

    private void renderCategoryHeader(GuiGraphics gfx, Category cat, List<ItemEntry> filtered,
                                      int y, int mouseX, int mouseY) {
        int rightEdge = width - PADDING - 8;

       
        gfx.fill(PADDING, y + 1, rightEdge, y + ROW_H - 1, 0x88222222);

       
        boolean hovered = mouseX >= PADDING && mouseX < rightEdge - CAT_BTN_W * 2 - 4
                       && mouseY >= y + 1 && mouseY < y + ROW_H - 1;
        if (hovered) gfx.fill(PADDING, y + 1, rightEdge - CAT_BTN_W * 2 - 4, y + ROW_H - 1, 0x22FFFFFF);

       
        String arrow = cat.collapsed ? "▶" : "▼";
        gfx.drawString(font, arrow, PADDING + 4, y + 7, 0xFFDD44);

       
        gfx.drawString(font, cat.modId, PADDING + 16, y + 7, 0xFFDD44);

       
        long onCount = filtered.stream().filter(e -> DurabititinaConfig.INSTANCE.isEnabled(e.id())).count();
        String count = "(" + onCount + "/" + filtered.size() + ")";
        gfx.drawString(font, count, PADDING + 16 + font.width(cat.modId) + 4, y + 7, 0xAAAAAA);

       
        int btnX = rightEdge - CAT_BTN_W * 2 - 2;
        boolean allOnHover = mouseX >= btnX && mouseX < btnX + CAT_BTN_W && mouseY >= y + 3 && mouseY < y + ROW_H - 3;
        gfx.fill(btnX, y + 3, btnX + CAT_BTN_W, y + ROW_H - 3, allOnHover ? 0xFF005500 : 0xFF003300);
        gfx.drawCenteredString(font, "ALL", btnX + CAT_BTN_W / 2, y + 7, 0x55FF55);

       
        int offX = rightEdge - CAT_BTN_W;
        boolean allOffHover = mouseX >= offX && mouseX < offX + CAT_BTN_W && mouseY >= y + 3 && mouseY < y + ROW_H - 3;
        gfx.fill(offX, y + 3, offX + CAT_BTN_W, y + ROW_H - 3, allOffHover ? 0xFF550000 : 0xFF330000);
        gfx.drawCenteredString(font, "OFF", offX + CAT_BTN_W / 2, y + 7, 0xFF5555);
    }

    private void renderItemRow(GuiGraphics gfx, ItemEntry entry, int y, int mouseX, int mouseY) {
        int rightEdge = width - PADDING - 8;
        boolean enabled = DurabititinaConfig.INSTANCE.isEnabled(entry.id());
        int bgColor = enabled ? 0x4400AA00 : 0x44AA0000;

        boolean hovered = mouseX >= PADDING && mouseX < rightEdge
                       && mouseY >= y + 1 && mouseY < y + ROW_H - 1;

        gfx.fill(PADDING, y + 1, rightEdge, y + ROW_H - 1, bgColor);
        if (hovered) gfx.fill(PADDING, y + 1, rightEdge, y + ROW_H - 1, 0x22FFFFFF);

       
        gfx.renderItem(entry.stack(), PADDING + 2, y + 2);

       
        String name = entry.stack().getHoverName().getString();
        gfx.drawString(font, name, PADDING + 22, y + 7, enabled ? 0xFFFFFF : 0xAAAAAA);

       
        String label = enabled ? "ON" : "OFF";
        int labelColor = enabled ? 0x55FF55 : 0xFF5555;
        gfx.drawString(font, label, rightEdge - font.width(label) - 4, y + 7, labelColor);
    }

   
   
   
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int listTop    = HEADER_H;
            int listBottom = height - FOOTER_H;
            int y = listTop - scrollOffset;

            for (Category cat : categories) {
                List<ItemEntry> filtered = cat.filtered(searchQuery);
                if (filtered.isEmpty()) continue;

                if (mouseY >= y + 1 && mouseY < y + ROW_H - 1 && y + ROW_H > listTop && y < listBottom) {
                    int rightEdge = width - PADDING - 8;
                    int btnX  = rightEdge - CAT_BTN_W * 2 - 2;
                    int offX  = rightEdge - CAT_BTN_W;

                    if (mouseX >= btnX && mouseX < btnX + CAT_BTN_W) {
                       
                        filtered.forEach(e -> DurabititinaConfig.INSTANCE.setEnabled(e.id(), true));
                        return true;
                    } else if (mouseX >= offX && mouseX < offX + CAT_BTN_W) {
                       
                        filtered.forEach(e -> DurabititinaConfig.INSTANCE.setEnabled(e.id(), false));
                        return true;
                    } else if (mouseX >= PADDING && mouseX < rightEdge - CAT_BTN_W * 2 - 4) {
                       
                        cat.collapsed = !cat.collapsed;
                        recalcScroll();
                        return true;
                    }
                }
                y += ROW_H;

                if (!cat.collapsed) {
                    for (ItemEntry entry : filtered) {
                        if (mouseY >= y + 1 && mouseY < y + ROW_H - 1
                                && mouseX >= PADDING && mouseX < width - PADDING - 8
                                && y + ROW_H > listTop && y < listBottom) {
                            boolean cur = DurabititinaConfig.INSTANCE.isEnabled(entry.id());
                            DurabititinaConfig.INSTANCE.setEnabled(entry.id(), !cur);
                            return true;
                        }
                        y += ROW_H;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        scrollOffset = (int) Math.max(0, Math.min(maxScroll, scrollOffset - delta * ROW_H));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
       
        if (keyCode == 256) { onClose(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

   
   
   
    private void save() {
        DurabititinaConfig.SPEC.save();
        if (minecraft != null) minecraft.setScreen(parent);
    }

    @Override
    public void onClose() { save(); }
}
