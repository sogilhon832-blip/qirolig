package uz.qirollik;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.*;

public class Qirollik implements ModInitializer {
    public static final String BOOK = "AI Kitobi";
    private final Map<UUID, Deque<String>> memory = new HashMap<>();

    @Override
    public void onInitialize() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
            ServerPlayer player = handler.getPlayer();
            if (player.getTags().contains("qirollik_kitob")) return;
            ItemStack book = new ItemStack(Items.BOOK);
            book.set(DataComponents.CUSTOM_NAME, Component.literal(BOOK));
            if (player.getInventory().add(book)) player.addTag("qirollik_kitob");
            player.sendSystemMessage(Component.literal(
                    "AI Kitobini o'ng tugma bilan oching. Qasr uchun: /qirollik qur"));
        }));

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
                dispatcher.register(Commands.literal("qirollik").then(Commands.literal("qur").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    Castle.build((ServerLevel) player.level(), player.blockPosition().north(34));
                    player.sendSystemMessage(Component.literal("Qasr shimol tomonda qurildi!"));
                    return 1;
                }))));

        // yaqindagi qishloqli bilan chat orqali gaplashish
        ServerMessageEvents.CHAT_MESSAGE.register((message, player, params) -> {
            List<Entity> near = player.level().getEntities(player, player.getBoundingBox().inflate(6),
                    e -> e.getType() == EntityType.VILLAGER);
            near.stream().min(Comparator.comparingDouble(player::distanceToSqr))
                    .ifPresent(v -> talk(player, v, message.signedContent()));
        });

        // Shift + o'ng tugma: sovg'a berish
        UseEntityCallback.EVENT.register((user, level, hand, entity, hit) -> {
            if (hand != InteractionHand.MAIN_HAND || entity.getType() != EntityType.VILLAGER
                    || !user.isShiftKeyDown() || user.getItemInHand(hand).isEmpty()) {
                return InteractionResult.PASS;
            }
            if (user instanceof ServerPlayer player) {
                ItemStack stack = player.getItemInHand(hand);
                String item = stack.getHoverName().getString();
                stack.shrink(1);
                talk(player, entity, "(Senga sovg'a berdim: " + item + ")");
            }
            return InteractionResult.SUCCESS;
        });
    }

    private void talk(ServerPlayer player, Entity villager, String text) {
        UUID id = villager.getUUID();
        boolean king = villager.getTags().contains("qirol");
        String name = king ? "Qirol" : Personality.name(id);
        Deque<String> history = memory.computeIfAbsent(id, k -> new ArrayDeque<>());

        String system = "Sen Minecraft qishlog'ida yashaydigan " + name + " ismli odamsan. "
                + (king ? "Sen qirolsan: ulug'vor va adolatli gapir. " : "Qirollik fuqarosisan. ")
                + "Xaraktering: " + Personality.describe(id) + ". O'zbek tilida, oddiy odamdek, "
                + "1-2 qisqa gap bilan javob ber. Oldingi suhbat:\n" + String.join("\n", history);

        Ai.ask(system, text).thenAccept(answer -> ((ServerLevel) player.level()).getServer().execute(() -> {
            player.sendSystemMessage(Component.literal(name + ": " + answer));
            history.add("O'yinchi: " + text);
            history.add(name + ": " + answer);
            while (history.size() > 10) history.removeFirst();
        }));
    }
}
