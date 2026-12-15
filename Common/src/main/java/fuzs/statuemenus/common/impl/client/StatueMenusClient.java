package fuzs.statuemenus.common.impl.client;

import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.api.client.core.v1.context.BuiltInClientContentContext;
import fuzs.puzzleslib.common.api.core.v1.ModLoaderEnvironment;
import fuzs.statuemenus.common.api.v1.client.gui.screens.*;
import fuzs.statuemenus.common.api.v1.network.client.data.DataSyncHandler;
import fuzs.statuemenus.common.api.v1.world.inventory.StatueHolder;
import fuzs.statuemenus.common.api.v1.world.inventory.StatueMenu;
import fuzs.statuemenus.common.api.v1.world.inventory.data.PosePartMutator;
import fuzs.statuemenus.common.api.v1.world.inventory.data.StatueScreenType;
import fuzs.statuemenus.common.api.v1.world.inventory.data.StatueStyleOption;
import fuzs.statuemenus.common.impl.StatueMenus;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/**
 * Some lambdas / method references in this class are problematic for javac and / or Mercury. They need to be kept as
 * they are.
 */
public class StatueMenusClient implements ClientModConstructor {

    @SuppressWarnings("Convert2Lambda")
    @Override
    public void onClientSetup() {
        StatueScreenFactory.register(StatueScreenType.EQUIPMENT, StatueEquipmentScreen::new);
        StatueScreenFactory.register(StatueScreenType.ROTATIONS, new StatueScreenFactory<AbstractStatueScreen>() {
            @Override
            public AbstractStatueScreen create(StatueHolder holder, Inventory inventory, Component component, DataSyncHandler dataSyncHandler) {
                return new StatueRotationsScreen(holder, inventory, component, dataSyncHandler) {
                    @Override
                    protected boolean isPosePartMutatorActive(PosePartMutator posePartMutator, LivingEntity livingEntity) {
                        if (posePartMutator == PosePartMutator.LEFT_ARM
                                || posePartMutator == PosePartMutator.RIGHT_ARM) {
                            return !(livingEntity instanceof ArmorStand armorStand) || armorStand.showArms();
                        } else {
                            return super.isPosePartMutatorActive(posePartMutator, livingEntity);
                        }
                    }
                };
            }
        });
        StatueScreenFactory.register(StatueScreenType.STYLE, new StatueScreenFactory<AbstractStatueScreen>() {
            @Override
            public AbstractStatueScreen create(StatueHolder holder, Inventory inventory, Component component, DataSyncHandler dataSyncHandler) {
                return new StatueStyleScreen<ArmorStand>(holder, inventory, component, dataSyncHandler) {
                    @Override
                    protected List<StatueStyleOption<? super ArmorStand>> getStyleOptions() {
                        return StatueStyleOption.TYPES;
                    }

                    @Override
                    public StatueScreenType getScreenType() {
                        return StatueScreenType.STYLE;
                    }
                };
            }
        });
        StatueScreenFactory.register(StatueScreenType.POSES, StatuePosesScreen::new);
        StatueScreenFactory.register(StatueScreenType.POSITION, StatuePositionScreen::new);
    }

    @Override
    public void onRegisterBuiltInClientContent(BuiltInClientContentContext context) {
        if (!ModLoaderEnvironment.INSTANCE.isDevelopmentEnvironment(StatueMenus.MOD_ID)) {
            return;
        }

        context.register(ClientRegistries.MENU_SCREEN,
                StatueMenus.ARMOR_STAND_KEY.identifier().getPath(),
                (MenuScreens.ScreenConstructor<StatueMenu, AbstractStatueScreen>) StatueScreenFactory::createLastScreenType);
    }
}
