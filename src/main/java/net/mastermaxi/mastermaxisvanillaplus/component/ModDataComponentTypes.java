package net.mastermaxi.mastermaxisvanillaplus.component;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.minecraft.component.ComponentType;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ModDataComponentTypes {
    public static final ComponentType<ContainerComponent> UPGRADES = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            MASTERmaxisVanillaPlus.id("upgrades"),
            ComponentType.<ContainerComponent>builder()
                    .codec(ContainerComponent.CODEC)
                    .packetCodec(ContainerComponent.PACKET_CODEC)
                    .cache()
                    .build()
    );

    public static final ComponentType<ContainerComponent> QUIVER = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            MASTERmaxisVanillaPlus.id("quiver"),
            ComponentType.<ContainerComponent>builder()
                    .codec(ContainerComponent.CODEC)
                    .packetCodec(ContainerComponent.PACKET_CODEC)
                    .cache()
                    .build()
    );

    public static final ComponentType<ContainerComponent> SAVED_HOTBAR = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            MASTERmaxisVanillaPlus.id("saved_hotbar"),
            ComponentType.<ContainerComponent>builder()
                    .codec(ContainerComponent.CODEC)
                    .packetCodec(ContainerComponent.PACKET_CODEC)
                    .cache()
                    .build()
    );

    public static final ComponentType<PotionBandolierState> POTION_BANDOLIER_STATE = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            MASTERmaxisVanillaPlus.id("potion_bandolier_state"),
            ComponentType.<PotionBandolierState>builder()
                    .codec(PotionBandolierState.CODEC)
                    .packetCodec(PotionBandolierState.PACKET_CODEC)
                    .cache()
                    .build()
    );

    public static final ComponentType<BuildingSackState> BUILDING_SACK_STATE = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            MASTERmaxisVanillaPlus.id("building_sack_state"),
            ComponentType.<BuildingSackState>builder()
                    .codec(BuildingSackState.CODEC)
                    .packetCodec(BuildingSackState.PACKET_CODEC)
                    .cache()
                    .build()
    );

    public static void initialize() {
        MASTERmaxisVanillaPlus.LOGGER.info("Registering Data Component Types for " + MASTERmaxisVanillaPlus.MOD_ID);
    }
}
