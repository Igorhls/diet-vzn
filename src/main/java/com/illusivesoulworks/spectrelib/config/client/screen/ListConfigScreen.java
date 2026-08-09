package com.illusivesoulworks.spectrelib.config.client.screen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ListConfigScreen extends Screen {
    private final Set<Integer> invalidEntries = new HashSet<>();
    private final List<String> values;
    private final Consumer<List<String>> onDone;
    private final Predicate<Object> validator;
    private final Screen lastScreen;
    private final Component subtitle;
    private Button doneButton;
    private ListConfig listConfig;

    public ListConfigScreen(Component title, Component subtitle, List<String> values, Screen lastScreen, Predicate<Object> validator, Consumer<List<String>> onDone) {
        super(title);
        this.subtitle = subtitle;
        this.values = new LinkedList<>(values);
        this.lastScreen = lastScreen;
        this.onDone = onDone;
        this.validator = validator;
    }

    @Override
    protected void init() {
        this.listConfig = new ListConfig();
        this.addWidget(this.listConfig);
        GridLayout.RowHelper gridlayout$rowhelper = new GridLayout().columnSpacing(10).createRowHelper(2);
        this.doneButton = gridlayout$rowhelper.addChild(Button.builder(CommonComponents.GUI_DONE, button -> {
            this.onDone.accept(this.values);
            if (this.minecraft != null) {
                this.minecraft.setScreen(this.lastScreen);
            }
        }).build());
        gridlayout$rowhelper.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> {
            if (this.minecraft != null) {
                this.minecraft.setScreen(this.lastScreen);
            }
        }).build());
        gridlayout$rowhelper.getGrid().visitWidgets(this::addRenderableWidget);
        gridlayout$rowhelper.getGrid().setPosition(this.width / 2 - 155, this.height - 28);
        gridlayout$rowhelper.getGrid().arrangeElements();
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.lastScreen);
        }
    }

    @Override
    public void render(@Nonnull GuiGraphics guiGraphics, int x, int y, float delta) {
        super.render(guiGraphics, x, y, delta);
        this.listConfig.render(guiGraphics, x, y, delta);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 16, 0xFFFFFF);
        guiGraphics.drawCenteredString(this.font, this.subtitle, this.width / 2, 30, 0xFFFFFF);
    }

    private void updateDoneButton() {
        this.doneButton.active = this.invalidEntries.isEmpty();
    }

    void markInvalid(int index) {
        this.invalidEntries.add(index);
        this.updateDoneButton();
    }

    void clearInvalid(int index) {
        this.invalidEntries.remove(index);
        this.updateDoneButton();
    }

    public class ListConfig extends ObjectSelectionList<ListConfig.Entry> {
        public ListConfig() {
            super(Objects.requireNonNull(ListConfigScreen.this.minecraft), ListConfigScreen.this.width, ListConfigScreen.this.height - 75, 43, 24);
            for (int i = 0; i < ListConfigScreen.this.values.size(); ++i) {
                this.addEntry(new Entry(i, this.getRowWidth()));
            }
            if (this.children().isEmpty()) {
                this.addEntry(new Entry(-1, this.getRowWidth()));
            }
        }

        void addEmptyEntry(int index) {
            this.clearEntries();
            ListConfigScreen.this.values.add(index, "");
            if (!ListConfigScreen.this.validator.test(Collections.singletonList(""))) {
                ListConfigScreen.this.markInvalid(index);
            }
            for (int i = 0; i < ListConfigScreen.this.values.size(); ++i) {
                this.addEntry(new Entry(i, this.getRowWidth()));
            }
            if (this.children().isEmpty()) {
                this.addEntry(new Entry(-1, this.getRowWidth()));
            }
        }

        void removeEntry(int index) {
            this.clearEntries();
            ListConfigScreen.this.values.remove(index);
            for (int i = 0; i < ListConfigScreen.this.values.size(); ++i) {
                this.addEntry(new Entry(i, this.getRowWidth()));
            }
            if (this.children().isEmpty()) {
                this.addEntry(new Entry(-1, this.getRowWidth()));
            }
        }

        @Override
        public int getRowWidth() {
            return super.getRowWidth() + 100;
        }

        @Override
        protected int getScrollbarPosition() {
            return super.getScrollbarPosition() + 50;
        }

        public class Entry extends ObjectSelectionList.Entry<Entry> {
            private EditBox input = null;
            private final Button addButton;
            private Button removeButton = null;
            private final List<AbstractWidget> children = new ArrayList<>();

            public Entry(int index, int width) {
                if (index >= 0) {
                    String currentValue = ListConfigScreen.this.values.get(index);
                    this.input = new EditBox(Objects.requireNonNull(ListConfigScreen.this.minecraft).font, 10, 5, width - 45, 20, Component.literal(currentValue));
                    this.input.setValue(currentValue);
                    this.input.setResponder(newValue -> {
                        if (ListConfigScreen.this.validator.test(Collections.singletonList(newValue))) {
                            this.input.setTextColor(0xE0E0E0);
                            ListConfigScreen.this.values.set(index, newValue);
                            ListConfigScreen.this.clearInvalid(index);
                        } else {
                            this.input.setTextColor(0xFF0000);
                            ListConfigScreen.this.markInvalid(index);
                        }
                    });
                    this.removeButton = Button.builder(Component.literal("-"), b -> {
                        ListConfig.this.removeEntry(index);
                        ListConfigScreen.this.clearInvalid(index);
                    }).bounds(10, 5, 20, 20).build();
                }
                this.addButton = Button.builder(Component.literal("+"), b -> ListConfig.this.addEmptyEntry(index + 1)).bounds(10, 5, 20, 20).build();
                if (this.input != null) {
                    this.children.add(this.input);
                }
                this.children.add(this.addButton);
                if (this.removeButton != null) {
                    this.children.add(this.removeButton);
                }
            }

            @Override
            public void render(@Nonnull GuiGraphics guiGraphics, int index, int y, int x, int rowWidth, int rowHeight, int mouseX, int mouseY, boolean isHovered, float delta) {
                if (this.input != null) {
                    this.input.setX(x);
                    this.input.setY(y);
                    this.input.render(guiGraphics, mouseX, mouseY, delta);
                }
                this.addButton.setX(x + rowWidth - 42);
                this.addButton.setY(y);
                this.addButton.render(guiGraphics, mouseX, mouseY, delta);
                if (this.removeButton != null) {
                    this.removeButton.setX(x + rowWidth - 20);
                    this.removeButton.setY(y);
                    this.removeButton.render(guiGraphics, mouseX, mouseY, delta);
                }
            }

            @Override
            public boolean mouseClicked(double x, double y, int button) {
                if (this.input != null && this.input.mouseClicked(x, y, button)) {
                    return true;
                }
                if (this.addButton.mouseClicked(x, y, button)) {
                    return true;
                }
                return this.removeButton != null && this.removeButton.mouseClicked(x, y, button);
            }

            @Nonnull
            @Override
            public Component getNarration() {
                return Component.empty();
            }
        }
    }
}
