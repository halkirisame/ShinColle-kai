package com.lulan.shincolle.client.gui;

import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.client.gui.inventory.ContainerFormation;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.network.ModNetworking;
import com.lulan.shincolle.utility.FormationHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * GUI screen for the fleet formation interface.
 * Reads team/formation data from client-side CapaTeitoku capability.
 * Sends formation changes to server via C2SGUIInputPacket.
 */
public class GuiFormation extends AbstractContainerScreen<ContainerFormation> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(Reference.MOD_ID, "textures/gui/guiformation.png");

    /**
     * Attribute labels for formation buff display
     */
    private static final String[] ATTR_LABELS = {"ATK(L)", "ATK(H)", "DEF", "SPD", "CRI", "DODGE"};
    private static final int[] ATTR_COLORS = {0xFFFF4444, 0xFF44FF44, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF44FFFF, 0xFFFFCC00};
    /**
     * Indices into FormationHelper result array for the 6 displayed attributes
     */
    private static final int[] ATTR_INDICES = {ID.Attrs.ATK_L, ID.Attrs.ATK_H, ID.Attrs.DEF, ID.Attrs.SPD,
            ID.Attrs.CRI, ID.Attrs.DODGE};

    /**
     * Currently selected team (0-8)
     */
    private int teamClicked = 0;
    /**
     * Fleet-wide "retaliate against players" toggle, in GUI-relative pixels
     */
    private static final int RETALIATE_X = 6;
    private static final int RETALIATE_Y = 4;
    private static final int RETALIATE_W = 132;
    private static final int RETALIATE_H = 12;
    private static final int SHIP_GUI_RANGE_X = 74;
    private static final int SHIP_GUI_RANGE_Y = 20;
    private static final int SHIP_GUI_RANGE_W = 60;
    private static final int SHIP_GUI_RANGE_H = 12;
    private final Component[][] slotNotices = new Component[CapaTeitoku.TEAM_NUM][CapaTeitoku.SLOT_NUM];
    private final long[][] slotNoticeUntil = new long[CapaTeitoku.TEAM_NUM][CapaTeitoku.SLOT_NUM];
    private static final int REMOVE_X = 235;
    private static final int REMOVE_Y = 13;
    private static final int REMOVE_SIZE = 11;
    private static final long REMOVE_CONFIRM_MS = 3000L;
    private static final int SUMMON_X = 126;
    private static final int SUMMON_Y = 149;
    private static final int SUMMON_W = 14;
    private static final int SUMMON_H = 15;
    private static final int HELP_LINE_COUNT = 12;
    /**
     * Currently selected ship slot (0-5)
     */
    private int listClicked = 0;
    /**
     * Last clicked ship slot index for double-click detection
     */
    private int lastSlotClicked = -1;
    /**
     * Last click timestamp (ms) for ship-slot double-click detection
     */
    private long lastSlotClickTime = 0L;
    private int pendingRemoveSlot = -1;
    private long pendingRemoveUntil = 0L;
    private int pendingSummonTeam = -1;
    private long pendingSummonUntil = 0L;
    /**
     * Team name rename input field (legacy formation GUI behavior)
     */
    private EditBox unitNameField;
    /**
     * True while editing team name
     */
    private boolean renamingTeamName = false;

    public GuiFormation(ContainerFormation menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth = 256;
        this.imageHeight = 192;
    }

    @Override
    protected void init() {
        super.init();
        this.pendingRemoveSlot = -1;
        this.pendingSummonTeam = -1;
        // Initialize selected team from capability
        CapaTeitoku capa = getCapaTeitoku();
        if (capa != null) {
            this.teamClicked = capa.getSelectTeam();
        }

        this.unitNameField = new EditBox(this.font, this.leftPos + 100, this.topPos + 180, 150, 12, Component.empty());
        this.unitNameField.setMaxLength(64);
        this.unitNameField.setVisible(false);
        this.unitNameField.setFocused(false);
        this.addRenderableWidget(this.unitNameField);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (this.unitNameField != null) {
            this.unitNameField.tick();
        }
    }

    private CapaTeitoku getCapaTeitoku() {
        Player player = Minecraft.getInstance().player;
        if (player == null)
            return null;
        return player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
    }

    private int getFormationID() {
        CapaTeitoku capa = getCapaTeitoku();
        if (capa == null)
            return 0;
        return capa.getFormatID(teamClicked);
    }

    private String getShipName(int team, int slot) {
        CapaTeitoku capa = getCapaTeitoku();
        if (capa == null)
            return "";

        int shipUID = capa.getTeamMember(team, slot);
        if (shipUID <= 0)
            return "";

        // Try to find the entity in the client world using runtime entity ID
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            int entityId = capa.getTeamSID(team, slot);
            if (entityId > 0) {
                Entity entity = player.level().getEntity(entityId);
                if (entity instanceof BasicEntityShip ship) {
                    return ship.getDisplayName().getString();
                }
            }
        }

        Component syncedName = capa.getSyncedShipName(team, slot);
        if (syncedName != null) {
            return syncedName.getString();
        }

        // No entity or matching server name - show persistent ship UID.
        return "Ship #" + shipUID;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        // Render background texture
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);

        int formatID = getFormationID();

        // Draw ship slot list background (6 ship slots on the right side)
        for (int i = 0; i < 6; i++) {
            int slotY = this.topPos + 5 + i * 27;
            int slotX = this.leftPos + 142;

            if (i == this.listClicked) {
                // Highlighted slot
                graphics.fill(slotX, slotY, slotX + 108, slotY + 25, 0x44FFFFFF);
            }
        }

        // Draw team selector buttons (at bottom, 9 team buttons)
        for (int i = 0; i < 9; i++) {
            int btnX = this.leftPos + 18 + i * 12;
            int btnY = this.topPos + 167;
            int btnColor = (i == this.teamClicked) ? 0xCCFFFF00 : 0x88888888;
            graphics.fill(btnX, btnY, btnX + 9, btnY + 11, btnColor);
        }

        // Fleet-wide permission to retaliate against players
        CapaTeitoku retaliateCapa = getCapaTeitoku();
        boolean retaliate = retaliateCapa != null && retaliateCapa.getRetaliatePlayer(teamClicked);
        graphics.fill(this.leftPos + RETALIATE_X, this.topPos + RETALIATE_Y,
                this.leftPos + RETALIATE_X + RETALIATE_W, this.topPos + RETALIATE_Y + RETALIATE_H,
                retaliate ? 0xCC22AA22 : 0x88555555);

        int rangeStage = retaliateCapa != null ? retaliateCapa.getShipGuiRangeStage(teamClicked) : 0;
        graphics.fill(this.leftPos + SHIP_GUI_RANGE_X, this.topPos + SHIP_GUI_RANGE_Y,
                this.leftPos + SHIP_GUI_RANGE_X + SHIP_GUI_RANGE_W,
                this.topPos + SHIP_GUI_RANGE_Y + SHIP_GUI_RANGE_H,
                rangeStage == 0 ? 0x88555555 : 0xCC2266AA);

        // Draw formation type buttons (above team buttons, 6 formation types)
        for (int i = 0; i < 6; i++) {
            int btnX = this.leftPos + 18 + i * 18;
            int btnY = this.topPos + 149;
            int btnColor = (i == formatID) ? 0xCC00CCFF : 0x88555555;
            graphics.fill(btnX, btnY, btnX + 15, btnY + 15, btnColor);
        }

        // Draw formation position spots (in the upper left area)
        graphics.fill(this.leftPos + SUMMON_X, this.topPos + SUMMON_Y,
                this.leftPos + SUMMON_X + SUMMON_W, this.topPos + SUMMON_Y + SUMMON_H,
                this.pendingSummonTeam == this.teamClicked ? 0xCCFF4444 : 0x88447799);

        int spotAreaX = this.leftPos + 10;
        int spotAreaY = this.topPos + 10;
        CapaTeitoku capa = getCapaTeitoku();
        for (int i = 0; i < 6; i++) {
            int spotX = spotAreaX + 25 + (i % 3) * 15;
            int spotY = spotAreaY + 15 + (i / 3) * 20;

            // Check if slot has a ship
            boolean hasShip = capa != null && capa.getTeamMember(teamClicked, i) > 0;
            int spotColor;
            if (i == this.listClicked) {
                spotColor = 0xFFFFFF00; // Yellow for selected
            } else if (hasShip) {
                spotColor = 0xFF00AAFF; // Blue for occupied
            } else {
                spotColor = 0xFF555555; // Gray for empty
            }
            graphics.fill(spotX - 2, spotY - 2, spotX + 3, spotY + 3, spotColor);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        CapaTeitoku capa = getCapaTeitoku();
        int formatID = getFormationID();
        String summon = I18n.get("gui.shincolle_kai.formation.summon.label");
        graphics.drawString(this.font, summon, SUMMON_X + (SUMMON_W - this.font.width(summon)) / 2,
                SUMMON_Y + 4, 0xFFFFFF, true);

        graphics.drawString(this.font, I18n.get("gui.shincolle_kai.formation.help"), 6, 182,
                isHelpHovered(mouseX - this.leftPos, mouseY - this.topPos) ? 0xFFFFFF : 0xAAAAAA, true);

        // Draw team name / unit name centered
        String unitName;
        if (capa != null) {
            unitName = "\"" + capa.getUnitName(teamClicked) + "\"";
        } else {
            unitName = "\"Team " + (teamClicked + 1) + "\"";
        }
        graphics.drawString(this.font, unitName, 100, 182, 0xFFFF00, true);

        // Draw formation type name
        String formatName = I18n.get("gui.shincolle_kai.formation.format" + formatID);
        graphics.drawString(this.font, formatName,
                80 - this.font.width(formatName) / 2, 140, 0x00CCFF, true);

        CapaTeitoku retaliateCapa = getCapaTeitoku();
        boolean retaliate = retaliateCapa != null && retaliateCapa.getRetaliatePlayer(teamClicked);
        graphics.drawString(this.font,
                I18n.get("gui.shincolle_kai.formation.retaliateplayer"),
                RETALIATE_X + 3, RETALIATE_Y + 2, retaliate ? 0xFFFFFF : 0xAAAAAA, true);

        int range = capa != null ? capa.getShipGuiRange(teamClicked) : 16;
        graphics.drawString(this.font, I18n.get("gui.shincolle_kai.formation.shipguirange", range),
                SHIP_GUI_RANGE_X + 3, SHIP_GUI_RANGE_Y + 2, 0xFFFFFF, true);

        // Draw ship slot list (6 slots on the right)
        for (int i = 0; i < 6; i++) {
            int textY = 9 + i * 27;
            String slotLabel = I18n.get("gui.shincolle_kai.formation.slot", i + 1);
            int slotColor = (i == this.listClicked) ? 0xFFFFFF : 0xAAAAAA;

            // Slot number
            graphics.drawString(this.font, slotLabel, 148, textY, slotColor, true);

            // Ship name from capability data
            String shipName = getShipName(teamClicked, i);
            boolean isEmpty = shipName.isEmpty();
            if (isEmpty) {
                shipName = I18n.get("gui.shincolle_kai.formation.empty");
            }
            shipName = this.font.plainSubstrByWidth(shipName, REMOVE_X - 2 - 148);
            boolean notice = System.currentTimeMillis() < this.slotNoticeUntil[teamClicked][i];
            String nameLine = notice ? this.slotNotices[teamClicked][i].getString() : shipName;
            graphics.drawString(this.font, nameLine, 148, textY + 10,
                    notice ? 0xFF5555 : isEmpty ? 0x666666 : 0x55FF55, true);

            if (i == this.listClicked && capa != null && capa.getTeamMember(teamClicked, i) > 0) {
                int buttonY = REMOVE_Y + i * 27;
                boolean hovered = isRemoveButtonHovered(mouseX - this.leftPos, mouseY - this.topPos);
                int color = this.pendingRemoveSlot == i ? 0xFFFF5555
                        : hovered ? 0xFF7AB8FF : 0xFF4A90E2;
                graphics.fill(REMOVE_X, buttonY, REMOVE_X + REMOVE_SIZE, buttonY + REMOVE_SIZE, color);
                graphics.fill(REMOVE_X + 1, buttonY + 1,
                        REMOVE_X + REMOVE_SIZE - 1, buttonY + REMOVE_SIZE - 1, 0xFF202838);
                graphics.drawString(this.font, "×", REMOVE_X + (REMOVE_SIZE - this.font.width("×")) / 2,
                        buttonY + (REMOVE_SIZE - this.font.lineHeight) / 2,
                        this.pendingRemoveSlot == i ? 0xFFFF5555 : hovered ? 0xFFDDFFFF : 0xFFFFFFFF, false);
            }
        }

        String fpHeader = I18n.get("gui.shincolle_kai.formation.buffs");
        graphics.drawString(this.font, fpHeader, 10, 40, 0xCC88FF, true);

        // Draw attribute buff bars with real values from FormationHelper
        float[] buffs = FormationHelper.getFormationBuffValue(formatID, listClicked);
        int barStartY = 54;
        for (int i = 0; i < ATTR_LABELS.length; i++) {
            int barY = barStartY + i * 15;
            int labelX = 9;

            graphics.drawString(this.font, ATTR_LABELS[i], labelX, barY, ATTR_COLORS[i], true);

            int barBgX = labelX + 40;

            // Background bar
            graphics.fill(barBgX, barY + 1, barBgX + 60, barY + 7, 0xFF333333);

            // Buff value fill (center at 30 pixels = 1.0x multiplier)
            if (buffs != null && ATTR_INDICES[i] < buffs.length) {
                // Dodge is an additive bonus; every other displayed attribute is a multiplier
                boolean additive = ATTR_INDICES[i] == ID.Attrs.DODGE;
                float buffVal = buffs[ATTR_INDICES[i]];
                float ratio = additive ? 1.0f + buffVal : buffVal;
                int fillWidth = (int) (ratio * 30);
                fillWidth = Math.max(0, Math.min(fillWidth, 60));
                if (fillWidth > 0) {
                    int fillColor = ratio >= 1.0f ? 0xFF00CC00 : 0xFFCC0000;
                    graphics.fill(barBgX, barY + 1, barBgX + fillWidth, barY + 7, fillColor);
                }

                // Show numeric value
                String valStr = additive ? String.format("%+.0f%%", buffVal * 100)
                        : String.format("%.0f%%", buffVal * 100);
                graphics.drawString(this.font, valStr, barBgX + 62, barY, 0xCCCCCC, true);
            }
        }

        // Draw team buttons labels
        for (int i = 0; i < 9; i++) {
            int btnX = 18 + i * 12;
            String teamNum = String.valueOf(i + 1);
            int numColor = (i == this.teamClicked) ? 0xFFFFFF : 0x888888;
            graphics.drawString(this.font, teamNum, btnX + 2, 169, numColor, true);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int mx = (int) mouseX - this.leftPos;
        int my = (int) mouseY - this.topPos;
        if (mx >= SUMMON_X && mx < SUMMON_X + SUMMON_W && my >= SUMMON_Y && my < SUMMON_Y + SUMMON_H) {
            this.pendingRemoveSlot = -1;
            this.lastSlotClicked = -1;
            long now = System.currentTimeMillis();
            if (this.pendingSummonTeam == this.teamClicked && now < this.pendingSummonUntil) {
                ModNetworking.sendToServer(new C2SGUIInputPacket(C2SGUIInputPacket.SummonTeam,
                        new int[]{C2SGUIInputPacket.SummonTeam, this.teamClicked}));
                this.pendingSummonTeam = -1;
            } else {
                this.pendingSummonTeam = this.teamClicked;
                this.pendingSummonUntil = now + REMOVE_CONFIRM_MS;
            }
            return true;
        }
        this.pendingSummonTeam = -1;

        CapaTeitoku removeCapa = getCapaTeitoku();
        if (removeCapa != null && removeCapa.getTeamMember(teamClicked, listClicked) > 0
                && isRemoveButtonHovered(mx, my)) {
            this.lastSlotClicked = -1;
            long now = System.currentTimeMillis();
            if (this.pendingRemoveSlot == this.listClicked && now < this.pendingRemoveUntil) {
                Player player = Minecraft.getInstance().player;
                if (player != null) {
                    ModNetworking.sendToServer(new C2SGUIInputPacket(C2SGUIInputPacket.RemoveTeamShip,
                            new int[]{player.getId(), teamClicked, listClicked,
                                    removeCapa.getTeamMember(teamClicked, listClicked)}));
                }
                this.pendingRemoveSlot = -1;
            } else {
                this.pendingRemoveSlot = this.listClicked;
                this.pendingRemoveUntil = now + REMOVE_CONFIRM_MS;
            }
            return true;
        }
        this.pendingRemoveSlot = -1;

        if (this.renamingTeamName && this.unitNameField != null
                && this.unitNameField.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        if (mx >= RETALIATE_X && mx < RETALIATE_X + RETALIATE_W
                && my >= RETALIATE_Y && my < RETALIATE_Y + RETALIATE_H) {
            CapaTeitoku capa = getCapaTeitoku();
            if (capa != null) {
                boolean permitted = !capa.getRetaliatePlayer(teamClicked);
                Player player = Minecraft.getInstance().player;
                ModNetworking.sendToServer(new C2SGUIInputPacket(
                        C2SGUIInputPacket.SetRetaliate,
                        new int[]{player != null ? player.getId() : 0, teamClicked, permitted ? 1 : 0}));
                capa.setRetaliatePlayer(teamClicked, permitted);
            }
            return true;
        }

        if (mx >= SHIP_GUI_RANGE_X && mx < SHIP_GUI_RANGE_X + SHIP_GUI_RANGE_W
                && my >= SHIP_GUI_RANGE_Y && my < SHIP_GUI_RANGE_Y + SHIP_GUI_RANGE_H) {
            if (button != 0 && button != 1) {
                return false;
            }
            CapaTeitoku capa = getCapaTeitoku();
            if (capa != null) {
                int stage = (capa.getShipGuiRangeStage(teamClicked) + (button == 0 ? 1 : 2)) % 3;
                Player player = Minecraft.getInstance().player;
                ModNetworking.sendToServer(new C2SGUIInputPacket(C2SGUIInputPacket.SetShipGuiRange,
                        new int[]{player != null ? player.getId() : 0, teamClicked, stage}));
                capa.setShipGuiRangeStage(teamClicked, stage);
            }
            return true;
        }

        // Handle ship slot clicks (right side, 6 slots)
        if (mx >= 142 && mx <= 250) {
            for (int i = 0; i < 6; i++) {
                int slotY = 5 + i * 27;
                if (my >= slotY && my <= slotY + 25) {
                    handleShipSlotClick(i);
                    return true;
                }
            }
        }

        // Handle team button clicks
        for (int i = 0; i < 9; i++) {
            int btnX = 18 + i * 12;
            int btnY = 167;
            if (mx >= btnX && mx <= btnX + 9 && my >= btnY && my <= btnY + 11) {
                if (this.renamingTeamName) {
                    return true;
                }
                this.teamClicked = i;
                this.listClicked = 0;
                Player player = Minecraft.getInstance().player;
                if (player != null) {
                    // [PORT] 1.10.2 -> 1.20.1: keep server-selected team in sync with formation GUI
                    // selection.
                    ModNetworking.sendToServer(new C2SGUIInputPacket(
                            C2SGUIInputPacket.SetSelect,
                            new int[]{player.getId(), 0, i}));
                }
                // Update local capability
                CapaTeitoku capa = getCapaTeitoku();
                if (capa != null) {
                    capa.setSelectTeam(i);
                }
                return true;
            }
        }

        // Handle rename unit name button (legacy button area)
        if (mx >= 46 && mx <= 94 && my >= 180 && my <= 192) {
            if (!this.renamingTeamName) {
                startRenameTeamName();
            } else {
                submitRenameTeamName();
            }
            return true;
        }

        // Handle formation ship order buttons (legacy UP/DOWN controls)
        if (mx >= 159 && mx <= 189 && my >= 170 && my <= 180) {
            swapSelectedShip(false);
            return true;
        }
        if (mx >= 203 && mx <= 233 && my >= 170 && my <= 180) {
            swapSelectedShip(true);
            return true;
        }

        // Handle formation type button clicks
        for (int i = 0; i < 6; i++) {
            int btnX = 18 + i * 18;
            int btnY = 149;
            if (mx >= btnX && mx <= btnX + 15 && my >= btnY && my <= btnY + 15) {
                // Send formation change to server
                Player player = Minecraft.getInstance().player;
                ModNetworking.sendToServer(new C2SGUIInputPacket(
                        C2SGUIInputPacket.SetFormation,
                        new int[]{player != null ? player.getId() : 0, teamClicked, i}));
                // Update local capability
                CapaTeitoku capa = getCapaTeitoku();
                if (capa != null) {
                    capa.setFormatID(teamClicked, i);
                }
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.renamingTeamName) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                submitRenameTeamName();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                cancelRenameTeamName();
                return true;
            }
            if (this.unitNameField != null && this.unitNameField.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (this.renamingTeamName && this.unitNameField != null) {
            return this.unitNameField.charTyped(codePoint, modifiers);
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (System.currentTimeMillis() >= this.pendingRemoveUntil) {
            this.pendingRemoveSlot = -1;
        }
        if (System.currentTimeMillis() >= this.pendingSummonUntil) this.pendingSummonTeam = -1;
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        int mx = mouseX - this.leftPos;
        int my = mouseY - this.topPos;
        if (isHelpHovered(mx, my)) {
            List<Component> help = new ArrayList<>();
            help.add(Component.translatable("gui.shincolle_kai.formation.help.title"));
            for (int i = 1; i <= HELP_LINE_COUNT; i++) {
                help.add(Component.translatable("gui.shincolle_kai.formation.help." + i));
            }
            graphics.renderTooltip(this.font, help, Optional.empty(), mouseX, mouseY);
        }
        if (mx >= SUMMON_X && mx < SUMMON_X + SUMMON_W && my >= SUMMON_Y && my < SUMMON_Y + SUMMON_H) {
            graphics.renderTooltip(this.font, Component.translatable(this.pendingSummonTeam == this.teamClicked
                    ? "gui.shincolle_kai.formation.summon.confirm" : "gui.shincolle_kai.formation.summon"),
                    mouseX, mouseY);
        }
        if (mx >= SHIP_GUI_RANGE_X && mx < SHIP_GUI_RANGE_X + SHIP_GUI_RANGE_W
                && my >= SHIP_GUI_RANGE_Y && my < SHIP_GUI_RANGE_Y + SHIP_GUI_RANGE_H) {
            graphics.renderTooltip(this.font, List.of(
                    Component.translatable("gui.shincolle_kai.formation.shipguirange.tooltip1"),
                    Component.translatable("gui.shincolle_kai.formation.shipguirange.tooltip2")),
                    Optional.empty(), mouseX, mouseY);
        }
        CapaTeitoku capa = getCapaTeitoku();
        if (capa != null && capa.getTeamMember(teamClicked, listClicked) > 0
                && isRemoveButtonHovered(mouseX - this.leftPos, mouseY - this.topPos)) {
            graphics.renderTooltip(this.font, Component.translatable(this.pendingRemoveSlot == this.listClicked
                    ? "gui.shincolle_kai.formation.remove_confirm" : "gui.shincolle_kai.formation.remove"),
                    mouseX, mouseY);
        }
    }

    private boolean isHelpHovered(int mouseX, int mouseY) {
        return mouseX >= 4 && mouseX <= 44 && mouseY >= 179 && mouseY <= 191;
    }

    private boolean isRemoveButtonHovered(double mouseX, double mouseY) {
        int buttonY = REMOVE_Y + this.listClicked * 27;
        return mouseX >= REMOVE_X && mouseX < REMOVE_X + REMOVE_SIZE
                && mouseY >= buttonY && mouseY < buttonY + REMOVE_SIZE;
    }

    private void handleShipSlotClick(int slot) {
        this.listClicked = slot;

        long now = System.currentTimeMillis();
        if (slot == this.lastSlotClicked && (now - this.lastSlotClickTime) <= 250L) {
            openSelectedShipGui();
        }

        this.lastSlotClicked = slot;
        this.lastSlotClickTime = now;
    }

    private void openSelectedShipGui() {
        Player player = Minecraft.getInstance().player;
        CapaTeitoku capa = getCapaTeitoku();
        if (player == null || capa == null) {
            return;
        }

        int sid = capa.getTeamSID(this.teamClicked, this.listClicked);
        if (sid <= 0) {
            return;
        }

        Entity entity = player.level().getEntity(sid);
        Component notice = null;
        int range = capa.getShipGuiRange(this.teamClicked);
        if (!(entity instanceof BasicEntityShip)) {
            notice = Component.translatable("gui.shincolle_kai.formation.notice.notloaded");
        } else if (player.distanceToSqr(entity) > (double) range * range) {
            notice = Component.translatable("gui.shincolle_kai.formation.notice.outofrange", range);
        }
        if (notice != null) {
            this.slotNotices[teamClicked][listClicked] = notice;
            this.slotNoticeUntil[teamClicked][listClicked] = System.currentTimeMillis() + 2000L;
            return;
        }
        ModNetworking.sendToServer(new C2SGUIInputPacket(
                C2SGUIInputPacket.OpenShipGUI,
                new int[]{player.getId(), 0, sid, teamClicked}));
    }

    private void swapSelectedShip(boolean moveUp) {
        Player player = Minecraft.getInstance().player;
        CapaTeitoku capa = getCapaTeitoku();
        if (player == null || capa == null) {
            return;
        }

        int current = this.listClicked;
        int target = moveUp ? (current <= 0 ? 5 : current - 1) : (current >= 5 ? 0 : current + 1);

        ModNetworking.sendToServer(new C2SGUIInputPacket(
                C2SGUIInputPacket.SwapShip,
                new int[]{player.getId(), 0, current, target}));

        // Client-side optimistic swap so UI responds immediately before server sync
        // packet arrives.
        int currentMember = capa.getTeamMember(this.teamClicked, current);
        int currentSid = capa.getTeamSID(this.teamClicked, current);
        capa.setTeamMember(this.teamClicked, current, capa.getTeamMember(this.teamClicked, target));
        capa.setTeamSID(this.teamClicked, current, capa.getTeamSID(this.teamClicked, target));
        capa.setTeamMember(this.teamClicked, target, currentMember);
        capa.setTeamSID(this.teamClicked, target, currentSid);

        this.listClicked = target;
    }

    private void startRenameTeamName() {
        CapaTeitoku capa = getCapaTeitoku();
        if (this.unitNameField == null || capa == null) {
            return;
        }

        this.renamingTeamName = true;
        this.unitNameField.setVisible(true);
        this.unitNameField.setFocused(true);
        this.unitNameField.setValue(capa.getUnitName(this.teamClicked));
        this.unitNameField.setCursorPosition(this.unitNameField.getValue().length());
        this.setFocused(this.unitNameField);
    }

    private void submitRenameTeamName() {
        CapaTeitoku capa = getCapaTeitoku();
        Player player = Minecraft.getInstance().player;
        if (!this.renamingTeamName || this.unitNameField == null || capa == null || player == null) {
            cancelRenameTeamName();
            return;
        }

        String newName = this.unitNameField.getValue().trim();
        if (!newName.isEmpty()) {
            ModNetworking.sendToServer(new C2SGUIInputPacket(
                    C2SGUIInputPacket.SetUnitName,
                    new int[]{player.getId(), 0, this.teamClicked},
                    newName));
            capa.setUnitName(this.teamClicked, newName);
        }

        cancelRenameTeamName();
    }

    private void cancelRenameTeamName() {
        this.renamingTeamName = false;
        if (this.unitNameField != null) {
            this.unitNameField.setFocused(false);
            this.unitNameField.setVisible(false);
        }
        this.setFocused(null);
    }
}
