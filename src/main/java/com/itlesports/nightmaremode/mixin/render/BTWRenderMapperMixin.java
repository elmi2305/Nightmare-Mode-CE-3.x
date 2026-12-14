package com.itlesports.nightmaremode.mixin.render;

import btw.client.render.BTWRenderMapper;
import com.itlesports.nightmaremode.block.tileEntities.*;
import com.itlesports.nightmaremode.entity.*;
import com.itlesports.nightmaremode.entity.creepers.*;
import com.itlesports.nightmaremode.entity.underworld.*;
import com.itlesports.nightmaremode.entity.variants.*;
import com.itlesports.nightmaremode.entity.outer.*;
import com.itlesports.nightmaremode.rendering.*;
import com.itlesports.nightmaremode.rendering.entities.*;
import com.itlesports.nightmaremode.rendering.entities.models.ModelAcidSquid;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BTWRenderMapper.class)
public class BTWRenderMapperMixin {
    @Inject(method = "initEntityRenderers", at = @At("TAIL"),remap = false)
    private static void doNightmareEntityRenderMapping(CallbackInfo ci){
        RenderManager.addEntityRenderer(EntityFireCreeper.class, new RenderCreeperVariant());
        RenderManager.addEntityRenderer(EntityShadowZombie.class, new RenderZombieVariant());
        RenderManager.addEntityRenderer(EntityKitStand.class, new RenderKitStand());
        RenderManager.addEntityRenderer(EntityVoidShade.class, new RenderVoidShade());
        RenderManager.addEntityRenderer(EntityBloodZombie.class, new RenderZombieVariant());
        RenderManager.addEntityRenderer(EntityNightmareGolem.class, new RenderNightmareGolem());
        RenderManager.addEntityRenderer(EntityObsidianCreeper.class, new RenderCreeperVariant());
        RenderManager.addEntityRenderer(EntityNitroCreeper.class, new RenderCreeperVariant());
        RenderManager.addEntityRenderer(EntityDungCreeper.class, new RenderCreeperVariant());
        RenderManager.addEntityRenderer(EntityLightningCreeper.class, new RenderCreeperVariant());
        RenderManager.addEntityRenderer(EntityVoidCreeper.class, new RenderCreeperVariant());
        RenderManager.addEntityRenderer(EntityGelCreeper.class, new RenderCreeperVariant());
        RenderManager.addEntityRenderer(EntityGlitchCreeper.class, new RenderCreeperVariant());

        RenderManager.addEntityRenderer(EntityFauxVillager.class, new RenderFauxVillager());
        RenderManager.addEntityRenderer(EntityZombieImposter.class, new RenderZombieVariant());
        RenderManager.addEntityRenderer(EntityBloodMoonSkeleton.class, new RenderSkeleton());
        RenderManager.addEntityRenderer(EntitySkeletonDrowned.class, new RenderCustomSkeleton());
        RenderManager.addEntityRenderer(EntitySkeletonMelted.class, new RenderCustomSkeleton());
        RenderManager.addEntityRenderer(EntityGiantSquid.class, new RenderGiantSquid());
        RenderManager.addEntityRenderer(EntityObsidianFish.class, new RenderObsidianFish());
        RenderManager.addEntityRenderer(EntityMushWorm.class, new RenderMushWorm());
        RenderManager.addEntityRenderer(EntityPhantomZombie.class, new RenderPhantom());
        RenderManager.addEntityRenderer(EntityCreeperGhast.class, new RenderGhast());
        RenderManager.addEntityRenderer(FlowerZombie.class, new RenderZombieVariant());
        RenderManager.addEntityRenderer(FlowerCreeper.class, new RenderCreeperVariant());
        RenderManager.addEntityRenderer(FlowerSkeleton.class, new RenderCustomSkeleton());
        RenderManager.addEntityRenderer(EntityMagicArrow.class, new RenderCustomArrow());
        RenderManager.addEntityRenderer(EntitySporeArrow.class, new RenderCustomArrow());
        RenderManager.addEntityRenderer(EntityBlackHole.class, new RenderBlackHole());
        RenderManager.addEntityRenderer(EntityBloodAltar.class, new RenderBloodAltar());
        RenderManager.addEntityRenderer(EntityRitualPortal.class, new RenderRitualPortalEntity());
//        RenderManager.addEntityRenderer(EntityRainSpider.class, new RenderSpider());
        RenderManager.addEntityRenderer(EntityRift.class, new RenderUnderworldPortal());
        RenderManager.addEntityRenderer(EntityHoneySlime.class, new RenderSlimeVariant(new ModelSlime(16), new ModelSlime(0), 0.25f));
        RenderManager.addEntityRenderer(EntityVoidSlime.class, new RenderSlimeVariant(new ModelSlime(16), new ModelSlime(0), 0.25f));
        RenderManager.addEntityRenderer(EntityVoidSquid.class, new VoidSquidRender());
        RenderManager.addEntityRenderer(EntityAwakenedWither.class, new RenderWither());
        RenderManager.addEntityRenderer(EntityWalker.class, new RenderWalker());
        RenderManager.addEntityRenderer(EntityNetherFish.class, new RenderSilverfish());
        RenderManager.addEntityRenderer(EntityEnderSkeleton.class, new RenderSkeleton());
        RenderManager.addEntityRenderer(EntityEnderScuttler.class, new RenderEnderScuttler());
        RenderManager.addEntityRenderer(EntityWitherSkeletonOuter.class, new RenderSkeleton());
        RenderManager.addEntityRenderer(EntityInfernoSkeleton.class, new RenderSkeleton());
        RenderManager.addEntityRenderer(EntityIceSkeletonOuter.class, new RenderSkeleton());
        RenderManager.addEntityRenderer(EntityHellfireBlaze.class, new RenderBlaze());
        RenderManager.addEntityRenderer(EntityCinderBlaze.class, new RenderBlaze());
        RenderManager.addEntityRenderer(EntityMummyZombie.class, new RenderOuterZombie());
        RenderManager.addEntityRenderer(EntityIceZombie.class, new RenderOuterZombie());
        RenderManager.addEntityRenderer(EntityCinderSkeleton.class, new RenderSkeleton());
        RenderManager.addEntityRenderer(EntityFrostWalkerZombie.class, new RenderOuterZombie());
        RenderManager.addEntityRenderer(EntityIceGolem.class, new RenderIceGolem());
        RenderManager.addEntityRenderer(EntityAngelSquid.class, new RenderOuterSquid());
        RenderManager.addEntityRenderer(EntityAcidSquid.class, new RenderOuterSquid(new ModelAcidSquid()));
        RenderManager.addEntityRenderer(EntityAngelGhast.class, new RenderOuterGhast());
        RenderManager.addEntityRenderer(EntityAcidGhast.class, new RenderOuterGhast());
        RenderManager.addEntityRenderer(EntityAngelDragon.class, new RenderAngelDragon());
        RenderManager.addEntityRenderer(EntityAcidProjectile.class, new RenderSnowball(Item.snowball));



        TileEntityRenderer.instance.addSpecialRendererForClass(HellforgeTileEntity.class, new HellforgeRenderer());
        TileEntityRenderer.instance.addSpecialRendererForClass(com.itlesports.nightmaremode.block.tileEntities.TungstenForgeTileEntity.class, new HellforgeRenderer());
        TileEntityRenderer.instance.addSpecialRendererForClass(CustomBasketTileEntity.class, new CustomBasketRenderer());
        TileEntityRenderer.instance.addSpecialRendererForClass(TileEntityDisenchantmentTable.class, new RenderDisenchantmentTable());
        TileEntityRenderer.instance.addSpecialRendererForClass(TileEntityBloodBone.class, new TileEntityBloodBoneRenderer());
        TileEntityRenderer.instance.addSpecialRendererForClass(TileEntityPortalCore.class, new TileEntityPortalCoreRenderer());
        TileEntityRenderer.instance.addSpecialRendererForClass(CrystalTorchTileEntity.class, new CrystalTorchRenderer());

    }
}
