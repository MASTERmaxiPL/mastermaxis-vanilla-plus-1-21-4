package net.mastermaxi.mastermaxisvanillaplus.network;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.mastermaxi.mastermaxisvanillaplus.entity.EntityInit;
import net.mastermaxi.mastermaxisvanillaplus.entity.custom.BackpackEntity;
import net.mastermaxi.mastermaxisvanillaplus.item.BackpackItem;
import net.mastermaxi.mastermaxisvanillaplus.item.QuiverItem;
import net.mastermaxi.mastermaxisvanillaplus.screen.BackpackScreenHandler;
import net.mastermaxi.mastermaxisvanillaplus.screen.QuiverScreenHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public class ModNetworking {

    @SuppressWarnings("resource")
    public static void initialize() {
        // Register payloads
        PayloadTypeRegistry.playC2S().register(OpenBackpackC2SPayload.ID, OpenBackpackC2SPayload.PACKET_CODEC);
        PayloadTypeRegistry.playC2S().register(PlaceBackpackC2SPayload.ID, PlaceBackpackC2SPayload.PACKET_CODEC);
        PayloadTypeRegistry.playC2S().register(OpenBeltC2SPayload.ID, OpenBeltC2SPayload.PACKET_CODEC);
        PayloadTypeRegistry.playC2S().register(TogglePotionBandolierC2SPayload.ID, TogglePotionBandolierC2SPayload.PACKET_CODEC);
        PayloadTypeRegistry.playC2S().register(SelectPotionBandolierSlotC2SPayload.ID, SelectPotionBandolierSlotC2SPayload.PACKET_CODEC);
        PayloadTypeRegistry.playC2S().register(SwapToolPouchC2SPayload.ID, SwapToolPouchC2SPayload.PACKET_CODEC);
        PayloadTypeRegistry.playC2S().register(ToggleBuildingSackC2SPayload.ID, ToggleBuildingSackC2SPayload.PACKET_CODEC);
        PayloadTypeRegistry.playS2C().register(PlayBackpackJukeboxS2CPayload.ID, PlayBackpackJukeboxS2CPayload.PACKET_CODEC);
        PayloadTypeRegistry.playS2C().register(StopBackpackJukeboxS2CPayload.ID, StopBackpackJukeboxS2CPayload.PACKET_CODEC);

        // Open Backpack Key Packet Handler
        ServerPlayNetworking.registerGlobalReceiver(OpenBackpackC2SPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> openEquippedBackpackOrQuiver(player));
        });

        // Place Backpack Key Packet Handler
        ServerPlayNetworking.registerGlobalReceiver(PlaceBackpackC2SPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> placeBackpackFromBackSlot(player));
        });

        // Open Belt Item GUI Packet Handler
        ServerPlayNetworking.registerGlobalReceiver(OpenBeltC2SPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> openEquippedBeltItem(player));
        });

        // Toggle Potion Bandolier Active Mode Packet Handler
        ServerPlayNetworking.registerGlobalReceiver(TogglePotionBandolierC2SPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            boolean active = payload.active();
            int slot = payload.slotIndex();
            context.server().execute(() -> net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierHelper.setBandolierActive(player, active, slot));
        });

        // Save Potion Bandolier Selected Slot Packet Handler
        ServerPlayNetworking.registerGlobalReceiver(SelectPotionBandolierSlotC2SPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            int slot = payload.slotIndex();
            context.server().execute(() -> net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierHelper.saveSelectedSlot(player, slot));
        });

        // Swap Tool Pouch Tool Packet Handler
        ServerPlayNetworking.registerGlobalReceiver(SwapToolPouchC2SPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            int slot = payload.slotIndex();
            context.server().execute(() -> handleToolSwap(player, slot));
        });

        // Toggle Building Sack Mode Packet Handler
        ServerPlayNetworking.registerGlobalReceiver(ToggleBuildingSackC2SPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> net.mastermaxi.mastermaxisvanillaplus.item.BuildingSackHelper.toggleActive(player));
        });

        // Shift + Right Click with empty hand on block to place backpack
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            if (!player.isSneaking()) return ActionResult.PASS;
            if (!player.getMainHandStack().isEmpty()) return ActionResult.PASS;

            if (world.isClient) {
                AccessoriesCapability cap = AccessoriesCapability.get(player);
                if (cap != null) {
                    AccessoriesContainer back = cap.getContainers().get("back");
                    if (back != null) {
                        ItemStack stack = back.getAccessories().getStack(0);
                        if (stack.getItem() instanceof BackpackItem || stack.getItem() instanceof QuiverItem) {
                            return ActionResult.SUCCESS;
                        }
                    }
                }
                return ActionResult.PASS;
            }

            if (player instanceof ServerPlayerEntity serverPlayer) {
                if (placeBackpackAtBlock(serverPlayer, hitResult)) {
                    return ActionResult.SUCCESS;
                }
            }

            return ActionResult.PASS;
        });

        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            if (net.mastermaxi.mastermaxisvanillaplus.item.BackpackUpgradeHelper.isPlayingJukebox(handler.player)) {
                net.mastermaxi.mastermaxisvanillaplus.item.BackpackUpgradeHelper.stopJukebox(handler.player, true);
            }
            ItemStack bandolier = net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierItem.getEquippedBandolier(handler.player);
            if (!bandolier.isEmpty()) {
                net.mastermaxi.mastermaxisvanillaplus.component.PotionBandolierState state = bandolier.getOrDefault(
                        net.mastermaxi.mastermaxisvanillaplus.component.ModDataComponentTypes.POTION_BANDOLIER_STATE,
                        net.mastermaxi.mastermaxisvanillaplus.component.PotionBandolierState.DEFAULT
                );
                if (state.active()) {
                    net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierHelper.setBandolierActive(handler.player, false, state.lastPotionSlot());
                }
            }
        });
    }

    public static void openEquippedBackpackOrQuiver(ServerPlayerEntity player) {
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return;

        AccessoriesContainer back = cap.getContainers().get("back");
        if (back == null) return;

        ItemStack stack = back.getAccessories().getStack(0);
        if (stack.getItem() instanceof BackpackItem backpackItem) {
            player.openHandledScreen(new ExtendedScreenHandlerFactory<BackpackPayload>() {
                @Override
                public BackpackPayload getScreenOpeningData(ServerPlayerEntity player) {
                    return new BackpackPayload(backpackItem.getTier().ordinal(), -1);
                }

                @Override
                public Text getDisplayName() {
                    return stack.getName();
                }

                @Override
                public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
                    return new BackpackScreenHandler(syncId, playerInventory, stack, backpackItem.getTier(), -1);
                }
            });
        } else if (stack.getItem() instanceof QuiverItem) {
            player.openHandledScreen(new NamedScreenHandlerFactory() {
                @Override
                public Text getDisplayName() {
                    return stack.getName();
                }

                @Override
                public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
                    return new QuiverScreenHandler(syncId, playerInventory, stack);
                }
            });
        }
    }

    public static boolean placeBackpackAtBlock(ServerPlayerEntity player, BlockHitResult hitResult) {
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return false;

        AccessoriesContainer back = cap.getContainers().get("back");
        if (back == null) return false;

        ItemStack stack = back.getAccessories().getStack(0);
        if (!(stack.getItem() instanceof BackpackItem || stack.getItem() instanceof QuiverItem)) return false;

        BlockPos placePos = hitResult.getBlockPos().offset(hitResult.getSide());
        World world = player.getWorld();

        BackpackEntity entity = new BackpackEntity(EntityInit.BACKPACK, world);
        entity.refreshPositionAndAngles(placePos.getX() + 0.5, placePos.getY(), placePos.getZ() + 0.5, player.getYaw() + 180.0F, 0.0F);
        entity.setBackpackStack(stack.copy());

        BackpackItem.IS_PLACING_AS_ENTITY.set(true);
        try {
            back.getAccessories().setStack(0, ItemStack.EMPTY);
            if (back.getAccessories() instanceof io.wispforest.accessories.impl.ExpandedSimpleContainer esc) {
                esc.setPreviousItem(0, ItemStack.EMPTY);
            }
            back.markChanged();
        } finally {
            BackpackItem.IS_PLACING_AS_ENTITY.set(false);
        }

        world.spawnEntity(entity);
        world.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);

        return true;
    }

    public static void placeBackpackFromBackSlot(ServerPlayerEntity player) {
        Vec3d eyePos = player.getEyePos();
        Vec3d lookVec = player.getRotationVec(1.0F);
        Vec3d reachVec = eyePos.add(lookVec.multiply(4.5));

        BlockHitResult hitResult = player.getWorld().raycast(new RaycastContext(
                eyePos, reachVec, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player
        ));

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            placeBackpackAtBlock(player, hitResult);
        }
    }

    public static void openEquippedBeltItem(ServerPlayerEntity player) {
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return;
        AccessoriesContainer belt = cap.getContainers().get("belt");
        if (belt == null) return;
        ItemStack beltStack = belt.getAccessories().getStack(0);
        if (beltStack.isEmpty()) return;

        if (beltStack.getItem() instanceof net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierItem) {
            net.mastermaxi.mastermaxisvanillaplus.component.PotionBandolierState state = beltStack.getOrDefault(
                    net.mastermaxi.mastermaxisvanillaplus.component.ModDataComponentTypes.POTION_BANDOLIER_STATE,
                    net.mastermaxi.mastermaxisvanillaplus.component.PotionBandolierState.DEFAULT
            );
            if (state.active()) {
                net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierHelper.setBandolierActive(player, false, state.lastPotionSlot());
            }
            player.openHandledScreen(new NamedScreenHandlerFactory() {
                @Override
                public Text getDisplayName() {
                    return beltStack.getName();
                }

                @Override
                public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
                    return new net.mastermaxi.mastermaxisvanillaplus.screen.PotionBandolierScreenHandler(syncId, playerInventory, beltStack);
                }
            });
        } else if (beltStack.getItem() instanceof net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem) {
            player.openHandledScreen(new NamedScreenHandlerFactory() {
                @Override
                public Text getDisplayName() {
                    return beltStack.getName();
                }

                @Override
                public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
                    return new net.mastermaxi.mastermaxisvanillaplus.screen.ToolPouchScreenHandler(syncId, playerInventory, beltStack);
                }
            });
        } else if (beltStack.getItem() instanceof net.mastermaxi.mastermaxisvanillaplus.item.BuildingSackItem) {
            player.openHandledScreen(new NamedScreenHandlerFactory() {
                @Override
                public Text getDisplayName() {
                    return beltStack.getName();
                }

                @Override
                public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
                    return new net.mastermaxi.mastermaxisvanillaplus.screen.BuildingSackScreenHandler(syncId, playerInventory, beltStack);
                }
            });
        }
    }

    public static void handleToolSwap(ServerPlayerEntity player, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem.SLOTS) return;
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return;
        AccessoriesContainer belt = cap.getContainers().get("belt");
        if (belt == null) return;
        ItemStack toolPouchStack = belt.getAccessories().getStack(0);
        if (!(toolPouchStack.getItem() instanceof net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem)) return;

        ItemStack held = player.getMainHandStack();
        if (!held.isEmpty() && !net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem.isTool(held)) return;

        net.minecraft.util.collection.DefaultedList<ItemStack> tools = net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem.getStoredTools(toolPouchStack);
        ItemStack targetTool = tools.get(slotIndex);
        if (targetTool.isEmpty() && held.isEmpty()) return;

        tools.set(slotIndex, held.copy());
        player.setStackInHand(Hand.MAIN_HAND, targetTool.copy());
        net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem.setStoredTools(toolPouchStack, tools);
        belt.markChanged();

        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
        net.mastermaxi.mastermaxisvanillaplus.item.ContainerItemHelper.syncPlayerScreenHandlers(player);
    }
}
