package com.example.keybindroulette;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class KeybindRouletteMod implements ClientModInitializer {
    // 15 giây = 300 ticks (20 ticks = 1 giây)
    private static final int INTERVAL_TICKS = 300;
    private int tickCounter = 0;
    private final Random random = new Random();

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Chỉ đếm giờ khi đang ở trong thế giới chơi và không mở menu tạm dừng
            if (client.player != null && client.level != null && !client.isPaused()) {
                tickCounter++;

                if (tickCounter >= INTERVAL_TICKS) {
                    tickCounter = 0;
                    removeRandomKeybind(client);
                }
            }
        });
    }

    private void removeRandomKeybind(Minecraft client) {
        KeyMapping[] allKeys = client.options.keyMappings;
        List<KeyMapping> boundKeys = new ArrayList<>();

        // Lọc ra danh sách các phím hiện đang được gán nút
        for (KeyMapping key : allKeys) {
            if (!key.isUnbound()) {
                boundKeys.add(key);
            }
        }

        if (!boundKeys.isEmpty()) {
            KeyMapping targetKey = boundKeys.get(random.nextInt(boundKeys.size()));
            
            // Lưu lại tên phím cũ và tên chức năng trước khi xóa
            Component oldKeyButton = targetKey.getTranslatedKeyMessage();
            Component actionName = Component.translatable(targetKey.getName());
            
            // Xóa phím tắt (đặt về UNKNOWN)
            targetKey.setKey(InputConstants.UNKNOWN);
            KeyMapping.resetMapping();
            client.options.save();

            // Tạo nội dung thông báo chi tiết
            Component alertMessage = Component.literal("ĐÃ XÓA PHÍM: ")
                    .withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
                    .append(actionName.copy().withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal(" (Nút cũ: ").withStyle(ChatFormatting.GRAY))
                    .append(oldKeyButton.copy().withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(")").withStyle(ChatFormatting.GRAY));

            // 1. Gửi thông báo vào khung chat
            client.player.displayClientMessage(
                Component.literal("[Keybind Roulette] ").withStyle(ChatFormatting.DARK_RED).append(alertMessage),
                false
            );

            // 2. Hiện thông báo nổi ngay trên thanh hotbar (Action Bar)
            client.player.displayClientMessage(alertMessage, true);

            // 3. Phát âm thanh cảnh báo
            client.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0f, 0.5f);
        } else {
            // Thông báo khi toàn bộ phím tắt đã bị xóa sạch
            client.player.displayClientMessage(
                Component.literal("[Keybind Roulette] Toàn bộ phím tắt của bạn đã bị xóa sạch!").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD),
                true
            );
        }
    }
}
