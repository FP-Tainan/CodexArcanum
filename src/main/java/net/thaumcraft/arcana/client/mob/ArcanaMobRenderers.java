package net.thaumcraft.arcana.client.mob;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.mob.ManaCreeperEntity;
import net.thaumcraft.arcana.mob.ManaElementalEntity;
import net.thaumcraft.arcana.mob.DarkMageEntity;
import net.thaumcraft.arcana.mob.HellCowEntity;
import net.thaumcraft.arcana.mob.LightMageEntity;
import net.thaumcraft.arcana.mob.MageVillagerEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.witch.WitchModel;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.thaumcraft.client.ClientRegistries;

/**
 * Os desenhistas dos bichos do Ars Magica. A maioria usa o bípede do jogo com a pele do original: a Dríade e o
 * Elemental de Fogo o bípede de 64 por 32, os Elementais de Terra e de Água o zumbi de 64 por 64, de braços
 * esticados para a frente. O Creeper de Mana é o creeper do jogo com a pele azul.
 */
public final class ArcanaMobRenderers {
    public static final ModelLayerLocation BÍPEDE = new ModelLayerLocation(Thaumcraft.id("arcana_biped"), "main");
    public static final ModelLayerLocation ZUMBI = new ModelLayerLocation(Thaumcraft.id("arcana_zombie"), "main");
    public static final ModelLayerLocation MANA_ELEMENTAL = new ModelLayerLocation(Thaumcraft.id("mana_elemental"), "main");
    public static final ModelLayerLocation HELL_COW = new ModelLayerLocation(Thaumcraft.id("hell_cow"), "main");
    public static final ModelLayerLocation EARTH_GUARDIAN = new ModelLayerLocation(Thaumcraft.id("earth_guardian"), "main");
    public static final ModelLayerLocation WATER_GUARDIAN = new ModelLayerLocation(Thaumcraft.id("water_guardian"), "main");
    public static final ModelLayerLocation NATURE_GUARDIAN = new ModelLayerLocation(Thaumcraft.id("nature_guardian"), "main");
    public static final ModelLayerLocation WINTER_GUARDIAN = new ModelLayerLocation(Thaumcraft.id("winter_guardian"), "main");
    public static final ModelLayerLocation LIGHTNING_GUARDIAN = new ModelLayerLocation(Thaumcraft.id("lightning_guardian"), "main");
    public static final ModelLayerLocation FIRE_GUARDIAN = new ModelLayerLocation(Thaumcraft.id("fire_guardian"), "main");
    public static final ModelLayerLocation AIR_GUARDIAN = new ModelLayerLocation(Thaumcraft.id("air_guardian"), "main");
    public static final ModelLayerLocation ARCANE_GUARDIAN = new ModelLayerLocation(Thaumcraft.id("arcane_guardian"), "main");
    public static final ModelLayerLocation LIFE_GUARDIAN = new ModelLayerLocation(Thaumcraft.id("life_guardian"), "main");
    public static final ModelLayerLocation ENDER_GUARDIAN = new ModelLayerLocation(Thaumcraft.id("ender_guardian"), "main");

    private ArcanaMobRenderers() {
    }

    private static Identifier pele(String nome) {
        return Thaumcraft.id("textures/entity/" + nome + ".png");
    }

    public static void init() {
        ModelLayerRegistry.registerModelLayer(BÍPEDE,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0f), 64, 32));
        ModelLayerRegistry.registerModelLayer(ZUMBI,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0f), 64, 64));
        ModelLayerRegistry.registerModelLayer(MANA_ELEMENTAL, ManaElementalModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(DarklingRenderer.LAYER, DarklingModel::createBodyLayer);

        ClientRegistries.entity(ArcanaEntities.DRYAD, c -> new Bípede<>(c, BÍPEDE, pele("dryad"), false, false));
        ClientRegistries.entity(ArcanaEntities.FIRE_ELEMENTAL, c -> new Bípede<>(c, BÍPEDE, pele("fire_elemental"), false, true));
        ClientRegistries.entity(ArcanaEntities.EARTH_ELEMENTAL, c -> new Bípede<>(c, ZUMBI, pele("earth_elemental"), true, false));
        ClientRegistries.entity(ArcanaEntities.WATER_ELEMENTAL, c -> new Bípede<>(c, ZUMBI, pele("water_elemental"), true, false));
        ClientRegistries.entity(ArcanaEntities.DARKLING, DarklingRenderer::new);
        ClientRegistries.entity(ArcanaEntities.MANA_ELEMENTAL, ManaElementalRenderer::new);
        ClientRegistries.<Creeper>entity(ArcanaEntities.MANA_CREEPER, ManaCreeperRenderer::new);
        ClientRegistries.entity(ArcanaEntities.MANA_VORTEX, ManaVortexRenderer::new);

        // fatia 18
        ModelLayerRegistry.registerModelLayer(HecateRenderer.LAYER, HecateModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(BattleChickenRenderer.LAYER, BattleChickenModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(HELL_COW, HellCowModel::createBodyLayer);
        ClientRegistries.entity(ArcanaEntities.LIGHT_MAGE, c -> new Mago<>(c, "light_mage", LightMageEntity::pele));
        ClientRegistries.entity(ArcanaEntities.DARK_MAGE, c -> new Mago<>(c, "dark_mage", DarkMageEntity::pele));
        ClientRegistries.entity(ArcanaEntities.HECATE, HecateRenderer::new);
        ClientRegistries.entity(ArcanaEntities.BATTLE_CHICKEN, BattleChickenRenderer::new);
        ClientRegistries.entity(ArcanaEntities.HELL_COW, HellCowRenderer::new);
        ClientRegistries.entity(ArcanaEntities.MAGE_VILLAGER, MageVillagerRenderer::new);

        // fatia 19: os Guardiões da Terra e da Água, a pedra, a onda de choque e as relíquias vestidas
        ModelLayerRegistry.registerModelLayer(EARTH_GUARDIAN, net.thaumcraft.arcana.client.boss.EarthGuardianModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(WATER_GUARDIAN, net.thaumcraft.arcana.client.boss.WaterGuardianModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(net.thaumcraft.arcana.client.boss.RelicArmorRenderers.EARTH,
                net.thaumcraft.arcana.client.boss.RelicArmorRenderers::earthLayer);
        ModelLayerRegistry.registerModelLayer(net.thaumcraft.arcana.client.boss.RelicArmorRenderers.WATER,
                net.thaumcraft.arcana.client.boss.RelicArmorRenderers::waterLayer);
        ClientRegistries.entity(ArcanaEntities.EARTH_GUARDIAN, c -> new net.thaumcraft.arcana.client.boss.GuardianRenderer<>(c,
                new net.thaumcraft.arcana.client.boss.EarthGuardianModel(c.bakeLayer(EARTH_GUARDIAN)), pele("earth_guardian"), 1.5f));
        ClientRegistries.entity(ArcanaEntities.WATER_GUARDIAN, c -> new net.thaumcraft.arcana.client.boss.GuardianRenderer<>(c,
                new net.thaumcraft.arcana.client.boss.WaterGuardianModel(c.bakeLayer(WATER_GUARDIAN)), pele("water_guardian"), 1.0f));
        ClientRegistries.entity(ArcanaEntities.THROWN_ROCK, net.thaumcraft.arcana.client.boss.ThrownRockRenderer::new);
        ClientRegistries.entity(ArcanaEntities.SHOCKWAVE, net.minecraft.client.renderer.entity.NoopRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(net.thaumcraft.arcana.client.boss.RelicArmorRenderers.Renderer::earth,
                net.thaumcraft.arcana.ArcanaItems.EARTH_GUARDIAN_ARMOR);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(net.thaumcraft.arcana.client.boss.RelicArmorRenderers.Renderer::water,
                net.thaumcraft.arcana.ArcanaItems.WATER_GUARDIAN_ORBS);

        // fatia 20: os Guardiões da Natureza, do Inverno e do Raio, a foice e o braço no ar
        ModelLayerRegistry.registerModelLayer(NATURE_GUARDIAN, net.thaumcraft.arcana.client.boss.NatureGuardianModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(WINTER_GUARDIAN, net.thaumcraft.arcana.client.boss.WinterGuardianModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(LIGHTNING_GUARDIAN, net.thaumcraft.arcana.client.boss.LightningGuardianModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(net.thaumcraft.arcana.client.boss.ThrownRelicRenderer.SICKLE,
                net.thaumcraft.arcana.client.boss.ThrownRelicRenderer::sickleLayer);
        ModelLayerRegistry.registerModelLayer(net.thaumcraft.arcana.client.boss.ThrownRelicRenderer.ARM,
                net.thaumcraft.arcana.client.boss.ThrownRelicRenderer::armLayer);
        ClientRegistries.entity(ArcanaEntities.NATURE_GUARDIAN, c -> new net.thaumcraft.arcana.client.boss.GuardianRenderer<>(c,
                new net.thaumcraft.arcana.client.boss.NatureGuardianModel(c.bakeLayer(NATURE_GUARDIAN)), pele("nature_guardian"), 1.0f));
        ClientRegistries.entity(ArcanaEntities.WINTER_GUARDIAN, c -> new net.thaumcraft.arcana.client.boss.GuardianRenderer<>(c,
                new net.thaumcraft.arcana.client.boss.WinterGuardianModel(c.bakeLayer(WINTER_GUARDIAN)), pele("winter_guardian"), 1.0f));
        ClientRegistries.entity(ArcanaEntities.LIGHTNING_GUARDIAN, c -> new net.thaumcraft.arcana.client.boss.LightningGuardianRenderer(c, LIGHTNING_GUARDIAN));
        ClientRegistries.entity(ArcanaEntities.THROWN_SICKLE, net.thaumcraft.arcana.client.boss.ThrownRelicRenderer::new);
        ClientRegistries.entity(ArcanaEntities.WINTER_ARM, net.thaumcraft.arcana.client.boss.ThrownRelicRenderer::new);

        // fatia 21: os Guardiões do Fogo, do Ar e do Arcano, o redemoinho, o Trenó e as Orelhas vestidas
        ModelLayerRegistry.registerModelLayer(FIRE_GUARDIAN, net.thaumcraft.arcana.client.boss.FireGuardianModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AIR_GUARDIAN, net.thaumcraft.arcana.client.boss.AirGuardianModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ARCANE_GUARDIAN, net.thaumcraft.arcana.client.boss.ArcaneGuardianModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(net.thaumcraft.arcana.client.boss.AirSledRenderer.LAYER,
                net.thaumcraft.arcana.client.boss.AirSledRenderer::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(net.thaumcraft.arcana.client.boss.RelicArmorRenderers.FIRE,
                net.thaumcraft.arcana.client.boss.RelicArmorRenderers::fireLayer);
        ClientRegistries.entity(ArcanaEntities.FIRE_GUARDIAN, c -> new net.thaumcraft.arcana.client.boss.GuardianRenderer<>(c,
                new net.thaumcraft.arcana.client.boss.FireGuardianModel(c.bakeLayer(FIRE_GUARDIAN)), pele("fire_guardian"), 1.0f));
        ClientRegistries.entity(ArcanaEntities.AIR_GUARDIAN, c -> new net.thaumcraft.arcana.client.boss.GuardianRenderer<>(c,
                new net.thaumcraft.arcana.client.boss.AirGuardianModel(c.bakeLayer(AIR_GUARDIAN)), pele("air_guardian"), 1.0f));
        ClientRegistries.entity(ArcanaEntities.ARCANE_GUARDIAN, c -> new net.thaumcraft.arcana.client.boss.GuardianRenderer<>(c,
                new net.thaumcraft.arcana.client.boss.ArcaneGuardianModel(c.bakeLayer(ARCANE_GUARDIAN)), pele("arcane_guardian"), 1.0f));
        ClientRegistries.entity(ArcanaEntities.WHIRLWIND, net.minecraft.client.renderer.entity.NoopRenderer::new);
        ClientRegistries.entity(ArcanaEntities.AIR_SLED, net.thaumcraft.arcana.client.boss.AirSledRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(net.thaumcraft.arcana.client.boss.RelicArmorRenderers.Renderer::fire,
                net.thaumcraft.arcana.ArcanaItems.FIRE_GUARDIAN_EARS);

        // fatia 22: os Guardiões da Vida e do Fim, e a câmera de quem vira o mundo com as Botas do Fim
        ModelLayerRegistry.registerModelLayer(LIFE_GUARDIAN, net.thaumcraft.arcana.client.boss.LifeGuardianModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ENDER_GUARDIAN, net.thaumcraft.arcana.client.boss.EnderGuardianModel::createBodyLayer);
        ClientRegistries.entity(ArcanaEntities.LIFE_GUARDIAN, c -> new net.thaumcraft.arcana.client.boss.GuardianRenderer<>(c,
                new net.thaumcraft.arcana.client.boss.LifeGuardianModel(c.bakeLayer(LIFE_GUARDIAN)), pele("life_guardian"), 1.0f));
        ClientRegistries.entity(ArcanaEntities.ENDER_GUARDIAN, c -> new net.thaumcraft.arcana.client.boss.GuardianRenderer<>(c,
                new net.thaumcraft.arcana.client.boss.EnderGuardianModel(c.bakeLayer(ENDER_GUARDIAN)), pele("ender_guardian"), 1.0f));
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            // a gravidade virada chega do servidor; os olhos descem quando ela chega
            var eu = minecraft.player;
            if (eu == null) return;
            boolean virado = net.thaumcraft.arcana.boss.GuardianRelics.flipped(eu);
            if (virado != eraVirado) {
                eraVirado = virado;
                eu.refreshDimensions();
            }
        });
    }

    private static boolean eraVirado;

    /** O bípede do 1.7.10, com os braços de zumbi quando é o {@code ModelZombie}. */
    public static class Modelo extends HumanoidModel<HumanoidRenderState> {
        private final boolean zumbi;

        public Modelo(ModelPart raiz, boolean zumbi) {
            super(raiz);
            this.zumbi = zumbi;
        }

        @Override
        public void setupAnim(HumanoidRenderState estado) {
            super.setupAnim(estado);
            if (!this.zumbi) return;
            // o setRotationAngles do ModelZombie: os dois braços retos para a frente, balançando no golpe
            float golpe = estado.swingAnimation;
            float f6 = Mth.sin(golpe * Mth.PI);
            float f7 = Mth.sin((1.0f - (1.0f - golpe) * (1.0f - golpe)) * Mth.PI);
            this.rightArm.zRot = 0.0f;
            this.leftArm.zRot = 0.0f;
            this.rightArm.yRot = -(0.1f - f6 * 0.6f);
            this.leftArm.yRot = 0.1f - f6 * 0.6f;
            this.rightArm.xRot = -Mth.HALF_PI - (f6 * 1.2f - f7 * 0.4f);
            this.leftArm.xRot = -Mth.HALF_PI - (f6 * 1.2f - f7 * 0.4f);
            AnimationUtils.bobArms(this.rightArm, this.leftArm, estado.ageInTicks);
        }
    }

    /** O {@code RenderBiped} com uma pele só; o de fogo brilha sempre. */
    public static class Bípede<T extends Mob> extends HumanoidMobRenderer<T, HumanoidRenderState, Modelo> {
        private final Identifier pele;
        private final boolean brilha;

        public Bípede(EntityRendererProvider.Context context, ModelLayerLocation camada, Identifier pele, boolean zumbi,
                      boolean brilha) {
            super(context, new Modelo(context.bakeLayer(camada), zumbi), 0.5f);
            this.pele = pele;
            this.brilha = brilha;
        }

        @Override
        public HumanoidRenderState createRenderState() {
            return new HumanoidRenderState();
        }

        @Override
        public Identifier getTextureLocation(HumanoidRenderState estado) {
            return this.pele;
        }

        @Override
        protected int getBlockLightLevel(T bicho, BlockPos onde) {
            return this.brilha ? 15 : super.getBlockLightLevel(bicho, onde);
        }
    }

    /** O {@code RenderManaElemental}. */
    public static class ManaElementalRenderer extends MobRenderer<ManaElementalEntity, LivingEntityRenderState, ManaElementalModel> {
        private static final Identifier PELE = pele("mana_elemental");

        public ManaElementalRenderer(EntityRendererProvider.Context context) {
            super(context, new ManaElementalModel(context.bakeLayer(MANA_ELEMENTAL)), 0.5f);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState estado) {
            return PELE;
        }
    }

    /** O {@code RenderManaCreeper}: o creeper do jogo, de pele azul, que incha no pavio curto dele. */
    public static class ManaCreeperRenderer extends CreeperRenderer {
        private static final Identifier PELE = pele("mana_creeper");

        public ManaCreeperRenderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public void extractRenderState(Creeper bicho, CreeperRenderState estado, float parcial) {
            super.extractRenderState(bicho, estado, parcial);
            if (bicho instanceof ManaCreeperEntity mana) estado.swelling = mana.inchaço();
        }

        @Override
        public Identifier getTextureLocation(CreeperRenderState estado) {
            return PELE;
        }
    }

    /**
     * O {@code RenderLightMage} e o {@code RenderDarkMage}: o bípede de 64 por 32, com uma das peles do original
     * pelo número que o mago sorteou ao nascer, e o tomo de afinidade na mão.
     */
    public static class Mago<T extends Mob> extends HumanoidMobRenderer<T, Mago.State, HumanoidModel<Mago.State>> {
        public static class State extends HumanoidRenderState {
            int pele = 1;
        }

        private final String nome;
        private final java.util.function.ToIntFunction<T> pele;

        public Mago(EntityRendererProvider.Context context, String nome, java.util.function.ToIntFunction<T> pele) {
            super(context, new HumanoidModel<>(context.bakeLayer(BÍPEDE)), 0.5f);
            this.nome = nome;
            this.pele = pele;
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(T bicho, State estado, float parcial) {
            super.extractRenderState(bicho, estado, parcial);
            estado.pele = this.pele.applyAsInt(bicho);
        }

        @Override
        public Identifier getTextureLocation(State estado) {
            return pele(this.nome + "/" + this.nome + "_" + estado.pele);
        }
    }

    /** O {@code RenderHellCow}: o bípede com o modelo da vaca. */
    public static class HellCowRenderer extends MobRenderer<HellCowEntity, LivingEntityRenderState, HellCowModel> {
        private static final Identifier PELE = pele("hell_cow");

        public HellCowRenderer(EntityRendererProvider.Context context) {
            super(context, new HellCowModel(context.bakeLayer(HELL_COW)), 0.5f);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState estado) {
            return PELE;
        }
    }

    /** O Aldeão Mago: o modelo da bruxa, com a pele de chapéu azul do original. */
    public static class MageVillagerRenderer extends MobRenderer<MageVillagerEntity, WitchRenderState, WitchModel> {
        private static final Identifier PELE = pele("mage_villager");

        public MageVillagerRenderer(EntityRendererProvider.Context context) {
            super(context, new WitchModel(context.bakeLayer(ModelLayers.WITCH)), 0.5f);
        }

        @Override
        public WitchRenderState createRenderState() {
            return new WitchRenderState();
        }

        @Override
        public void extractRenderState(MageVillagerEntity bicho, WitchRenderState estado, float parcial) {
            super.extractRenderState(bicho, estado, parcial);
            estado.entityId = bicho.getId();
        }

        @Override
        public Identifier getTextureLocation(WitchRenderState estado) {
            return PELE;
        }
    }
}
