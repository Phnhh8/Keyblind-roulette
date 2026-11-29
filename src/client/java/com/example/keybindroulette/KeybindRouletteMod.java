package com.example.keybindroulette;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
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
            // Chỉ đếm thời gian khi đang ở trong thế giới chơi và không mở menu tạm dừng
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

        // Lọc ra danh sách các phím hiện đang được gán nút (chưa bị xóa)
        for (KeyBinding key : allKeys) {
            if (!key.isUnbound()) {
                boundKeys.add(key);
            }
        }

        // Nếu vẫn còn phím để xóa
        if (!boundKeys.isEmpty()) {
            KeyBinding targetKey = boundKeys.get(random.nextInt(boundKeys.size()));
            
            // Lấy tên chức năng của phím trước khi xóa để thông báo
            Text keyName = Text.translatable(targetKey.getTranslationKey());
            
            // Xóa phím tắt (đặt về UNKNOWN / Not Bound)
            targetKey.setBoundKey(InputUtil.UNKNOWN_KEY);
            KeyBinding.updateKeysByCode();
            client.options.write(); // Lưu lại cài đặt

            // Gửi thông báo lên màn hình chat
            client.player.sendMessage(
                Text.literal("[Keybind Roulette] Đã xóa phím chức năng: ")
                    .formatted(Formatting.RED)
                    .append(keyName.copy().formatted(Formatting.YELLOW, Formatting.BOLD)),
                false
            );
        }
    }
}
