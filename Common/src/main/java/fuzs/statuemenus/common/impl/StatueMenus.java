package fuzs.statuemenus.common.impl;

import fuzs.puzzleslib.common.api.core.v1.ModConstructor;
import fuzs.puzzleslib.common.api.core.v1.ModLoaderEnvironment;
import fuzs.puzzleslib.common.api.core.v1.context.PayloadTypesContext;
import fuzs.puzzleslib.common.api.event.v1.core.EventResultHolder;
import fuzs.puzzleslib.common.api.event.v1.entity.player.PlayerInteractEvents;
import fuzs.puzzleslib.common.api.init.v4.registrar.RegistryManager;
import fuzs.statuemenus.common.api.v1.helper.ArmorStandInteractHelper;
import fuzs.statuemenus.common.api.v1.world.entity.decoration.ArmorStandStatue;
import fuzs.statuemenus.common.api.v1.world.inventory.StatueMenu;
import fuzs.statuemenus.common.api.v1.world.inventory.data.StatueStyleOption;
import fuzs.statuemenus.common.impl.network.client.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypeIds;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StatueMenus implements ModConstructor {
    public static final String MOD_ID = "statuemenus";
    public static final String MOD_NAME = "Statue Menus";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    public static final ResourceKey<MenuType<?>> ARMOR_STAND_KEY = ResourceKey.create(Registries.MENU,
            id("armor_stand"));

    @Override
    public void onConstructMod() {
        setupDevelopmentEnvironment();
    }

    @SuppressWarnings("unchecked")
    private static void setupDevelopmentEnvironment() {
        if (!ModLoaderEnvironment.INSTANCE.isDevelopmentEnvironment(MOD_ID)) {
            return;
        }

        RegistryManager registry = RegistryManager.from(MOD_ID);
        Object[] holder = new Object[1];
        holder[0] = registry.registerMenuType(ARMOR_STAND_KEY.identifier().getPath(),
                (int containerId, Inventory inventory, StatueMenu.Data data) -> {
                    return new <ArmorStand>StatueMenu(((Holder.Reference<MenuType<StatueMenu>>) holder[0]).value(),
                            containerId,
                            inventory,
                            data,
                            (ArmorStand armorStand) -> {
                                return (ArmorStandStatue) () -> armorStand;
                            });
                },
                StatueMenu.Data.STREAM_CODEC);
        PlayerInteractEvents.USE_ENTITY.register(onUseEntityAt((Holder.Reference<MenuType<?>>) holder[0]));
    }

    private static PlayerInteractEvents.UseEntity onUseEntityAt(Holder<MenuType<?>> menuType) {
        return (Player player, Level level, InteractionHand interactionHand, Entity entity, Vec3 hitVector) -> {
            if (entity.is(EntityTypeIds.ARMOR_STAND) && entity instanceof ArmorStand armorStand) {
                if (player.isShiftKeyDown() && player.getItemInHand(interactionHand).is(Items.DEBUG_STICK)) {
                    InteractionResult interactionResult = ArmorStandInteractHelper.openStatueMenu(player,
                            level,
                            armorStand,
                            menuType.value(),
                            (ArmorStandStatue) () -> armorStand);
                    if (interactionResult.consumesAction()) {
                        return EventResultHolder.interrupt(interactionResult);
                    }
                }
            }

            return EventResultHolder.pass();
        };
    }

    @Override
    public void onCommonSetup() {
        StatueStyleOption.bootstrap();
    }

    @Override
    public void onRegisterPayloadTypes(PayloadTypesContext context) {
        context.optional();
        context.playToServer(ServerboundStatueNameMessage.class, ServerboundStatueNameMessage.STREAM_CODEC);
        context.playToServer(ServerboundStatueStyleMessage.class, ServerboundStatueStyleMessage.STREAM_CODEC);
        context.playToServer(ServerboundStatuePositionMessage.class, ServerboundStatuePositionMessage.STREAM_CODEC);
        context.playToServer(ServerboundStatuePoseMessage.class, ServerboundStatuePoseMessage.STREAM_CODEC);
        context.playToServer(ServerboundStatuePropertyMessage.class, ServerboundStatuePropertyMessage.STREAM_CODEC);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
