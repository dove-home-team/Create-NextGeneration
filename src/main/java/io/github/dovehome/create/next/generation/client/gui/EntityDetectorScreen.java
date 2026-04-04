package io.github.dovehome.create.next.generation.client.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import io.github.dovehome.create.next.generation.CNGBlocks;
import io.github.dovehome.create.next.generation.blockentity.EntityDetectorBlockEntity;
import io.github.dovehome.create.next.generation.network.CNGPackets;
import io.github.dovehome.create.next.generation.network.ConfigureEntityDetectorPacket;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.gui.AbstractSimiScreen;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public class EntityDetectorScreen extends AbstractSimiScreen {
    private static final int HEADER_COLOR = 0xE7C87A;
    private static final int BODY_COLOR = 0xFFFFFF;
    private static final int SLOT_BACKGROUND = 0xFF2E2118;
    private static final int SLOT_BORDER = 0xFF9F7842;
    private static final int MAX_THRESHOLD = 256;
    private static final int VISIBLE_ENTITY_SLOTS = 4;

    private final EntityDetectorBlockEntity blockEntity;
    private final AllGuiTextures background;

    private ScrollInput offBelow;
    private ScrollInput onAbove;
    private IconButton confirmButton;
    private IconButton flipSignals;
    private boolean inverted;
    private int lastModification;
    private int entityPageStart;

    private List<ResourceLocation> previewedTypes = List.of();
    private final List<EntityPreview> entityPreviews = new ArrayList<>();

    public EntityDetectorScreen(EntityDetectorBlockEntity blockEntity) {
        super(Component.translatable("gui.createnextgeneration.entity_detector.title"));
        this.blockEntity = blockEntity;
        this.background = AllGuiTextures.THRESHOLD_SWITCH;
        this.inverted = blockEntity.isInverted();
        this.lastModification = -1;
        this.entityPageStart = 0;
    }

    @Override
    protected void init() {
        setWindowSize(background.getWidth(), background.getHeight());
        setWindowOffset(-20, 0);
        super.init();

        int x = guiLeft;
        int y = guiTop;

        onAbove = new ScrollInput(x + 48, y + 23, 104, 18)
            .withRange(1, MAX_THRESHOLD + 1)
            .titled(Component.translatable("gui.createnextgeneration.entity_detector.upper_threshold"))
            .calling(state -> {
                lastModification = 0;
                if (offBelow.getState() >= state) {
                    offBelow.setState(state - 1);
                    offBelow.onChanged();
                }
                updateInputBounds();
            })
            .withStepFunction(context -> context.shift ? 10 : 1)
            .setState(blockEntity.getUpperThreshold());

        offBelow = new ScrollInput(x + 48, y + 47, 104, 18)
            .withRange(0, MAX_THRESHOLD)
            .titled(Component.translatable("gui.createnextgeneration.entity_detector.lower_threshold"))
            .calling(state -> {
                lastModification = 0;
                if (onAbove.getState() <= state) {
                    onAbove.setState(state + 1);
                    onAbove.onChanged();
                }
                updateInputBounds();
            })
            .withStepFunction(context -> context.shift ? 10 : 1)
            .setState(blockEntity.getLowerThreshold());

        addRenderableWidget(onAbove);
        addRenderableWidget(offBelow);

        flipSignals = new IconButton(x + background.getWidth() - 62, y + background.getHeight() - 24, AllIcons.I_FLIP);
        flipSignals.withCallback(() -> {
            inverted = !inverted;
            lastModification = 0;
            send();
        });
        flipSignals.setToolTip(Component.translatable("gui.createnextgeneration.entity_detector.invert_signal"));
        addRenderableWidget(flipSignals);

        confirmButton = new IconButton(x + background.getWidth() - 33, y + background.getHeight() - 24, AllIcons.I_CONFIRM);
        confirmButton.withCallback(this::onClose);
        addRenderableWidget(confirmButton);

        updateInputBounds();
        refreshEntityPreviews();
    }

    @Override
    public void tick() {
        super.tick();

        refreshEntityPreviews();

        if (lastModification >= 0) {
            lastModification++;
        }

        if (lastModification >= 20) {
            lastModification = -1;
            send();
        }
    }

    @Override
    protected void renderWindow(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        int x = guiLeft;
        int y = guiTop;

        background.render(graphics, x, y);
        graphics.drawString(font, title, x + background.getWidth() / 2 - font.width(title) / 2, y + 4, 0x592424, false);

        AllGuiTextures.THRESHOLD_SWITCH_MISC_INPUTS.render(graphics, x + 44, y + 21);
        AllGuiTextures.THRESHOLD_SWITCH_MISC_INPUTS.render(graphics, x + 44, y + 45);

        graphics.drawString(font, Component.literal("\u2265 " + onAbove.getState()), x + 53, y + 28, BODY_COLOR, true);
        graphics.drawString(font, Component.literal("\u2264 " + offBelow.getState()), x + 53, y + 52, BODY_COLOR, true);

        GuiGameElement.GuiRenderBuilder detectorPreview = GuiGameElement.of(CNGBlocks.ENTITY_DETECTOR_BLOCK.asStack());
        detectorPreview.at(x + background.getWidth() + 6, y + background.getHeight() - 56, -200);
        detectorPreview.scale(5);
        detectorPreview.render(graphics);

        renderSignalPreview(graphics, x + 23, y + 24);
        renderEntityList(graphics, x, y, mouseX, mouseY);
        renderTorchTooltips(graphics, x + 23, y + 24, mouseX, mouseY);
    }

    private void renderSignalPreview(GuiGraphics graphics, int torchX, int torchY) {
        boolean highlightTopRow = blockEntity.isPowered() ^ blockEntity.isInverted();
        AllGuiTextures.THRESHOLD_SWITCH_CURRENT_STATE.render(graphics, torchX - 3,
            torchY - 4 + (highlightTopRow ? 0 : 24));

        PoseStack poseStack = graphics.pose();
        poseStack.pushPose();
        poseStack.translate(torchX - 5, torchY + 14, 200);
        TransformStack.of(poseStack)
            .rotateXDegrees(-22.5f)
            .rotateYDegrees(45);

        for (boolean power : Iterate.trueAndFalse) {
            GuiGameElement.of(Blocks.REDSTONE_TORCH.defaultBlockState()
                    .setValue(RedstoneTorchBlock.LIT, inverted ^ power))
                .scale(20)
                .render(graphics);
            poseStack.translate(0, 26, 0);
        }

        poseStack.popPose();
    }

    private void renderTorchTooltips(GuiGraphics graphics, int torchX, int torchY, int mouseX, int mouseY) {
        for (boolean power : Iterate.trueAndFalse) {
            int thisTorchY = power ? torchY : torchY + 26;
            if (mouseX >= torchX && mouseX < torchX + 16 && mouseY >= thisTorchY && mouseY < thisTorchY + 16) {
                graphics.renderComponentTooltip(font,
                    List.of(Component.translatable(power ^ inverted
                            ? "gui.createnextgeneration.entity_detector.power_on_when"
                            : "gui.createnextgeneration.entity_detector.power_off_when")
                        .withStyle(ChatFormatting.GOLD)),
                    mouseX, mouseY);
                return;
            }
        }
    }

    private void renderEntityList(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        int stripX = x + 13;
        int stripY = y + 80;
        int slotPitch = 18;
        int pageLabelX = x + 92;
        int pageLabelY = y + 85;
        ItemStack filterItem = blockEntity.getFilterItem();
        List<String> names = blockEntity.getMatchingEntityTypeNames();

        if (filterItem.isEmpty()) {
            renderPlaceholderSlot(graphics, stripX, stripY, new ItemStack(Items.NAME_TAG));

            if (isWithin(mouseX, mouseY, stripX, stripY, 16, 16)) {
                graphics.renderComponentTooltip(font,
                    List.of(
                        Component.translatable("gui.createnextgeneration.entity_detector.all_living"),
                        Component.translatable("gui.createnextgeneration.entity_detector.detects_all_living")
                            .withStyle(ChatFormatting.DARK_GRAY)),
                    mouseX, mouseY);
            }
            return;
        }

        if (names.isEmpty()) {
            renderPlaceholderSlot(graphics, stripX, stripY, filterItem);

            if (isWithin(mouseX, mouseY, stripX, stripY, 16, 16)) {
                graphics.renderComponentTooltip(font,
                    List.of(
                        filterItem.getHoverName(),
                        Component.translatable("gui.createnextgeneration.entity_detector.no_matching_entities")
                            .withStyle(ChatFormatting.RED)),
                    mouseX, mouseY);
            }
            return;
        }

        int visibleCount = entityPreviews.size();
        for (int index = 0; index < visibleCount; index++) {
            int slotX = stripX + index * slotPitch;
            EntityPreview preview = entityPreviews.get(index);
            renderEntitySlot(graphics, slotX, stripY, preview);

            if (isWithin(mouseX, mouseY, slotX, stripY, 16, 16)) {
                ArrayList<Component> tooltip = new ArrayList<>();
                tooltip.add(Component.literal(preview.name()));
                tooltip.add(Component.literal(preview.typeId().toString()).withStyle(ChatFormatting.DARK_GRAY));
                tooltip.add(Component.translatable("gui.createnextgeneration.entity_detector.current_matching", blockEntity.getCurrentMatchingCount())
                    .withStyle(ChatFormatting.GRAY));

                graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
                return;
            }
        }

        int totalPages = Math.max(1, (names.size() + VISIBLE_ENTITY_SLOTS - 1) / VISIBLE_ENTITY_SLOTS);
        int currentPage = entityPageStart / VISIBLE_ENTITY_SLOTS + 1;
        graphics.drawString(font, currentPage + "/" + totalPages, pageLabelX, pageLabelY, HEADER_COLOR, false);

        if (totalPages > 1 && isWithin(mouseX, mouseY, pageLabelX - 2, pageLabelY - 2, 28, 11)) {
            ArrayList<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.translatable("gui.createnextgeneration.entity_detector.detected_entities"));
            for (String name : names) {
                tooltip.add(Component.literal(name).withStyle(ChatFormatting.GRAY));
            }
            graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
        }
    }

    private void renderEntitySlot(GuiGraphics graphics, int x, int y, EntityPreview preview) {
        renderSlotBackground(graphics, x, y);
        if (preview.entity() != null) {
            renderEntityPreview(graphics, x, y, preview.entity());
            return;
        }

        graphics.renderFakeItem(preview.fallbackIcon(), x, y);
    }

    private void renderPlaceholderSlot(GuiGraphics graphics, int x, int y, ItemStack icon) {
        renderSlotBackground(graphics, x, y);
        graphics.renderFakeItem(icon, x, y);
    }

    private void renderSlotBackground(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, SLOT_BACKGROUND);
        graphics.renderOutline(x - 1, y - 1, 18, 18, SLOT_BORDER);
    }

    private void renderEntityPreview(GuiGraphics graphics, int x, int y, LivingEntity entity) {
        float projectedWidth = entity.getBbWidth() * 1.8f;
        float projectedHeight = entity.getBbHeight();
        float fittedSize = Math.max(0.75f, Math.max(projectedWidth, projectedHeight));
        int scale = Mth.clamp((int) (13.5f / fittedSize), 6, 14);
        int renderX = x + 8;
        int renderY = y + 15;

        graphics.enableScissor(x + 1, y + 1, x + 15, y + 15);
        InventoryScreen.renderEntityInInventoryFollowsAngle(graphics, renderX, renderY, scale, -0.18f, -0.12f, entity);
        graphics.disableScissor();
    }

    private void refreshEntityPreviews() {
        List<ResourceLocation> matchingTypes = blockEntity.getMatchingEntityTypes();
        if (!matchingTypes.equals(previewedTypes)) {
            previewedTypes = List.copyOf(matchingTypes);
            entityPageStart = Mth.clamp(entityPageStart, 0, Math.max(0, previewedTypes.size() - 1));
            alignPageStart();
            rebuildEntityPreviews();
        }
    }

    private void rebuildEntityPreviews() {
        entityPreviews.clear();

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }

        int previewLimit = Math.min(VISIBLE_ENTITY_SLOTS, Math.max(0, previewedTypes.size() - entityPageStart));
        for (int index = 0; index < previewLimit; index++) {
            ResourceLocation typeId = previewedTypes.get(entityPageStart + index);
            EntityType<?> entityType = ForgeRegistries.ENTITY_TYPES.getValue(typeId);
            if (entityType == null) {
                continue;
            }

            LivingEntity previewEntity = null;
            if (entityType.create(minecraft.level) instanceof LivingEntity entity) {
                if (entity instanceof Mob mob) {
                    mob.setNoAi(true);
                }
                previewEntity = entity;
            }

            entityPreviews.add(new EntityPreview(typeId, entityType.getDescription().getString(), previewEntity,
                resolveFallbackIcon(entityType)));
        }
    }

    private ItemStack resolveFallbackIcon(EntityType<?> entityType) {
        ItemStack headIcon = resolveHeadIcon(entityType);
        if (!headIcon.isEmpty()) {
            return headIcon;
        }

        return new ItemStack(Items.NAME_TAG);
    }

    private ItemStack resolveHeadIcon(EntityType<?> entityType) {
        if (entityType == EntityType.PLAYER) {
            return new ItemStack(Items.PLAYER_HEAD);
        }
        if (entityType == EntityType.ZOMBIE || entityType == EntityType.ZOMBIE_VILLAGER) {
            return new ItemStack(Items.ZOMBIE_HEAD);
        }
        if (entityType == EntityType.SKELETON) {
            return new ItemStack(Items.SKELETON_SKULL);
        }
        if (entityType == EntityType.WITHER_SKELETON) {
            return new ItemStack(Items.WITHER_SKELETON_SKULL);
        }
        if (entityType == EntityType.CREEPER) {
            return new ItemStack(Items.CREEPER_HEAD);
        }
        if (entityType == EntityType.PIGLIN || entityType == EntityType.PIGLIN_BRUTE) {
            return new ItemStack(Items.PIGLIN_HEAD);
        }
        if (entityType == EntityType.ENDER_DRAGON) {
            return new ItemStack(Items.DRAGON_HEAD);
        }
        return ItemStack.EMPTY;
    }

    private void alignPageStart() {
        if (previewedTypes.isEmpty()) {
            entityPageStart = 0;
            return;
        }
        entityPageStart = Math.max(0, Math.min(entityPageStart, ((previewedTypes.size() - 1) / VISIBLE_ENTITY_SLOTS) * VISIBLE_ENTITY_SLOTS));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int stripX = guiLeft + 13;
        int stripY = guiTop + 80;
        int stripWidth = 72;
        if (previewedTypes.size() > VISIBLE_ENTITY_SLOTS && isWithin((int) mouseX, (int) mouseY, stripX, stripY, stripWidth, 16)) {
            int direction = delta < 0 ? 1 : -1;
            int currentPage = entityPageStart / VISIBLE_ENTITY_SLOTS;
            int maxPage = (previewedTypes.size() - 1) / VISIBLE_ENTITY_SLOTS;
            int nextPage = Mth.clamp(currentPage + direction, 0, maxPage);
            if (nextPage != currentPage) {
                entityPageStart = nextPage * VISIBLE_ENTITY_SLOTS;
                rebuildEntityPreviews();
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private void updateInputBounds() {
        int upper = Math.max(1, onAbove.getState());
        int lower = Math.max(0, Math.min(offBelow.getState(), upper - 1));

        if (upper != onAbove.getState()) {
            onAbove.setState(upper);
        }
        if (lower != offBelow.getState()) {
            offBelow.setState(lower);
        }

        onAbove.withRange(lower + 1, MAX_THRESHOLD + 1);
        offBelow.withRange(0, upper);
    }

    @Override
    public void removed() {
        send();
        super.removed();
    }

    private void send() {
        CNGPackets.getChannel().sendToServer(
            new ConfigureEntityDetectorPacket(blockEntity.getBlockPos(), offBelow.getState(), onAbove.getState(), inverted));
    }

    private boolean isWithin(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private record EntityPreview(ResourceLocation typeId, String name, LivingEntity entity, ItemStack fallbackIcon) {
    }
}