package com.autobuilder.config;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "autobuilder", bus = Mod.EventBusSubscriber.Bus.MOD)
public class AutoBuilderConfig {

    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ForgeConfigSpec COMMON_SPEC;

    public static final Client CLIENT;
    public static final Common COMMON;

    static {
        var clientPair = new ForgeConfigSpec.Builder().configure(Client::new);
        CLIENT_SPEC = clientPair.getRight();
        CLIENT = clientPair.getLeft();

        var commonPair = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON_SPEC = commonPair.getRight();
        COMMON = commonPair.getLeft();
    }

    public static class Client {
        public final ForgeConfigSpec.BooleanValue enableGhostPreview;
        public final ForgeConfigSpec.IntValue defaultBuildSpeed;
        public final ForgeConfigSpec.BooleanValue enableScaffolding;
        public final ForgeConfigSpec.ConfigValue<String> openGuiKey;

        public Client(ForgeConfigSpec.Builder builder) {
            builder.comment("Client-side configuration for AutoBuilder");

            enableGhostPreview = builder
                .comment("Show ghost preview of structures before building")
                .define("enableGhostPreview", true);

            defaultBuildSpeed = builder
                .comment("Default build speed (1-4, where 1=Instant, 2=Fast, 3=Normal, 4=Slow)")
                .defineInRange("defaultBuildSpeed", 3, 1, 4);

            enableScaffolding = builder
                .comment("Automatically place scaffolding for unreachable blocks")
                .define("enableScaffolding", true);

            openGuiKey = builder
                .comment("Key binding to open the AutoBuilder GUI")
                .define("openGuiKey", "key.autobuilder.open_gui");
        }
    }

    public static class Common {
        public final ForgeConfigSpec.BooleanValue enableMod;
        public final ForgeConfigSpec.IntValue maxBuildDimension;
        public final ForgeConfigSpec.BooleanValue requireSurvivalMode;

        public Common(ForgeConfigSpec.Builder builder) {
            builder.comment("Common configuration for AutoBuilder");

            enableMod = builder
                .comment("Enable the AutoBuilder mod")
                .define("enableMod", true);

            maxBuildDimension = builder
                .comment("Maximum allowed build dimension (blocks)")
                .defineInRange("maxBuildDimension", 256, 1, 512);

            requireSurvivalMode = builder
                .comment("Require survival mode for building")
                .define("requireSurvivalMode", false);
        }
    }
}
