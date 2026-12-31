package dev.clockwork;

import com.mojang.serialization.Codec;
import com.simibubi.create.api.stress.BlockStressValues;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Clockwork.ID)
public class Clockwork {
    public static final String ID = "clockwork";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHARGE =
            COMPONENTS.register("charge", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final DeferredBlock<WinderBlock> WINDER = BLOCKS.register("winder",
            () -> new WinderBlock(BlockBehaviour.Properties.of().strength(2f, 6f).noOcclusion()));

    public static final DeferredItem<SpringItem> SPRING = ITEMS.register("spring",
            () -> new SpringItem(new Item.Properties().stacksTo(1), 1000));
    public static final DeferredItem<SpringItem> BRASS_SPRING = ITEMS.register("brass_spring",
            () -> new SpringItem(new Item.Properties().stacksTo(1), 3000));
    public static final DeferredItem<JetpackItem> JETPACK = ITEMS.register("jetpack",
            () -> new JetpackItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<DrillItem> DRILL = ITEMS.register("drill",
            () -> new DrillItem(new Item.Properties()));
    public static final DeferredItem<BootsItem> BOOTS = ITEMS.register("spring_boots",
            () -> new BootsItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<MagnetItem> MAGNET = ITEMS.register("magnet",
            () -> new MagnetItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<SawAxeItem> SAW_AXE = ITEMS.register("saw_axe",
            () -> new SawAxeItem(new Item.Properties()));
    public static final DeferredItem<ScytheItem> SCYTHE = ITEMS.register("scythe",
            () -> new ScytheItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<HookItem> HOOK = ITEMS.register("hook",
            () -> new HookItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<GogglesItem> GOGGLES = ITEMS.register("goggles",
            () -> new GogglesItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<WrenchItem> WRENCH = ITEMS.register("repair_wrench",
            () -> new WrenchItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<WatchItem> WATCH = ITEMS.register("recall_watch",
            () -> new WatchItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<PowerCellItem> CELL = ITEMS.register("power_cell",
            () -> new PowerCellItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> HOME =
            COMPONENTS.register("home", () -> DataComponentType.<GlobalPos>builder()
                    .persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC).build());
    public static final DeferredItem<HammerItem> HAMMER = ITEMS.register("hammer",
            () -> new HammerItem(new Item.Properties()));
    public static final DeferredItem<ExcavatorItem> EXCAVATOR = ITEMS.register("excavator",
            () -> new ExcavatorItem(new Item.Properties()));
    public static final DeferredItem<BladeItem> BLADE = ITEMS.register("blade",
            () -> new BladeItem(new Item.Properties()));
    public static final DeferredItem<GadgetItem> UMBRELLA = ITEMS.register("umbrella",
            () -> new GadgetItem(new Item.Properties().stacksTo(1), GadgetItem.Kind.UMBRELLA));
    public static final DeferredItem<GadgetItem> BREATHER = ITEMS.register("breather",
            () -> new GadgetItem(new Item.Properties().stacksTo(1), GadgetItem.Kind.BREATHER));
    public static final DeferredItem<GadgetItem> EXTINGUISHER = ITEMS.register("extinguisher",
            () -> new GadgetItem(new Item.Properties().stacksTo(1), GadgetItem.Kind.EXTINGUISHER));
    public static final DeferredItem<GadgetItem> FEEDER = ITEMS.register("feeder",
            () -> new GadgetItem(new Item.Properties().stacksTo(1), GadgetItem.Kind.FEEDER));
    public static final DeferredItem<GadgetItem> ANKLET = ITEMS.register("anklet",
            () -> new GadgetItem(new Item.Properties().stacksTo(1), GadgetItem.Kind.ANKLET));
    public static final DeferredItem<GadgetItem> SCANNER = ITEMS.register("scanner",
            () -> new GadgetItem(new Item.Properties().stacksTo(1), GadgetItem.Kind.SCANNER));
    public static final DeferredItem<GadgetItem> BLOWER = ITEMS.register("blower",
            () -> new GadgetItem(new Item.Properties().stacksTo(1), GadgetItem.Kind.BLOWER));
    public static final DeferredItem<GadgetItem> LAUNCHER = ITEMS.register("launcher",
            () -> new GadgetItem(new Item.Properties().stacksTo(1), GadgetItem.Kind.LAUNCHER));
    public static final DeferredItem<GadgetItem> WATERING_CAN = ITEMS.register("watering_can",
            () -> new GadgetItem(new Item.Properties().stacksTo(1), GadgetItem.Kind.WATERING_CAN));
    public static final DeferredItem<ArmorItem> BRASS_HELMET = ITEMS.register("brass_helmet",
            () -> new ArmorItem(ModArmor.BRASS, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(22))));
    public static final DeferredItem<ArmorItem> BRASS_CHESTPLATE = ITEMS.register("brass_chestplate",
            () -> new ArmorItem(ModArmor.BRASS, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(22))));
    public static final DeferredItem<ArmorItem> BRASS_LEGGINGS = ITEMS.register("brass_leggings",
            () -> new ArmorItem(ModArmor.BRASS, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(22))));
    public static final DeferredItem<ArmorItem> BRASS_BOOTS = ITEMS.register("brass_boots",
            () -> new ArmorItem(ModArmor.BRASS, ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(22))));
    public static final DeferredItem<ArmorItem> CHRONO_HELMET = ITEMS.register("chrono_helmet",
            () -> new ArmorItem(ModArmor.CHRONO, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(22))));
    public static final DeferredItem<TapeItem> TAPE = ITEMS.register("punch_tape",
            () -> new TapeItem(new Item.Properties().stacksTo(16)));
    public static final DeferredBlock<EchoBlock> ECHO = BLOCKS.register("echo_machine",
            () -> new EchoBlock(BlockBehaviour.Properties.of().strength(2f, 6f).noOcclusion()));
    public static final DeferredItem<BlockItem> ECHO_ITEM = ITEMS.registerSimpleBlockItem(ECHO);
    public static final DeferredItem<Item> COG = ITEMS.registerSimpleItem("clockwork_cog");
    public static final DeferredItem<Item> MECHANISM = ITEMS.registerSimpleItem("clockwork_mechanism");

    public static final DeferredBlock<AccumulatorBlock> ACCUMULATOR = BLOCKS.register("accumulator",
            () -> new AccumulatorBlock(BlockBehaviour.Properties.of().strength(2f, 6f).noOcclusion()));
    public static final DeferredItem<BlockItem> ACCUMULATOR_ITEM = ITEMS.registerSimpleBlockItem(ACCUMULATOR);
    public static final DeferredItem<BlockItem> WINDER_ITEM = ITEMS.registerSimpleBlockItem(WINDER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WinderBlockEntity>> WINDER_BE =
            BLOCK_ENTITIES.register("winder",
                    () -> BlockEntityType.Builder.of(WinderBlockEntity::new, WINDER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AccumulatorBlockEntity>> ACCUMULATOR_BE =
            BLOCK_ENTITIES.register("accumulator",
                    () -> BlockEntityType.Builder.of(AccumulatorBlockEntity::new, ACCUMULATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EchoBlockEntity>> ECHO_BE =
            BLOCK_ENTITIES.register("echo_machine",
                    () -> BlockEntityType.Builder.of(EchoBlockEntity::new, ECHO.get()).build(null));

    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.clockwork"))
                .icon(() -> new ItemStack(JETPACK.get()))
                .displayItems((params, out) -> {
                    out.accept(WINDER_ITEM.get());
                    out.accept(ACCUMULATOR_ITEM.get());
                    out.accept(COG.get());
                    out.accept(MECHANISM.get());
                    for (var item : List.of(ECHO_ITEM, CHRONO_HELMET, TAPE, BRASS_HELMET, BRASS_CHESTPLATE,
                            BRASS_LEGGINGS, BRASS_BOOTS)) out.accept(item.get());
                    for (var item : List.of(SPRING, BRASS_SPRING, CELL, JETPACK, DRILL, SAW_AXE, SCYTHE, HOOK,
                            GOGGLES, BOOTS, MAGNET, WRENCH, WATCH,
                            HAMMER, EXCAVATOR, BLADE, UMBRELLA, BREATHER, EXTINGUISHER, FEEDER, ANKLET, SCANNER, BLOWER, LAUNCHER, WATERING_CAN)) {
                        out.accept(item.get());
                        ItemStack full = new ItemStack(item.get());
                        Charged.set(full, ((Charged) item.get()).capacity());
                        out.accept(full);
                    }
                }).build());
    }

    public Clockwork(IEventBus bus) {
        TABS.register(bus);
        ModArmor.MATERIALS.register(bus);
        NeoForge.EVENT_BUS.addListener(EchoRecorder::onBreak);
        NeoForge.EVENT_BUS.addListener(EchoRecorder::onPlace);
        NeoForge.EVENT_BUS.addListener(EchoRecorder::onUse);
        NeoForge.EVENT_BUS.addListener(EchoRecorder::onTouchGhost);
        bus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1")
                .playToServer(ThrustPayload.TYPE, ThrustPayload.CODEC, ThrustPayload::handle));
        NeoForge.EVENT_BUS.addListener(Clockwork::onFall);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        COMPONENTS.register(bus);
        bus.addListener(this::setup);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BlockStressValues.IMPACTS.register(WINDER.get(), () -> 4.0);
            BlockStressValues.IMPACTS.register(ACCUMULATOR.get(), () -> 8.0);
            BlockStressValues.IMPACTS.register(ECHO.get(), () -> 16.0);
        });
    }

    private static void onFall(LivingFallEvent event) {
        ItemStack boots = event.getEntity().getItemBySlot(EquipmentSlot.FEET);
        if (!(boots.getItem() instanceof BootsItem) || Charged.get(boots) == 0 || event.getDistance() <= 3) return;
        if (!event.getEntity().level().isClientSide) Charged.set(boots, Charged.get(boots) - 10);
        event.setCanceled(true);
    }
}
