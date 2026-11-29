package com.example.keybindroulette;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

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
            if (client.player != null && client.world != null && !client.isPaused()) {
                tickCounter++;

                if (tickCounter >= INTERVAL_TICKS) {
                    tickCounter = 0;
                    removeRandomKeybind(client);
                }
            }
        });
    }

    private void removeRandomKeybind(MinecraftClient client) {
        KeyBinding[] allKeys = client.options.allKeys;
        List<KeyBinding> boundKeys = new ArrayList<>();

        // Lọc ra danh sách các phím hiện đang được gán nút
        for (KeyBinding key : allKeys) {
            if (!key.isUnbound()) {
                boundKeys.add(key);
            }
        }

        if (!boundKeys.isEmpty()) {
            KeyBinding targetKey = boundKeys.get(random.nextInt(boundKeys.size()));
            
            // Lưu lại tên phím cũ và tên chức năng trước khi xóa
            Text oldKeyButton = targetKey.getBoundKeyLocalizedText();
            Text actionName = Text.translatable(targetKey.getTranslationKey());
            
            // Xóa phím tắt
            targetKey.setBoundKey(InputUtil.UNKNOWN_KEY);
            KeyBinding.updateKeysByCode();
            client.options.write();

            // Tạo nội dung thông báo chi tiết
            Text alertMessage = Text.literal("ĐÃ XÓA PHÍM: ")
                    .formatted(Formatting.RED, Formatting.BOLD)
                    .append(actionName.copy().formatted(Formatting.YELLOW))
                    .append(Text.literal(" (Nút cũ: ").formatted(Formatting.GRAY))
                    .append(oldKeyButton.copy().formatted(Formatting.AQUA))
                    .append(Text.literal(")").formatted(Formatting.GRAY));

            // 1. Gửi thông báo vào khung chat
            client.player.sendMessage(
                Text.literal("[Keybind Roulette] ").formatted(Formatting.DARK_RED).append(alertMessage),
                false
            );

            // 2. Hiện thông báo nổi ngay trên thanh hotbar (Action Bar) để dễ nhìn khi đang chơi
            client.player.sendMessage(alertMessage, true);

            // 3. Phát âm thanh cảnh báo
            client.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 0.5f);
        } else {
            // Thông báo khi toàn bộ phím tắt đã bị xóa sạch
            client.player.sendMessage(
                Text.literal("[Keybind Roulette] Toàn bộ phím tắt của bạn đã bị xóa sạch!").formatted(Formatting.DARK_RED, Formatting.BOLD),
                true
            );
        }
    }
}
