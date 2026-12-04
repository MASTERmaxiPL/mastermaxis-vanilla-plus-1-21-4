package net.mastermaxi.mastermaxisvanillaplus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.mastermaxi.mastermaxisvanillaplus.block.Blocks;
import net.mastermaxi.mastermaxisvanillaplus.entity.EntityInit;
import net.mastermaxi.mastermaxisvanillaplus.entity.client.BabyOstrichEntityModel;
import net.mastermaxi.mastermaxisvanillaplus.entity.client.OstrichEntityModel;
import net.mastermaxi.mastermaxisvanillaplus.entity.client.OstrichEntityRenderer;
import net.mastermaxi.mastermaxisvanillaplus.entity.client.PigMuddedTopEntityModel;
import net.mastermaxi.mastermaxisvanillaplus.fluid.FluidInit;
import net.mastermaxi.mastermaxisvanillaplus.model.Ender_Backpack;
import net.mastermaxi.mastermaxisvanillaplus.model.Iron_Netherite_Backpack;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.world.biome.FoliageColors;

@SuppressWarnings("unused")
public class MASTERmaxisVanillaPlusClient implements ClientModInitializer {
    @Override
    @SuppressWarnings("resource")
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(Blocks.MUDSTONE_DOOR, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(Blocks.BAOBAB_DOOR, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(Blocks.BAOBAB_SAPLING, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(Blocks.REDTHORN, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(Blocks.GRASSY_RED_SOIL, RenderLayer.getCutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlock(Blocks.INFECTED_MOUND, RenderLayer.getCutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlock(Blocks.TERMITE_TRAIL, RenderLayer.getCutout());

        BlockRenderLayerMap.INSTANCE.putBlock(Blocks.BAOBAB_LEAVES, RenderLayer.getCutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlock(Blocks.BAOBAB_LEAVES_FLOWERS, RenderLayer.getCutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlock(Blocks.BAOBAB_LEAVES_FRUIT, RenderLayer.getCutoutMipped());

        net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(
                net.mastermaxi.mastermaxisvanillaplus.block.BlockEntities.INFECTED_WOOD,
                net.mastermaxi.mastermaxisvanillaplus.block.client.InfectedWoodBlockEntityRenderer::new
        );

        EntityRendererRegistry.register(EntityInit.MUD_BALL, FlyingItemEntityRenderer::new);

        EntityRendererRegistry.register(EntityInit.OSTRICH_EGG, FlyingItemEntityRenderer::new);

        // Register custom models and renderers for shooting entities
        EntityModelLayerRegistry.registerModelLayer(net.mastermaxi.mastermaxisvanillaplus.entity.client.BoltEntityModel.LAYER_LOCATION, net.mastermaxi.mastermaxisvanillaplus.entity.client.BoltEntityModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(net.mastermaxi.mastermaxisvanillaplus.entity.client.PrismarineArrowEntityModel.LAYER_LOCATION, net.mastermaxi.mastermaxisvanillaplus.entity.client.PrismarineArrowEntityModel::getTexturedModelData);

        EntityRendererRegistry.register(EntityInit.HEAVY_ARROW, net.mastermaxi.mastermaxisvanillaplus.entity.client.HeavyArrowEntityRenderer::new);
        EntityRendererRegistry.register(EntityInit.BOLT, net.mastermaxi.mastermaxisvanillaplus.entity.client.BoltEntityRenderer::new);
        EntityRendererRegistry.register(EntityInit.PRISMARINE_ARROW, net.mastermaxi.mastermaxisvanillaplus.entity.client.PrismarineArrowEntityRenderer::new);
        EntityRendererRegistry.register(EntityInit.PRISMARINE_HEAVY_ARROW, net.mastermaxi.mastermaxisvanillaplus.entity.client.PrismarineArrowEntityRenderer::new);

        FluidRenderHandlerRegistry.INSTANCE.register(FluidInit.MUD_WATER_STILL, FluidInit.MUD_WATER_FLOWING, SimpleFluidRenderHandler.coloredWater(0x5C3A1E));

        EntityModelLayerRegistry.registerModelLayer(OstrichEntityModel.OSTRICH, OstrichEntityModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(BabyOstrichEntityModel.BABY_OSTRICH, BabyOstrichEntityModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(PigMuddedTopEntityModel.LAYER_LOCATION, PigMuddedTopEntityModel::getTexturedModelData);
        EntityRendererRegistry.register(EntityInit.OSTRICH, OstrichEntityRenderer::new);

        BlockRenderLayerMap.INSTANCE.putFluids(RenderLayer.getTranslucent(), FluidInit.MUD_WATER_STILL, FluidInit.MUD_WATER_FLOWING);

        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.BLOCK.register(
                (state, world, pos, tintIndex) -> world != null && pos != null ? BiomeColors.getFoliageColor(world, pos) : FoliageColors.DEFAULT,
                Blocks.BAOBAB_LEAVES,
                Blocks.BAOBAB_LEAVES_FLOWERS,
                Blocks.BAOBAB_LEAVES_FRUIT
        );

        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.BLOCK.register(
                (state, world, pos, tintIndex) -> world != null && pos != null ? BiomeColors.getGrassColor(world, pos) : net.minecraft.world.biome.GrassColors.getDefaultColor(),
                Blocks.GRASSY_RED_SOIL
        );

        // Redthorn: biome layer (tintindex 0) gets grass color; spike layer has no tintindex so stays red
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.BLOCK.register(
                (state, world, pos, tintIndex) -> world != null && pos != null ? BiomeColors.getFoliageColor(world, pos) : FoliageColors.DEFAULT,
                Blocks.REDTHORN
        );

        net.minecraft.client.gui.screen.ingame.HandledScreens.register(
                net.mastermaxi.mastermaxisvanillaplus.screen.ModScreenHandlerTypes.FLETCHING_TABLE,
                net.mastermaxi.mastermaxisvanillaplus.client.gui.screen.FletchingTableScreen::new
        );

        net.minecraft.client.gui.screen.ingame.HandledScreens.register(
                net.mastermaxi.mastermaxisvanillaplus.screen.ModScreenHandlerTypes.BACKPACK,
                net.mastermaxi.mastermaxisvanillaplus.client.gui.screen.BackpackScreen::new
        );

        net.minecraft.client.gui.screen.ingame.HandledScreens.register(
                net.mastermaxi.mastermaxisvanillaplus.screen.ModScreenHandlerTypes.QUIVER,
                net.mastermaxi.mastermaxisvanillaplus.client.gui.screen.QuiverScreen::new
        );

        net.minecraft.client.gui.screen.ingame.HandledScreens.register(
                net.mastermaxi.mastermaxisvanillaplus.screen.ModScreenHandlerTypes.POTION_BANDOLIER,
                net.mastermaxi.mastermaxisvanillaplus.client.gui.screen.PotionBandolierScreen::new
        );

        net.minecraft.client.gui.screen.ingame.HandledScreens.register(
                net.mastermaxi.mastermaxisvanillaplus.screen.ModScreenHandlerTypes.TOOL_POUCH,
                net.mastermaxi.mastermaxisvanillaplus.client.gui.screen.ToolPouchScreen::new
        );

        net.minecraft.client.gui.screen.ingame.HandledScreens.register(
                net.mastermaxi.mastermaxisvanillaplus.screen.ModScreenHandlerTypes.BUILDING_SACK,
                net.mastermaxi.mastermaxisvanillaplus.client.gui.screen.BuildingSackScreen::new
        );

        // Register backpack and quiver model layers
        EntityModelLayerRegistry.registerModelLayer(net.mastermaxi.mastermaxisvanillaplus.model.Leather_Backpack.LAYER_LOCATION, net.mastermaxi.mastermaxisvanillaplus.model.Leather_Backpack::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(Iron_Netherite_Backpack.LAYER_LOCATION, Iron_Netherite_Backpack::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(net.mastermaxi.mastermaxisvanillaplus.model.Backpack_With_Quiver.LAYER_LOCATION, net.mastermaxi.mastermaxisvanillaplus.model.Backpack_With_Quiver::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(net.mastermaxi.mastermaxisvanillaplus.model.Backpack_With_Quiver_Arrows.LAYER_LOCATION, net.mastermaxi.mastermaxisvanillaplus.model.Backpack_With_Quiver_Arrows::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(Ender_Backpack.LAYER_LOCATION, Ender_Backpack::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(net.mastermaxi.mastermaxisvanillaplus.model.QuiverModel.LAYER_LOCATION, net.mastermaxi.mastermaxisvanillaplus.model.QuiverModel::getTexturedModelData);

        // Register backpack entity renderer
        EntityRendererRegistry.register(EntityInit.BACKPACK, net.mastermaxi.mastermaxisvanillaplus.entity.client.BackpackEntityRenderer::new);

        // Register Accessory renderers for worn backpacks and quiver
        net.mastermaxi.mastermaxisvanillaplus.client.renderer.BackpackAccessoryRenderer accessoryRenderer = new net.mastermaxi.mastermaxisvanillaplus.client.renderer.BackpackAccessoryRenderer();
        io.wispforest.accessories.api.client.AccessoriesRendererRegistry.registerRenderer(net.mastermaxi.mastermaxisvanillaplus.item.ItemInit.LEATHER_BACKPACK, () -> accessoryRenderer);
        io.wispforest.accessories.api.client.AccessoriesRendererRegistry.registerRenderer(net.mastermaxi.mastermaxisvanillaplus.item.ItemInit.IRON_BACKPACK, () -> accessoryRenderer);
        io.wispforest.accessories.api.client.AccessoriesRendererRegistry.registerRenderer(net.mastermaxi.mastermaxisvanillaplus.item.ItemInit.IRON_BACKPACK_WITH_QUIVER, () -> accessoryRenderer);
        io.wispforest.accessories.api.client.AccessoriesRendererRegistry.registerRenderer(net.mastermaxi.mastermaxisvanillaplus.item.ItemInit.NETHERITE_BACKPACK, () -> accessoryRenderer);
        io.wispforest.accessories.api.client.AccessoriesRendererRegistry.registerRenderer(net.mastermaxi.mastermaxisvanillaplus.item.ItemInit.ENDER_BACKPACK, () -> accessoryRenderer);
        io.wispforest.accessories.api.client.AccessoriesRendererRegistry.registerRenderer(net.mastermaxi.mastermaxisvanillaplus.item.ItemInit.QUIVER, () -> accessoryRenderer);

        net.mastermaxi.mastermaxisvanillaplus.client.ModClientConfig.load();

        // Register Keybindings
        KEY_OPEN_BACKPACK = net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(
                new net.minecraft.client.option.KeyBinding(
                        "key.mastermaxisvanillaplus.open_backpack",
                        org.lwjgl.glfw.GLFW.GLFW_KEY_B,
                        "category.mastermaxisvanillaplus"
                )
        );
        KEY_PLACE_BACKPACK = net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(
                new net.minecraft.client.option.KeyBinding(
                        "key.mastermaxisvanillaplus.place_backpack",
                        org.lwjgl.glfw.GLFW.GLFW_KEY_V,
                        "category.mastermaxisvanillaplus"
                )
        );
        net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierHelper.clientActiveProvider =
                net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler::isActiveForPlayer;
        net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierHelper.clientSlotProvider =
                player -> net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler.getSelectedIndex();

        KEY_OPEN_BELT = net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(
                new net.minecraft.client.option.KeyBinding(
                        "key.mastermaxisvanillaplus.open_belt",
                        org.lwjgl.glfw.GLFW.GLFW_KEY_G,
                        "category.mastermaxisvanillaplus"
                )
        );
        KEY_BELT_CONFIG = net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(
                new net.minecraft.client.option.KeyBinding(
                        "key.mastermaxisvanillaplus.belt_config",
                        org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN,
                        "category.mastermaxisvanillaplus"
                )
        );

        net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(
                        net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal("beltconfig")
                                .executes(context -> {
                                    net.minecraft.client.MinecraftClient mc = context.getSource().getClient();
                                    mc.send(() -> mc.setScreen(new net.mastermaxi.mastermaxisvanillaplus.client.gui.screen.BeltHudConfigScreen(null)));
                                    return 1;
                                })
                )
        );

        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (KEY_OPEN_BACKPACK.wasPressed()) {
                net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new net.mastermaxi.mastermaxisvanillaplus.network.OpenBackpackC2SPayload());
            }
            while (KEY_PLACE_BACKPACK.wasPressed()) {
                net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new net.mastermaxi.mastermaxisvanillaplus.network.PlaceBackpackC2SPayload());
            }
            while (KEY_BELT_CONFIG.wasPressed()) {
                client.setScreen(new net.mastermaxi.mastermaxisvanillaplus.client.gui.screen.BeltHudConfigScreen(client.currentScreen));
            }
            while (KEY_OPEN_BELT.wasPressed()) {
                if (net.minecraft.client.gui.screen.Screen.hasShiftDown()) {
                    net.mastermaxi.mastermaxisvanillaplus.client.ToolPouchClientHandler.closeOverlay();
                    net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler.closeOverlay();
                    net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new net.mastermaxi.mastermaxisvanillaplus.network.OpenBeltC2SPayload());
                } else if (client.player != null) {
                    io.wispforest.accessories.api.AccessoriesCapability cap = io.wispforest.accessories.api.AccessoriesCapability.get(client.player);
                    io.wispforest.accessories.api.AccessoriesContainer belt = cap != null ? cap.getContainers().get("belt") : null;
                    net.minecraft.item.ItemStack beltStack = belt != null ? belt.getAccessories().getStack(0) : net.minecraft.item.ItemStack.EMPTY;

                    if (beltStack.getItem() instanceof net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierItem) {
                        net.mastermaxi.mastermaxisvanillaplus.client.ToolPouchClientHandler.closeOverlay();
                        net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler.toggleOverlay();
                    } else if (beltStack.getItem() instanceof net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem) {
                        net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler.closeOverlay();
                        net.mastermaxi.mastermaxisvanillaplus.client.ToolPouchClientHandler.toggleOverlay();
                    } else if (beltStack.getItem() instanceof net.mastermaxi.mastermaxisvanillaplus.item.BuildingSackItem) {
                        net.mastermaxi.mastermaxisvanillaplus.client.ToolPouchClientHandler.closeOverlay();
                        net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler.closeOverlay();
                        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new net.mastermaxi.mastermaxisvanillaplus.network.ToggleBuildingSackC2SPayload());
                    }
                }
            }
        });

        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.mastermaxi.mastermaxisvanillaplus.network.PlayBackpackJukeboxS2CPayload.ID,
                (payload, context) -> context.client().execute(() -> {
                    net.minecraft.client.world.ClientWorld world = context.client().world;
                    if (world != null) {
                        net.minecraft.entity.Entity entity = world.getEntityById(payload.entityId());
                        if (entity instanceof net.minecraft.entity.player.PlayerEntity player) {
                            net.mastermaxi.mastermaxisvanillaplus.client.sound.BackpackJukeboxSoundManager.play(player, payload.song());
                        }
                    }
                })
        );

        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.mastermaxi.mastermaxisvanillaplus.network.StopBackpackJukeboxS2CPayload.ID,
                (payload, context) -> context.client().execute(
                        () -> net.mastermaxi.mastermaxisvanillaplus.client.sound.BackpackJukeboxSoundManager.stop(payload.entityId())
                )
        );

        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            net.mastermaxi.mastermaxisvanillaplus.client.sound.BackpackJukeboxSoundManager.stopAll();
            net.mastermaxi.mastermaxisvanillaplus.client.ToolPouchClientHandler.closeOverlay();
            net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler.reset();
        });
    }

    public static net.minecraft.client.option.KeyBinding KEY_OPEN_BACKPACK;
    public static net.minecraft.client.option.KeyBinding KEY_PLACE_BACKPACK;
    public static net.minecraft.client.option.KeyBinding KEY_OPEN_BELT;
    public static net.minecraft.client.option.KeyBinding KEY_BELT_CONFIG;
}
