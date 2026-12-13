package net.thaumcraft.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.thaumcraft.Thaumcraft;
import net.thaumcraft.client.render.ScannerRenderer;

/** A parte do mod que só existe na máquina de quem joga: as peças desenhadas e as telas. */
public class ThaumcraftClient implements ClientModInitializer {
    /** O {@code lastSound} do {@code PacketAspectPool}: um tinido a cada cem milissegundos, no máximo. */
    private static long lastPoolSound;

    @Override
    public void onInitializeClient() {
        /*
         * O <b>chão falso de grama</b> é pintado como a relva do lugar, com a mesma fonte de tinta que o
         * bloco de grama do jogo usa. Sem isto ele sai cinzento e denuncia-se à distância. A tinta do
         * item mora no arquivo dele, como no jogo.
         */
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                java.util.List.of(net.minecraft.client.color.block.BlockTintSources.grassBlock()),
                net.thaumcraft.occulta.OccultaBlocks.PIT_GRASS);

        // o thaumômetro é peça de três dimensões, como no original: entra na lista do jogo junto do baú
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("scanner"), ScannerRenderer.Unbaked.CODEC);

        // quem enxerga o Véu: o código comum precisa do jogador da vez, e só aqui ele existe
        net.thaumcraft.shattered.VeilSight.localPlayer = () -> net.minecraft.client.Minecraft.getInstance().player;

        // e o cantil da Bengala-Espada, que a dica dela mostra: mesma razão, mesmo jeito
        net.thaumcraft.occulta.vampire.BloodReserve.naTela = () ->
                net.thaumcraft.occulta.vampire.BloodReserve.de(net.minecraft.client.Minecraft.getInstance().player);

        // a esfera de gelo e a brasa, com os desenhistas do original
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.FROST_SHARD, net.thaumcraft.client.render.FrostShardRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.EMBER, net.thaumcraft.client.render.EmberRenderer::new);
        // os orbes das melhorias de foco: a bola de fogo e o choque de terra, com o rastro de fumaça e o clarão
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.EXPLOSIVE_ORB, net.thaumcraft.client.render.FocusOrbRenderers.Explosive::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.SHOCK_ORB, net.thaumcraft.client.render.FocusOrbRenderers.Electric::new);
        net.thaumcraft.entity.ExplosiveOrbEntity.clientTrail = orb -> {
            var r = orb.getRandom();
            net.thaumcraft.client.fx.ThaumFx.add(new net.thaumcraft.client.fx.GenericFx(
                    orb.xo + (r.nextFloat() - r.nextFloat()) * 0.3f, orb.yo + (r.nextFloat() - r.nextFloat()) * 0.3f,
                    orb.zo + (r.nextFloat() - r.nextFloat()) * 0.3f, 0.0, 0.0, 0.0, 1.0f, 1.0f, 1.0f, 0.8f, false,
                    151, 9, 1, 7 + r.nextInt(5), 0, 2.0f + r.nextFloat()));
        };
        net.thaumcraft.entity.ShockOrbEntity.clientBurst = orb ->
                net.thaumcraft.client.fx.Burst.spawn(orb.position(), 3.0f, orb.getRandom());
        net.thaumcraft.entity.FrostShardEntity.clientSparkle = (shard, frosty) -> {
            var r = shard.getRandom();
            float s = shard.getDamage() / 10.0f;
            for (int a = 0; a < frosty; a++) {
                net.thaumcraft.client.fx.Sparkle.spawn(r, shard.getX() - s + r.nextFloat() * s * 2.0f,
                        shard.getY() - s + r.nextFloat() * s * 2.0f, shard.getZ() - s + r.nextFloat() * s * 2.0f, 0.4f, 6, 0.005f);
            }
        };
        // os efeitos do Maleficium (o Tainted Magic)
        net.thaumcraft.maleficium.client.MaleficiumFx.init();
        net.thaumcraft.shattered.client.ShatteredFx.init();
        net.thaumcraft.maleficium.client.MaleficiumEntityRenderers.init();
        net.thaumcraft.naturalis.client.NaturalisHud.init();
        net.thaumcraft.naturalis.client.NaturalisKeyBindings.init();
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.ARCANE_CHEST,
                net.thaumcraft.client.gui.ArcaneChestScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.TRANSCRIBING_TABLE,
                net.thaumcraft.client.gui.TranscribingTableScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.SEWING,
                net.thaumcraft.client.gui.SewingScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.SUMMONING_ALTAR,
                net.thaumcraft.client.gui.SummoningAltarScreen::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.mortuorum.MortuorumBlocks.SUMMONING_ALTAR_ENTITY,
                net.thaumcraft.mortuorum.client.SummoningAltarRenderer::new);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("summoning_altar"),
                net.thaumcraft.mortuorum.client.SummoningAltarItemRenderer.Unbaked.CODEC);
        // o Ars Occulta: os quatro bichos do ofício
        for (var bicho : java.util.List.of(
                java.util.Map.entry(net.thaumcraft.occulta.client.CreatureRenderers.MANDRAKE,
                        (java.util.function.Supplier<net.minecraft.client.model.geom.builders.LayerDefinition>)
                                net.thaumcraft.occulta.client.CreatureModels::mandrake),
                java.util.Map.entry(net.thaumcraft.occulta.client.CreatureRenderers.MINEDRAKE,
                        (java.util.function.Supplier<net.minecraft.client.model.geom.builders.LayerDefinition>)
                                net.thaumcraft.occulta.client.CreatureModels::minedrake),
                java.util.Map.entry(net.thaumcraft.occulta.client.CreatureRenderers.ENT,
                        (java.util.function.Supplier<net.minecraft.client.model.geom.builders.LayerDefinition>)
                                net.thaumcraft.occulta.client.EntModel::ent),
                java.util.Map.entry(net.thaumcraft.occulta.client.CreatureRenderers.TREEFYD,
                        (java.util.function.Supplier<net.minecraft.client.model.geom.builders.LayerDefinition>)
                                net.thaumcraft.occulta.client.TreefydModel::treefyd))) {
            net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                    bicho.getKey(), bicho.getValue()::get);
        }
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.MANDRAKE,
                net.thaumcraft.occulta.client.CreatureRenderers.Mandrake::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.MINEDRAKE,
                net.thaumcraft.occulta.client.CreatureRenderers.Minedrake::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.ENT,
                net.thaumcraft.occulta.client.CreatureRenderers.Ent::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.TREEFYD,
                net.thaumcraft.occulta.client.CreatureRenderers.Treefyd::new);
        /*
         * A nuvem e a poça são pintadas da cor do que se cozeu: o {@code colorMultiplier} do original.
         *
         * A cor que o cozimento dá é de <b>três</b> canais, como em 2014. Hoje a tinta de um bloco é de
         * quatro, e um alfa a zero não pinta nada — pinta <b>nada</b> mesmo, o bloco some. Por isso ela sai
         * daqui sempre opaca.
         */
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                java.util.List.of(new net.minecraft.client.color.block.BlockTintSource() {
                    @Override
                    public int color(net.minecraft.world.level.block.state.BlockState state) {
                        return net.minecraft.util.ARGB.opaque(
                                net.thaumcraft.occulta.brew.BrewFluidBlockEntity.WitchesCauldronColor.PLAIN);
                    }

                    @Override
                    public int colorInWorld(net.minecraft.world.level.block.state.BlockState state,
                                            net.minecraft.client.renderer.block.BlockAndTintGetter level,
                                            net.minecraft.core.BlockPos pos) {
                        return level.getBlockEntity(pos) instanceof
                                net.thaumcraft.occulta.brew.BrewFluidBlockEntity nuvem
                                ? net.minecraft.util.ARGB.opaque(nuvem.color()) : this.color(state);
                    }
                }), net.thaumcraft.occulta.OccultaBlocks.BREW_GAS,
                net.thaumcraft.occulta.OccultaBlocks.BREW_LIQUID);

        // o cipó de bruxa é pintado como a folhagem do lugar, e o nenúfar como o do jogo
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                java.util.List.of(net.minecraft.client.color.block.BlockTintSources.foliage()),
                net.thaumcraft.occulta.OccultaBlocks.WITCH_VINE);
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                java.util.List.of(net.minecraft.client.color.block.BlockTintSources.constant(
                        net.minecraft.client.color.block.BlockColors.LILY_PAD_DEFAULT,
                        net.minecraft.client.color.block.BlockColors.LILY_PAD_IN_WORLD)),
                net.thaumcraft.occulta.OccultaBlocks.WITCH_LILY_PAD);

        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.DarkMarkRenderer.LAYER,
                net.thaumcraft.occulta.client.DarkMarkRenderer::criaCamada);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.DARK_MARK,
                net.thaumcraft.occulta.client.DarkMarkRenderer.Marca::new);

        // e a Rocha também, que é o que o original faz com ela
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.ROCK,
                net.minecraft.client.renderer.entity.ThrownItemRenderer::new);

        // o frasco do pote voando é o próprio item, como a poção de arremesso do jogo
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.KETTLE_BREW,
                net.minecraft.client.renderer.entity.ThrownItemRenderer::new);

        // os dois líquidos do outro lado, com as figuras do próprio Witchery
        for (var par : new Object[][]{
                {net.thaumcraft.occulta.spirit.SpiritFluids.FLOWING_SPIRIT,
                        net.thaumcraft.occulta.spirit.SpiritFluids.FLOWING_SPIRIT_FLOWING, "flowing_spirit"},
                {net.thaumcraft.occulta.spirit.SpiritFluids.HOLLOW_TEARS,
                        net.thaumcraft.occulta.spirit.SpiritFluids.HOLLOW_TEARS_FLOWING, "hollow_tears"}}) {
            net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry.register(
                    (net.minecraft.world.level.material.Fluid) par[0],
                    (net.minecraft.world.level.material.Fluid) par[1],
                    new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                            new net.minecraft.client.resources.model.sprite.Material(
                                    net.thaumcraft.Thaumcraft.id("block/" + par[2] + "_still"), true),
                            new net.minecraft.client.resources.model.sprite.Material(
                                    net.thaumcraft.Thaumcraft.id("block/" + par[2] + "_flow"), true), null,
                            net.minecraft.client.color.block.BlockTintSources.constant(0xFFFFFFFF)));
        }

        // o Ars Occulta: o que anda no sonho
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.CORPSE,
                net.thaumcraft.occulta.client.SpiritRenderers.Corpse::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.NIGHTMARE,
                net.thaumcraft.occulta.client.SpiritRenderers.Nightmare::new);

        // o Ars Occulta: a Tina de Prata, com os bicos que ela cria para as máquinas ao lado
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.SilverVatRenderer.TINA,
                net.thaumcraft.occulta.client.SilverVatRenderer::tina);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.SILVER_VAT_ENTITY,
                net.thaumcraft.occulta.client.SilverVatRenderer::new);

        // o Ars Occulta: os dois deuses goblins
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.GoblinGodRenderer.MOG,
                net.thaumcraft.occulta.client.GoblinGodRenderer::mog);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.GoblinGodRenderer.GULG,
                net.thaumcraft.occulta.client.GoblinGodRenderer::gulg);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.MOG,
                net.thaumcraft.occulta.client.GoblinGodRenderer.Mog::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.GULG,
                net.thaumcraft.occulta.client.GoblinGodRenderer.Gulg::new);

        // o Ars Occulta: a Estátua de Adoração, com a pele do dono por baixo da pedra
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.StatueOfWorshipModel.PEDRA_MALHA,
                net.thaumcraft.occulta.client.StatueOfWorshipModel::pedra);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.StatueOfWorshipModel.PELE_MALHA,
                net.thaumcraft.occulta.client.StatueOfWorshipModel::pele);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.STATUE_OF_WORSHIP_ENTITY,
                net.thaumcraft.occulta.client.StatueOfWorshipRenderer::new);

        // o Ars Occulta: os familiares
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.FamiliarModels.TOAD,
                net.thaumcraft.occulta.client.FamiliarModels::toad);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.FamiliarModels.OWL,
                net.thaumcraft.occulta.client.FamiliarModels::owl);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.TOAD,
                net.thaumcraft.occulta.client.FamiliarRenderers.Sapo::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.OWL,
                net.thaumcraft.occulta.client.FamiliarRenderers.Coruja::new);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.WingedMonkeyRenderer.LAYER,
                net.thaumcraft.occulta.client.WingedMonkeyRenderer::criaCamada);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.WINGED_MONKEY,
                net.thaumcraft.occulta.client.WingedMonkeyRenderer.Macaco::new);

        // o Ars Occulta: a Baba Yaga
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.BABA_YAGA,
                net.thaumcraft.occulta.client.BabaYagaRenderer::new);

        // o Ars Occulta: o vampiro
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.VAMPIRE,
                net.thaumcraft.occulta.client.VampireRenderer::new);

        // o Ars Occulta: o lobisomem e o aldeão que vira
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.WolfmanModel.WOLFMAN,
                net.thaumcraft.occulta.client.WerewolfModel::lobisomem);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.WOLFMAN,
                net.thaumcraft.occulta.client.WolfmanRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.WERE_VILLAGER,
                net.minecraft.client.renderer.entity.VillagerRenderer::new);

        // e o Caçador Cornudo, que o Chifre da Caça chama
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.HornedHuntsmanModel.HUNTSMAN,
                net.thaumcraft.occulta.client.HornedHuntsmanModel::huntsman);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.HORNED_HUNTSMAN,
                net.thaumcraft.occulta.client.HornedHuntsmanRenderer::new);

        // a Estátua do Lobisomem e a Lança do Caçador, que são modelos e não blocos
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.WerewolfStatueModel.STATUE,
                net.thaumcraft.occulta.client.WerewolfStatueModel::statue);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.AreaMarkerModels.WOLF,
                net.thaumcraft.occulta.client.AreaMarkerModels::wolf);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.AreaMarkerModels.MANDRAKE,
                net.thaumcraft.occulta.client.AreaMarkerModels::mandrake);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.GoddessStatueModel.STATUE,
                net.thaumcraft.occulta.client.GoddessStatueModel::statue);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.HuntsmansSpearRenderer.SPEAR,
                net.thaumcraft.occulta.client.HuntsmansSpearRenderer::spear);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.WolfHeadRenderer.WOLF_HEAD,
                net.thaumcraft.occulta.client.WolfHeadRenderer::wolfHead);

        // Elle, Lilith e o feitiço que ela atira
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.FOLLOWER,
                net.thaumcraft.occulta.client.FollowerRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.LilithModel.LILITH,
                net.thaumcraft.occulta.client.LilithModel::lilith);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.LILITH,
                net.thaumcraft.occulta.client.LilithRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.LILITH_SPELL,
                net.thaumcraft.occulta.client.LilithSpellRenderer::new);

        /*
         * E o morcego do enxame, que usa o desenhista do morcego do jogo tal como vem: ele é um morcego, e o
         * que o torna outra coisa está todo do lado do servidor.
         */
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.ATTACK_BAT,
                net.minecraft.client.renderer.entity.BatRenderer::new);

        // o Demônio, que é um golem de ferro com um corpo de demônio por cima
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.DemonModel.DEMÔNIO,
                net.thaumcraft.occulta.client.DemonModel::demônio);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.DEMON,
                net.thaumcraft.occulta.client.DemonRenderer::new);

        // a Guirlanda de Alho, que são vinte e nove caixas e por isso se desenha sozinha
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.GarlicGarlandModel.GUIRLANDA,
                net.thaumcraft.occulta.client.GarlicGarlandModel::guirlanda);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.GARLIC_GARLAND_ENTITY,
                net.thaumcraft.occulta.client.GarlicGarlandRenderer::new);

        // a Vara Mística, que lê os traços do lado de cá, e a bola que ela atira
        net.thaumcraft.occulta.client.StrokeReader.init();
        net.thaumcraft.occulta.client.BrewBagReader.init();
        net.thaumcraft.occulta.client.BrewBagHud.init();
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.SPELL_EFFECT,
                net.thaumcraft.occulta.client.SpellEffectRenderer::new);

        // os poderes de andar do bicho no bolso, que correm do lado de cá
        net.thaumcraft.occulta.client.BeastMotion.init();

        // a barra de poder da infusão, que se enche com a textura da infusão que se tem
        net.thaumcraft.occulta.client.InfusionBar.init();

        // a Caveira do Chamado, que é a cabeça de esqueleto do jogo com outra pele
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.AlluringSkullRenderer.CAVEIRA,
                net.thaumcraft.occulta.client.AlluringSkullRenderer::caveira);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.ALLURING_SKULL_ENTITY,
                net.thaumcraft.occulta.client.AlluringSkullRenderer::new);

        // o Item Posto, que desenha o que lhe deitaram em cima
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.PLACED_ITEM_ENTITY,
                net.thaumcraft.occulta.client.PlacedItemRenderer::new);

        // a Bola de Cristal, cujo miolo pulsa com a hora do mundo
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.CrystalBallModel.BOLA,
                net.thaumcraft.occulta.client.CrystalBallModel::bola);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.CRYSTAL_BALL_ENTITY,
                net.thaumcraft.occulta.client.CrystalBallRenderer::new);

        // o candelabro e o cálice, que se põem em cima do altar
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.CandelabraModel.CANDELABRO,
                net.thaumcraft.occulta.client.CandelabraModel::candelabro);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.CANDELABRA_ENTITY,
                net.thaumcraft.occulta.client.CandelabraRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.ChaliceModel.CÁLICE,
                net.thaumcraft.occulta.client.ChaliceModel::cálice);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.CHALICE_ENTITY,
                net.thaumcraft.occulta.client.ChaliceRenderer::new);

        // o Baú de Sanguessugas, cuja tampa abre em quatro quartos
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.LeechChestModel.BAÚ,
                net.thaumcraft.occulta.client.LeechChestModel::baú);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.LEECH_CHEST_ENTITY,
                net.thaumcraft.occulta.client.LeechChestRenderer::new);

        // as duas armadilhas, que são o mesmo desenho com uma chave virada
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.BeartrapModel.ARMADILHA,
                net.thaumcraft.occulta.client.BeartrapModel::armadilha);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.BEARTRAP_ENTITY,
                net.thaumcraft.occulta.client.BeartrapRenderer::new);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("beartrap"),
                net.thaumcraft.occulta.client.BeartrapItemRenderer.Unbaked.CODEC);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("leech_chest"),
                net.thaumcraft.occulta.client.LeechChestItemRenderer.Unbaked.CODEC);

        // o Apanha-Erva, que não se desenha como bloco e mostra o que segura
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.GrassperModel.APANHA_ERVA,
                net.thaumcraft.occulta.client.GrassperModel::apanhaErva);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.GRASSPER_ENTITY,
                net.thaumcraft.occulta.client.GrassperRenderer::new);

        // o Coração de Demônio, que não se desenha como bloco nenhum: ele bate
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.DemonHeartModel.CORAÇÃO,
                net.thaumcraft.occulta.client.DemonHeartModel::coração);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.DEMON_HEART_ENTITY,
                net.thaumcraft.occulta.client.DemonHeartRenderer::new);

        // o Caixão, que é uma cama com tampa e se desenha sozinho
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.CoffinModel.CAIXÃO,
                net.thaumcraft.occulta.client.CoffinModel::caixão);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.COFFIN_ENTITY,
                net.thaumcraft.occulta.client.CoffinRenderer::new);

        // e a Granada Solar, que voa como o item que é
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.SUN_GRENADE,
                contexto -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(contexto));

        // a de Duplicação, igual — e o Sósia que ela larga, com a pele de quem a atirou
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.DUP_GRENADE,
                contexto -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(contexto));
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.DECOY,
                net.thaumcraft.occulta.client.DecoyRenderer::new);
        /*
         * E a gota de cozimento, que se desenha como o frasco que ela é — pequena, e da cor do caldo,
         * que vem do componente de tinta da pilha que ela leva.
         */
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.BREW_DROPLET,
                contexto -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(
                        contexto, 0.5f, false));
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.SPECTRAL_FAMILIAR,
                net.thaumcraft.occulta.client.SpectralFamiliarRenderer::new);

        /*
         * E o Livro do Vampiro, que abre a folha do lado de cá: o teto do grau já subiu no servidor, e o que
         * falta é a leitura. É o mesmo caminho do Thaumonomicon, e pela mesma razão.
         */
        net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((quem, level, mão) -> {
            net.minecraft.world.item.ItemStack livro = quem.getItemInHand(mão);
            if (!level.isClientSide() || !livro.is(net.thaumcraft.occulta.OccultaItems.VAMPIRE_BOOK)) {
                return net.minecraft.world.InteractionResult.PASS;
            }
            net.thaumcraft.occulta.client.VampireBookHook.abre(livro);
            return net.minecraft.world.InteractionResult.SUCCESS;
        });

        // e o Livro de Biomas, que não se lê: escolhe-se nele, e a folha escolhida volta ao servidor
        net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((quem, level, mão) -> {
            net.minecraft.world.item.ItemStack livro = quem.getItemInHand(mão);
            if (!level.isClientSide()
                    || !(livro.getItem() instanceof net.thaumcraft.occulta.biome.BiomeBookItem)) {
                return net.minecraft.world.InteractionResult.PASS;
            }
            net.minecraft.client.Minecraft.getInstance().setScreenAndShow(
                    new net.thaumcraft.occulta.client.BiomeBookScreen(livro));
            return net.minecraft.world.InteractionResult.SUCCESS;
        });

        // e os Cozimentos das Bruxas, que é o manual do ofício e abre pelo mesmo caminho
        net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((quem, level, mão) -> {
            if (!level.isClientSide()
                    || !quem.getItemInHand(mão).is(net.thaumcraft.occulta.OccultaItems.CAULDRON_BOOK)) {
                return net.minecraft.world.InteractionResult.PASS;
            }
            net.thaumcraft.occulta.client.CauldronBookHook.abre();
            return net.minecraft.world.InteractionResult.SUCCESS;
        });

        // e o painel de comando de um vampiro: a barra de sangue e a tecla do poder
        net.thaumcraft.occulta.client.VampireClient.init();

        // o Ars Occulta: as três visões da Loucura
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.ILLUSION_CREEPER,
                net.thaumcraft.occulta.client.IllusionRenderers.Creeper::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.ILLUSION_SPIDER,
                net.thaumcraft.occulta.client.IllusionRenderers.Spider::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.ILLUSION_ZOMBIE,
                net.thaumcraft.occulta.client.IllusionRenderers.Zombie::new);

        // o Ars Occulta: a vassoura
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.BroomModel.BROOM,
                net.thaumcraft.occulta.client.BroomModel::broom);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.BROOM,
                net.thaumcraft.occulta.client.BroomRenderer::new);

        // o Ars Occulta: o goblin
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.GoblinRenderer.LAYER,
                net.thaumcraft.occulta.client.GoblinRenderer::createLayer);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.GOBLIN,
                net.thaumcraft.occulta.client.GoblinRenderer.Goblin::new);

        // o Ars Occulta: o Diabrete, que engorda quando tem poder
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.ImpRenderer.LAYER,
                net.thaumcraft.occulta.client.ImpRenderer::criaCamada);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.IMP,
                net.thaumcraft.occulta.client.ImpRenderer.Diabrete::new);

        // o Ars Occulta: o Senhor do Tormento, de quatro braços, e a bola de fogo de alma que ele atira
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.LordOfTormentRenderer.LAYER,
                net.thaumcraft.occulta.client.LordOfTormentRenderer::criaCamada);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.LORD_OF_TORMENT,
                net.thaumcraft.occulta.client.LordOfTormentRenderer.Senhor::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.SOULFIRE,
                contexto -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(
                        contexto, 1.0f, true));

        // o Ars Occulta: as roupas de bruxa, que valem pelo que dão e não pelo que protegem
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.WitchClothesRenderer.CABEÇA,
                net.thaumcraft.occulta.client.WitchClothesRenderer::cabeça);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.WitchClothesRenderer.PEITO,
                net.thaumcraft.occulta.client.WitchClothesRenderer::peito);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(
                net.thaumcraft.occulta.client.WitchClothesRenderer::new,
                net.thaumcraft.occulta.OccultaItems.WITCH_HAT,
                net.thaumcraft.occulta.OccultaItems.BABAS_HAT,
                net.thaumcraft.occulta.OccultaItems.WITCH_ROBES,
                net.thaumcraft.occulta.OccultaItems.NECROMANCERS_ROBES,
                net.thaumcraft.occulta.OccultaItems.ICY_SLIPPERS,
                net.thaumcraft.occulta.OccultaItems.SEEPING_SHOES,
                net.thaumcraft.occulta.OccultaItems.RUBY_SLIPPERS,
                net.thaumcraft.occulta.OccultaItems.BITING_BELT,
                net.thaumcraft.occulta.OccultaItems.BARK_BELT);

        // o Ars Occulta: o Piolho Parasita, que é a lacrainha do jogo com outra folha
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.LOUSE,
                net.thaumcraft.occulta.client.LouseRenderer::new);

        // o Ars Occulta: os três fetiches, dois de boneco e um de folha cruzada
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.FetishRenderer.ESPANTALHO,
                net.thaumcraft.occulta.client.FetishRenderer::espantalho);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.FetishRenderer.IDOLO,
                net.thaumcraft.occulta.client.FetishRenderer::ídolo);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.FETISH_ENTITY,
                net.thaumcraft.occulta.client.FetishRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("scarecrow"),
                net.thaumcraft.occulta.client.FetishItemRenderer.Unbaked.ESPANTALHO);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("treant_idol"),
                net.thaumcraft.occulta.client.FetishItemRenderer.Unbaked.IDOLO);

        // o Ars Occulta: o Espírito, uma lanterna que deriva
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.SpiritRenderer.LAYER,
                net.thaumcraft.occulta.client.SpiritRenderer::criaCamada);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.SPIRIT,
                net.thaumcraft.occulta.client.SpiritRenderer.Espírito::new);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.DeathRenderer.LAYER,
                net.thaumcraft.occulta.client.DeathRenderer::criaCamada);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.DEATH,
                net.thaumcraft.occulta.client.DeathRenderer.Morte::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.DEATHS_HORSE,
                net.minecraft.client.renderer.entity.HorseRenderer::new);
        // e as roupas dela, com o modelo do ModelClothesDeath
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.DeathClothesRenderer.CAMADA,
                net.thaumcraft.occulta.client.DeathClothesRenderer::criaCamada);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(
                net.thaumcraft.occulta.client.DeathClothesRenderer::new,
                net.thaumcraft.occulta.OccultaItems.DEATHS_HOOD,
                net.thaumcraft.occulta.OccultaItems.DEATHS_ROBE,
                net.thaumcraft.occulta.OccultaItems.DEATHS_BOOTS);

        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.LeonardRenderer.LAYER,
                net.thaumcraft.occulta.client.LeonardRenderer::criaCamada);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.LEONARD,
                net.thaumcraft.occulta.client.LeonardRenderer.Leonard::new);
        // a Alma Perdida usa o mesmo desenhista: é um Espírito tingido pelo feitio dela
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.LOST_SOUL,
                net.thaumcraft.occulta.client.SpiritRenderer.Espírito::new);

        // o Ars Occulta: os três fantasmas do Braseiro, os três translúcidos
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.GhostRenderers.ESPECTRO,
                net.thaumcraft.occulta.client.GhostRenderers::espectro);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.GhostRenderers.POLTERGEIST,
                net.thaumcraft.occulta.client.GhostRenderers::poltergeist);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.SPECTRE,
                net.thaumcraft.occulta.client.GhostRenderers.Espectro::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.BANSHEE,
                net.thaumcraft.occulta.client.GhostRenderers.Banshee::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.POLTERGEIST,
                net.thaumcraft.occulta.client.GhostRenderers.Poltergeist::new);

        // o Ars Occulta: o Caçador de Bruxas
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.WitchHunterRenderer.LAYER,
                net.thaumcraft.occulta.client.WitchHunterRenderer::createLayer);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.WITCH_HUNTER,
                net.thaumcraft.occulta.client.WitchHunterRenderer.Caçador::new);

        // o Ars Occulta: o virote do Caçador
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.BOLT,
                net.thaumcraft.occulta.client.BoltRenderer::new);

        // o Ars Occulta: a Bruxa do Coven
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.COVEN_WITCH,
                net.thaumcraft.occulta.client.CovenWitchRenderer::new);

        // o Ars Occulta: o Guarda da Aldeia
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.VillageGuardRenderer.LAYER,
                net.thaumcraft.occulta.client.VillageGuardRenderer::createLayer);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.VILLAGE_GUARD,
                net.thaumcraft.occulta.client.VillageGuardRenderer.Guard::new);

        // o Ars Occulta: a Roca, o Braseiro e o Crisol de Sangue
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.BREW_BAG,
                net.thaumcraft.occulta.client.BrewBagScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.LEONARDS_URN,
                net.thaumcraft.occulta.client.UrnScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.SPINNING_WHEEL,
                net.thaumcraft.occulta.client.SpinningWheelScreen::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.SPINNING_WHEEL_ENTITY,
                net.thaumcraft.occulta.client.SpinningWheelRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.WEREWOLF_STATUE_ENTITY,
                net.thaumcraft.occulta.client.WerewolfStatueRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.AREA_MARKER_ENTITY,
                net.thaumcraft.occulta.client.AreaMarkerRenderer.Marcador::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.GODDESS_STATUE_ENTITY,
                net.thaumcraft.occulta.client.GoddessStatueRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.WOLF_HEAD_ENTITY,
                net.thaumcraft.occulta.client.WolfHeadRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.BRAZIER_ENTITY,
                net.thaumcraft.occulta.client.BrazierRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.BLOOD_CRUCIBLE_ENTITY,
                net.thaumcraft.occulta.client.BloodCrucibleRenderer::new);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("spinning_wheel"),
                net.thaumcraft.occulta.client.SpinningWheelItemRenderer.Unbaked.CODEC);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("werewolf_statue"),
                net.thaumcraft.occulta.client.WerewolfStatueItemRenderer.Unbaked.CODEC);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("area_marker"),
                net.thaumcraft.occulta.client.AreaMarkerItemRenderer.Unbaked.CODEC);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("goddess_statue"),
                net.thaumcraft.occulta.client.GoddessStatueItemRenderer.Unbaked.CODEC);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("huntsmans_spear"),
                net.thaumcraft.occulta.client.HuntsmansSpearRenderer.Unbaked.CODEC);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("mounted_wolf_head"),
                net.thaumcraft.occulta.client.WolfHeadItemRenderer.Unbaked.CODEC);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("brazier"),
                net.thaumcraft.occulta.client.BrazierItemRenderer.Unbaked.CODEC);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("blood_crucible"),
                net.thaumcraft.occulta.client.BloodCrucibleItemRenderer.Unbaked.CODEC);

        // o Ars Occulta: o Caldeirão de Pote
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.WITCHES_KETTLE_ENTITY,
                net.thaumcraft.occulta.client.KettleRenderer::new);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("witches_kettle"),
                net.thaumcraft.occulta.client.KettleItemRenderer.Unbaked.CODEC);

        // o Ars Occulta: os espelhos, a cara que aparece no vidro e o Reflexo
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.WITCH_MIRROR_ENTITY,
                net.thaumcraft.occulta.client.MirrorRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.MirrorCreatureRenderers.MIRROR_FACE,
                net.thaumcraft.occulta.client.MirrorCreatureRenderers::mirrorFace);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.MIRROR_FACE,
                net.thaumcraft.occulta.client.MirrorCreatureRenderers.MirrorFace::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.REFLECTION,
                net.thaumcraft.occulta.client.MirrorCreatureRenderers.Reflection::new);
        // a superfície do espelho é pintada de lilás: o colorMultiplier do BlockMirrorWall
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                java.util.List.of(new net.minecraft.client.color.block.BlockTintSource() {
                    @Override
                    public int color(net.minecraft.world.level.block.state.BlockState state) {
                        return net.thaumcraft.occulta.mirror.MirrorWallBlock.TINT;
                    }

                    @Override
                    public int colorInWorld(net.minecraft.world.level.block.state.BlockState state,
                                            net.minecraft.client.renderer.block.BlockAndTintGetter level,
                                            net.minecraft.core.BlockPos pos) {
                        return this.color(state);
                    }
                }), net.thaumcraft.occulta.OccultaBlocks.MIRROR_WALL);

        // o Portal do Espírito leva a figura do portal do Nether pintada de verde: o colorMultiplier do original
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                java.util.List.of(new net.minecraft.client.color.block.BlockTintSource() {
                    @Override
                    public int color(net.minecraft.world.level.block.state.BlockState state) {
                        return net.thaumcraft.occulta.spirit.SpiritPortalBlock.TINT;
                    }

                    @Override
                    public int colorInWorld(net.minecraft.world.level.block.state.BlockState state,
                                            net.minecraft.client.renderer.block.BlockAndTintGetter level,
                                            net.minecraft.core.BlockPos pos) {
                        return this.color(state);
                    }
                }), net.thaumcraft.occulta.OccultaBlocks.SPIRIT_PORTAL);

        // e o Portal do Tormento leva a mesma figura pintada de vermelho de carne
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                java.util.List.of(new net.minecraft.client.color.block.BlockTintSource() {
                    @Override
                    public int color(net.minecraft.world.level.block.state.BlockState state) {
                        return net.thaumcraft.occulta.torment.TormentPortalBlock.TINT;
                    }

                    @Override
                    public int colorInWorld(net.minecraft.world.level.block.state.BlockState state,
                                            net.minecraft.client.renderer.block.BlockAndTintGetter level,
                                            net.minecraft.core.BlockPos pos) {
                        return this.color(state);
                    }
                }), net.thaumcraft.occulta.OccultaBlocks.TORMENT_PORTAL);

        // o Baú de Reabastecimento é um baú do jogo em tudo, e desenha-se com o desenhista dos baús
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.REFILLING_CHEST_ENTITY,
                net.minecraft.client.renderer.blockentity.ChestRenderer::new);

        // o frasco atirado é o próprio item voando, como a poção de arremesso do jogo
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaEntities.BREW,
                net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        // o Ars Arcana: a área que fica não se vê — mas sem desenhista o cliente quebra assim que
        // uma nasce, porque o jogo pede um a toda entidade que entra no mundo
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.arcana.ArcanaEntities.SPELL_EFFECT,
                net.minecraft.client.renderer.entity.NoopRenderer::new);
        // a Estrela Cadente também não se desenha: no original o desenhista dela desiste se for uma estrela
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.arcana.ArcanaEntities.SHOOTING_STAR,
                net.minecraft.client.renderer.entity.NoopRenderer::new);
        // o Ars Arcana: o feitiço voando, um quadrado de luz virado para a câmera
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.arcana.ArcanaEntities.SPELL_PROJECTILE,
                net.thaumcraft.arcana.client.SpellProjectileRenderer::new);
        // o Ars Occulta: o Caldeirão da Bruxa
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.WITCHES_CAULDRON_ENTITY,
                net.thaumcraft.occulta.client.WitchesCauldronRenderer::new);
        // o Ars Occulta: o Forno das Bruxas e os funis
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.WITCHES_OVEN,
                net.thaumcraft.occulta.client.WitchesOvenScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(
                net.thaumcraft.registry.TCMenus.OCCULUS,
                net.thaumcraft.arcana.client.SkillTreeScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(
                net.thaumcraft.registry.TCMenus.INSCRIPTION_TABLE,
                net.thaumcraft.arcana.client.InscriptionScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(
                net.thaumcraft.registry.TCMenus.OBELISK,
                net.thaumcraft.arcana.client.ObeliskScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(
                net.thaumcraft.registry.TCMenus.CALEFACTOR,
                net.thaumcraft.arcana.client.CalefactorScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(
                net.thaumcraft.registry.TCMenus.ARCANE_RECONSTRUCTOR,
                net.thaumcraft.arcana.client.ArcaneReconstructorScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(
                net.thaumcraft.registry.TCMenus.ARCANE_DECONSTRUCTOR,
                net.thaumcraft.arcana.client.ArcaneDeconstructorScreen::new);
        // a maquinaria do Ars Arcana: o Obelisco e o conduto desenham-se à mão, que os modelos deles não são caixas
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.arcana.ArcanaBlocks.OBELISK_ENTITY,
                net.thaumcraft.client.render.ObeliskRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.arcana.ArcanaBlocks.ESSENCE_CONDUIT_ENTITY,
                net.thaumcraft.client.render.EssenceConduitRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.arcana.ArcanaBlocks.BLACK_AUREM_ENTITY,
                net.thaumcraft.client.render.BlackAuremRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.arcana.ArcanaBlocks.CELESTIAL_PRISM_ENTITY,
                net.thaumcraft.client.render.CelestialPrismRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.arcana.ArcanaBlocks.CALEFACTOR_ENTITY,
                net.thaumcraft.client.render.CalefactorRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.arcana.ArcanaBlocks.ARCANE_RECONSTRUCTOR_ENTITY,
                net.thaumcraft.client.render.ArcaneReconstructorRenderer::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.DISTILLERY,
                net.thaumcraft.occulta.client.DistilleryScreen::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.WITCHES_OVEN_ENTITY,
                net.thaumcraft.occulta.client.WitchesOvenRenderer::new);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("witches_oven"),
                net.thaumcraft.occulta.client.WitchesOvenItemRenderer.Unbaked.CODEC);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.DISTILLERY_ENTITY,
                net.thaumcraft.occulta.client.DistilleryRenderer::new);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("distillery"),
                net.thaumcraft.occulta.client.DistilleryItemRenderer.Unbaked.CODEC);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.occulta.OccultaBlocks.FUME_FUNNEL_ENTITY,
                net.thaumcraft.occulta.client.FumeFunnelRenderer::new);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("fume_funnel"),
                net.thaumcraft.occulta.client.FumeFunnelItemRenderer.Unbaked.CODEC);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.mortuorum.MortuorumBlocks.SEWING_MACHINE_ENTITY,
                net.thaumcraft.mortuorum.client.SewingMachineRenderer::new);
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("sewing_machine"),
                net.thaumcraft.mortuorum.client.SewingMachineItemRenderer.Unbaked.CODEC);
        // o Lacaio: uma camada de modelo por bicho de que se tiram peças, e mais a raiz vazia dele
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.mortuorum.client.MinionModel.EMPTY,
                net.thaumcraft.mortuorum.client.MinionModel::createEmptyLayer);
        for (var entrada : net.thaumcraft.mortuorum.client.MinionModel.LAYERS.entrySet()) {
            var bicho = net.thaumcraft.mortuorum.client.MinionModels.of(entrada.getKey());
            net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(entrada.getValue(),
                    () -> net.thaumcraft.mortuorum.client.MinionModel.createLayer(bicho));
        }
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.mortuorum.MortuorumEntities.MINION,
                net.thaumcraft.mortuorum.client.MinionRenderer::new);
        // e as outras criaturas do ramo
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.mortuorum.client.CreatureRenderers.NIGHT_CRAWLER,
                net.thaumcraft.mortuorum.client.CreatureModels::nightCrawler);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.mortuorum.client.CreatureRenderers.TEDDY,
                net.thaumcraft.mortuorum.client.CreatureModels::teddy);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.mortuorum.client.CreatureRenderers.ISAAC_HEAD,
                net.thaumcraft.mortuorum.client.CreatureModels::isaacHead);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.mortuorum.client.CreatureRenderers.ISAAC,
                () -> net.thaumcraft.mortuorum.client.CreatureRenderers.isaacLayer(false));
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.mortuorum.client.CreatureRenderers.ISAAC_SEVERED,
                () -> net.thaumcraft.mortuorum.client.CreatureRenderers.isaacLayer(true));
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.mortuorum.MortuorumEntities.NIGHT_CRAWLER,
                net.thaumcraft.mortuorum.client.CreatureRenderers.NightCrawler::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.mortuorum.MortuorumEntities.TEDDY,
                net.thaumcraft.mortuorum.client.CreatureRenderers.Teddy::new);
        for (var isaac : java.util.Map.of(
                net.thaumcraft.mortuorum.MortuorumEntities.ISAAC_NORMAL, net.thaumcraft.mortuorum.IsaacEntity.Kind.NORMAL,
                net.thaumcraft.mortuorum.MortuorumEntities.ISAAC_BLOOD, net.thaumcraft.mortuorum.IsaacEntity.Kind.BLOOD,
                net.thaumcraft.mortuorum.MortuorumEntities.ISAAC_BODY, net.thaumcraft.mortuorum.IsaacEntity.Kind.BODY).entrySet()) {
            var feitio = isaac.getValue();
            net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(isaac.getKey(),
                    contexto -> new net.thaumcraft.mortuorum.client.CreatureRenderers.Isaac(contexto, feitio));
        }
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.mortuorum.MortuorumEntities.ISAAC_HEAD,
                net.thaumcraft.mortuorum.client.CreatureRenderers.IsaacHead::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.mortuorum.MortuorumEntities.TEAR,
                net.thaumcraft.mortuorum.client.TearRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.mortuorum.MortuorumEntities.TEAR_BLOOD,
                net.thaumcraft.mortuorum.client.TearRenderer::new);
        // o sangue: a figura da água, tingida do vermelho do original, e o pingo de onde está pendurado
        net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry.register(
                net.thaumcraft.mortuorum.MortuorumFluids.BLOOD, net.thaumcraft.mortuorum.MortuorumFluids.BLOOD_FLOWING,
                new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                        new net.minecraft.client.resources.model.sprite.Material(
                                net.minecraft.resources.Identifier.withDefaultNamespace("block/water_still"), true),
                        new net.minecraft.client.resources.model.sprite.Material(
                                net.minecraft.resources.Identifier.withDefaultNamespace("block/water_flow"), true), null,
                        net.minecraft.client.color.block.BlockTintSources.constant(
                                net.thaumcraft.mortuorum.BloodFluid.COLOUR)));
        net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("scythe"),
                net.thaumcraft.mortuorum.client.ScytheItemRenderer.Unbaked.CODEC);
        // o Monólito dos Reinos Fragmentados
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.shattered.client.MonolithRenderer.LAYER,
                net.thaumcraft.shattered.client.MonolithRenderer.Model::createBodyLayer);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.shattered.ShatteredEntities.MONOLITH,
                net.thaumcraft.shattered.client.MonolithRenderer::new);
        // o vão da Porta Dimensional
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.shattered.ShatteredBlocks.RIFT_ENTITY,
                net.thaumcraft.shattered.client.DimensionalPortalRenderer::new);
        net.thaumcraft.mortuorum.BloodFluid.clientDrip = (level, x, y, z) ->
                level.addParticle(net.minecraft.core.particles.ParticleTypes.DRIPPING_LAVA, x, y, z, 0.0, 0.0, 0.0);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.naturalis.NaturalisBlocks.TRANSCRIBING_TABLE_ENTITY,
                net.thaumcraft.naturalis.client.TranscribingTableRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.naturalis.NaturalisBlocks.GEO_PYLON_ENTITY,
                net.thaumcraft.naturalis.client.GeoPylonRenderer::new);
        net.thaumcraft.naturalis.client.BiomeTint.register();
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.naturalis.NaturalisEntities.REVENANT,
                net.minecraft.client.renderer.entity.ZombieRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.naturalis.client.TaintBreederRenderer.LAYER,
                net.thaumcraft.naturalis.client.TaintBreederModel::createBodyLayer);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.naturalis.NaturalisEntities.TAINT_BREEDER,
                net.thaumcraft.naturalis.client.TaintBreederRenderer::new);
        // o Baú Maligno: uma camada de modelo para cada um dos quatro feitios
        for (var feitio : net.thaumcraft.naturalis.EvilTrunkEntity.Kind.values()) {
            var camada = net.thaumcraft.naturalis.client.EvilTrunkRenderer.LAYERS.get(feitio);
            net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(camada, switch (feitio) {
                case CORRUPTED -> net.thaumcraft.naturalis.client.CorruptedTrunkModel::createBodyLayer;
                case SINISTER -> net.thaumcraft.naturalis.client.SinisterTrunkModel::createBodyLayer;
                case DEMONIC -> net.thaumcraft.naturalis.client.DemonicTrunkModel::createBodyLayer;
                case TAINTED -> net.thaumcraft.naturalis.client.TaintedTrunkModel::createBodyLayer;
            });
        }
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.naturalis.NaturalisEntities.EVIL_TRUNK,
                net.thaumcraft.naturalis.client.EvilTrunkRenderer::new);
net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER.put(
                net.thaumcraft.Thaumcraft.id("evil_trunk"),
                net.thaumcraft.naturalis.client.EvilTrunkItemRenderer.Unbaked.CODEC);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.EVIL_TRUNK,
                net.thaumcraft.client.gui.EvilTrunkScreen::new);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.naturalis.client.ArcaneChestRenderer.LAYER,
                net.minecraft.client.model.object.chest.ChestModel::createSingleBodyLayer);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.naturalis.NaturalisBlocks.ARCANE_CHEST_ENTITY, net.thaumcraft.naturalis.client.ArcaneChestRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.naturalis.NaturalisBlocks.PRISON_JAR_ENTITY, net.thaumcraft.naturalis.client.PrisonJarRenderer::new);
        net.thaumcraft.naturalis.PrisonJarBlock.clientEffects = (level, pos) ->
                net.thaumcraft.client.fx.GenericFx.blockSparkle(pos.getX(), pos.getY(), pos.getZ(), 0xFFCC00, 1);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.maleficium.MaleficiumBlocks.LUMOS_ENTITY,
                net.thaumcraft.maleficium.client.LumosRenderer::new);
        net.thaumcraft.block.SparkFieldBlock.clientEffects = (level, pos, random) -> {
            float h = random.nextFloat() * 0.33f;
            int red = (int) ((0.65f + random.nextFloat() * 0.1f) * 255.0f);
            net.thaumcraft.client.fx.Spark.spawn(new net.minecraft.world.phys.Vec3(pos.getX() + random.nextFloat(),
                    pos.getY() + 0.1515f + h / 2.0f, pos.getZ() + random.nextFloat()), 0.33f + h,
                    0xCC000000 | red << 16 | 0xFFFF, random);
        };
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.ASPECT_ORB, net.thaumcraft.client.render.AspectOrbRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.PRIMAL_ORB, net.thaumcraft.client.render.PrimalOrbRenderer::new);
        // o Alumentum voando: o RenderAlumentum não desenha nada, só o rastro aparece
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.ALUMENTUM, net.minecraft.client.renderer.entity.NoopRenderer::new);
        // os raios, fachos e faíscas dos focos
        net.thaumcraft.client.fx.ThaumFx.init();
        net.thaumcraft.client.fx.FocusEffects.init();

        // o Culto Carmesim: o corpo, as armaduras de modelo próprio, o portal e o orbe
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.CultistRenderer.LAYER, net.thaumcraft.client.render.CultistRenderer::createLayer);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(net.thaumcraft.client.render.CultistArmorRenderer.ROBE_INNER,
                () -> net.thaumcraft.client.render.model.CultistRobeModel.createLayer(true));
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(net.thaumcraft.client.render.CultistArmorRenderer.ROBE_OUTER,
                () -> net.thaumcraft.client.render.model.CultistRobeModel.createLayer(false));
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(net.thaumcraft.client.render.CultistArmorRenderer.PLATE_INNER,
                () -> net.thaumcraft.client.render.model.CultistPlateModel.createLayer(true));
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(net.thaumcraft.client.render.CultistArmorRenderer.PLATE_OUTER,
                () -> net.thaumcraft.client.render.model.CultistPlateModel.createLayer(false));
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(net.thaumcraft.client.render.CultistArmorRenderer.LEADER_INNER,
                () -> net.thaumcraft.client.render.model.CultistLeaderModel.createLayer(true));
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(net.thaumcraft.client.render.CultistArmorRenderer.LEADER_OUTER,
                () -> net.thaumcraft.client.render.model.CultistLeaderModel.createLayer(false));
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(context -> new net.thaumcraft.client.render.CultistArmorRenderer(context,
                        Thaumcraft.id("textures/models/cultist_robe_armor.png"), net.thaumcraft.client.render.CultistArmorRenderer.ROBE_INNER,
                        net.thaumcraft.client.render.CultistArmorRenderer.ROBE_OUTER, net.thaumcraft.client.render.CultistArmorRenderer::robeSway),
                net.thaumcraft.registry.TCItems.CULTIST_ROBE_HELMET, net.thaumcraft.registry.TCItems.CULTIST_ROBE_CHESTPLATE,
                net.thaumcraft.registry.TCItems.CULTIST_ROBE_LEGGINGS);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(net.thaumcraft.client.render.VoidRobeArmorRenderer::new,
                net.thaumcraft.registry.TCItems.VOID_ROBE_HELMET, net.thaumcraft.registry.TCItems.VOID_ROBE_CHESTPLATE,
                net.thaumcraft.registry.TCItems.VOID_ROBE_LEGGINGS);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(context -> new net.thaumcraft.client.render.CultistArmorRenderer(context,
                        Thaumcraft.id("textures/models/cultist_plate_armor.png"), net.thaumcraft.client.render.CultistArmorRenderer.PLATE_INNER,
                        net.thaumcraft.client.render.CultistArmorRenderer.PLATE_OUTER, net.thaumcraft.client.render.CultistArmorRenderer::plateSway),
                net.thaumcraft.registry.TCItems.CULTIST_PLATE_HELMET, net.thaumcraft.registry.TCItems.CULTIST_PLATE_CHESTPLATE,
                net.thaumcraft.registry.TCItems.CULTIST_PLATE_LEGGINGS);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(context -> new net.thaumcraft.client.render.CultistArmorRenderer(context,
                        Thaumcraft.id("textures/models/cultist_leader_armor.png"), net.thaumcraft.client.render.CultistArmorRenderer.LEADER_INNER,
                        net.thaumcraft.client.render.CultistArmorRenderer.LEADER_OUTER, net.thaumcraft.client.render.CultistArmorRenderer::leaderSway),
                net.thaumcraft.registry.TCItems.CULTIST_LEADER_HELMET, net.thaumcraft.registry.TCItems.CULTIST_LEADER_CHESTPLATE,
                net.thaumcraft.registry.TCItems.CULTIST_LEADER_LEGGINGS);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.CULTIST_KNIGHT,
                net.thaumcraft.client.render.CultistRenderer::new);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.CULTIST_CLERIC,
                net.thaumcraft.client.render.CultistRenderer::new);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.CULTIST_LEADER,
                net.thaumcraft.client.render.CultistRenderer::new);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.CULTIST_PORTAL,
                net.thaumcraft.client.render.CultistPortalRenderer::new);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.GOLEM_ORB,
                net.thaumcraft.client.render.FocusOrbRenderers.GolemOrb::new);
        net.thaumcraft.entity.GolemOrbEntity.clientBurst = orb -> net.thaumcraft.client.NodeClient.burst(orb.level(), orb.position(), false);
        // os de dentro das Terras de Fora: o caranguejo, o zumbi habitado, o guardião e o orbe dele
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.EldritchCrabRenderer.LAYER, net.thaumcraft.client.render.model.EldritchCrabModel::createLayer);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.EldritchGuardianRenderer.LAYER, net.thaumcraft.client.render.model.EldritchGuardianModel::createLayer);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.ELDRITCH_CRAB,
                net.thaumcraft.client.render.EldritchCrabRenderer::new);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.INHABITED_ZOMBIE,
                net.thaumcraft.client.render.InhabitedZombieRenderer::new);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.ELDRITCH_GUARDIAN,
                net.thaumcraft.client.render.EldritchGuardianRenderer::new);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.ELDRITCH_ORB,
                net.thaumcraft.client.render.EldritchOrbRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(net.thaumcraft.registry.TCBlockEntities.CRAB_SPAWNER,
                net.thaumcraft.client.render.CrabVentRenderer::new);
        // o labirinto das Terras de Fora: o nada, o portal, os cristais estranhos, a fechadura e a pedra rúnica
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(net.thaumcraft.registry.TCBlockEntities.ELDRITCH_NOTHING,
                net.thaumcraft.client.render.EldritchNothingRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(net.thaumcraft.registry.TCBlockEntities.ELDRITCH_PORTAL,
                net.thaumcraft.client.render.EldritchPortalRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(net.thaumcraft.registry.TCBlockEntities.STRANGE_CRYSTALS,
                net.thaumcraft.client.render.StrangeCrystalRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.AncientLockRenderer.CUBE, net.thaumcraft.client.render.AncientLockRenderer::createLayer);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(net.thaumcraft.registry.TCBlockEntities.ANCIENT_LOCK,
                net.thaumcraft.client.render.AncientLockRenderer::new);
        net.thaumcraft.block.eldritch.AncientLockBlock.clientEffects = (level, pos, random) -> {
            int red = (int) ((0.65f + random.nextFloat() * 0.1f) * 255.0f);
            net.thaumcraft.client.fx.Spark.spawn(new net.minecraft.world.phys.Vec3(pos.getX() + random.nextFloat(), pos.getY() + random.nextFloat(),
                    pos.getZ() + random.nextFloat()), 0.5f, 0xCC000000 | red << 16 | 0xFFFF, random);
        };
        net.thaumcraft.block.eldritch.RunedStoneBlock.clientEffects = (level, x, y, z, r) ->
                net.thaumcraft.client.fx.BlockRunes.spawn(x, y, z, 0.5f + r.nextFloat() * 0.5f, r.nextFloat() * 0.3f, 0.9f + r.nextFloat() * 0.1f,
                        16 + r.nextInt(4), 0.0f);
        // os chefes das Terras de Fora
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.EldritchGolemRenderer.LAYER, net.thaumcraft.client.render.model.EldritchGolemModel::createLayer);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.EldritchWardenRenderer.EYE, net.thaumcraft.client.render.EldritchWardenRenderer::createEyeLayer);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.taint.TaintacleGiantRenderer.LAYER, () -> net.thaumcraft.client.render.taint.TaintOddModels.taintacle(14));
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.ELDRITCH_GOLEM,
                net.thaumcraft.client.render.EldritchGolemRenderer::new);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.ELDRITCH_WARDEN,
                net.thaumcraft.client.render.EldritchWardenRenderer::new);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.TAINTACLE_GIANT,
                net.thaumcraft.client.render.taint.TaintacleGiantRenderer::new);
        net.thaumcraft.entity.eldritch.EldritchWardenEntity.clientFx = warden -> {
            var r = warden.getRandom();
            float x = (float) (warden.getX() + (r.nextFloat() - r.nextFloat()) * 0.2f);
            float z = (float) (warden.getZ() + (r.nextFloat() - r.nextFloat()) * 0.2f);
            net.thaumcraft.client.fx.GuardianWisp.spawn(warden, x, warden.getY() + 0.25 * warden.getBbHeight(), z);
            if (warden.getSpawnTimer() > 0) {
                float he = Math.max(1.0f, warden.getBbHeight() * ((150 - warden.getSpawnTimer()) / 150.0f));
                for (int a = 0; a < 33; a++) {
                    net.thaumcraft.client.fx.SmokeSpiral.spawn(warden.getX(), warden.getBoundingBox().minY + he / 2.0f, warden.getZ(), he,
                            r.nextInt(360), net.minecraft.util.Mth.floor(warden.getBoundingBox().minY) - 1, 2232623, r);
                }
            }
        };
        net.thaumcraft.entity.eldritch.EldritchGolemEntity.clientFx = golem -> {
            var r = golem.getRandom();
            float f1 = net.minecraft.util.Mth.cos(-golem.yBodyRot * (float) (Math.PI / 180.0) - (float) Math.PI);
            float f2 = net.minecraft.util.Mth.sin(-golem.yBodyRot * (float) (Math.PI / 180.0) - (float) Math.PI);
            double vx = f2 * -1.0f, vz = f1 * -1.0f;
            if (r.nextInt(20) == 0) {
                float a = (r.nextFloat() - r.nextFloat()) / 2.0f, b = (r.nextFloat() - r.nextFloat()) / 2.0f;
                int red = (int) ((0.65f + r.nextFloat() * 0.1f) * 255.0f);
                net.thaumcraft.client.fx.Spark.spawn(new net.minecraft.world.phys.Vec3(golem.getX() + vx + a, golem.getY() + golem.getEyeHeight() - 0.25f,
                        golem.getZ() + vz + b), 0.3f, 0xCC000000 | red << 16 | 0xFFFF, r);
            }
            golem.level().addParticle(net.minecraft.core.particles.ColorParticleOption.create(net.thaumcraft.registry.TCParticles.VENT_LARGE,
                            0xFF000000 | 5592405), golem.getX() + vx * 0.66, golem.getY() + golem.getEyeHeight() - 0.75f, golem.getZ() + vz * 0.66,
                    0.0, 0.001, 0.0);
            if (golem.arcing > 0) {
                net.thaumcraft.client.fx.Arc.spawn(r, golem.getX(), golem.getY() + golem.getBbHeight() / 2.0f, golem.getZ(), golem.ax + 0.5,
                        golem.ay + 1, golem.az + 0.5, 0.65f + r.nextFloat() * 0.1f, 1.0f, 1.0f, 1.0f - golem.arcing / 10.0f);
                golem.arcing--;
            }
        };
        net.thaumcraft.block.eldritch.SappingFieldBlock.clientEffects = (level, pos, random) -> {
            float h = random.nextFloat() * 0.33f;
            int red = (int) ((0.3f - random.nextFloat() * 0.1f) * 255.0f), blue = (int) ((0.5f + random.nextFloat() * 0.2f) * 255.0f);
            net.thaumcraft.client.fx.Spark.spawn(new net.minecraft.world.phys.Vec3(pos.getX() + random.nextFloat(),
                    pos.getY() + 0.1515f + h / 2.0f, pos.getZ() + random.nextFloat()), 0.33f + h, 0xFF000000 | red << 16 | blue, random);
        };
        net.thaumcraft.entity.eldritch.EldritchGuardianEntity.GuardianFx.client = net.thaumcraft.client.fx.GuardianWisp::spawn;
        net.thaumcraft.entity.eldritch.EldritchOrbEntity.clientBurst = orb -> {
            var random = orb.level().getRandom();
            for (int a = 0; a < 30; a++) {
                float fx = (random.nextFloat() - random.nextFloat()) * 0.3f;
                float fy = (random.nextFloat() - random.nextFloat()) * 0.3f;
                float fz = (random.nextFloat() - random.nextFloat()) * 0.3f;
                net.thaumcraft.client.fx.Wisp.fx3(orb.getX() + fx, orb.getY() + fy, orb.getZ() + fz,
                        orb.getX() + fx * 8.0f, orb.getY() + fy * 8.0f, orb.getZ() + fz * 8.0f, 0.3f, 5, true, 0.02f);
            }
        };
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(net.thaumcraft.net.TCNetwork.Sonic.TYPE,
                (payload, ctx) -> ctx.client().execute(() -> net.thaumcraft.client.fx.SonicFx.spawn(payload.source())));
        net.thaumcraft.client.ChampionClient.init();
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.BlockArc.TYPE, (payload, ctx) -> ctx.client().execute(() -> {
                    var level = ctx.client().level;
                    if (level == null) return;
                    var source = level.getEntity(payload.source());
                    if (source == null) return;
                    var random = level.getRandom();
                    float r = 0.3f - random.nextFloat() * 0.1f, g = 0.0f, b = 0.5f + random.nextFloat() * 0.2f;
                    if (source instanceof net.thaumcraft.entity.eldritch.CultistPortalEntity) {
                        r = 0.5f + random.nextFloat() * 0.2f;
                        b = 0.0f;
                    }
                    var pos = payload.pos();
                    net.thaumcraft.client.fx.Arc.spawn(random, source.getX(), source.getBoundingBox().minY + source.getBbHeight() / 2.0f,
                            source.getZ(), pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, r, g, b, 0.5f);
                }));
        // a bainha da lâmina de fortaleza na cintura de quem a carrega
        net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback.EVENT.register(
                (type, renderer, helper, context) -> {
                    if (type != net.minecraft.world.entity.EntityTypes.PLAYER) return;
                    @SuppressWarnings("unchecked")
                    var avatar = (net.minecraft.client.renderer.entity.LivingEntityRenderer<?,
                            net.minecraft.client.renderer.entity.state.AvatarRenderState,
                            net.minecraft.client.model.player.PlayerModel>) renderer;
                    helper.register(new net.thaumcraft.maleficium.client.HipSheathLayer(avatar));
                });
        // os abafadores do Ars Occulta, com o modelo do ModelEarmuffs
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.EarmuffsRenderer.LAYER,
                net.thaumcraft.occulta.client.EarmuffsRenderer::createLayer);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(
                net.thaumcraft.occulta.client.EarmuffsRenderer::new, net.thaumcraft.occulta.OccultaItems.EARMUFFS);
        // a roupa de goblin do Ars Occulta, com o modelo do ModelGoblinClothes
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.GoblinClothesRenderer.PEITO,
                net.thaumcraft.occulta.client.GoblinClothesRenderer::peito);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.GoblinClothesRenderer.PERNAS,
                net.thaumcraft.occulta.client.GoblinClothesRenderer::pernas);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(
                net.thaumcraft.occulta.client.GoblinClothesRenderer::new,
                net.thaumcraft.occulta.OccultaItems.KOBOLDITE_HELM,
                net.thaumcraft.occulta.OccultaItems.MOGS_QUIVER,
                net.thaumcraft.occulta.OccultaItems.GULGS_GURDLE);

        // as roupas de caçador do Ars Occulta, com o modelo do ModelHunterClothes
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.HunterClothesRenderer.PEITO,
                net.thaumcraft.occulta.client.HunterClothesRenderer::peito);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.occulta.client.HunterClothesRenderer.PERNAS,
                net.thaumcraft.occulta.client.HunterClothesRenderer::pernas);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(
                net.thaumcraft.occulta.client.HunterClothesRenderer::new,
                net.thaumcraft.occulta.OccultaItems.HUNTER_HAT,
                net.thaumcraft.occulta.OccultaItems.HUNTER_COAT,
                net.thaumcraft.occulta.OccultaItems.HUNTER_LEGS,
                net.thaumcraft.occulta.OccultaItems.HUNTER_BOOTS,
                net.thaumcraft.occulta.OccultaItems.SILVERED_HUNTER_HAT,
                net.thaumcraft.occulta.OccultaItems.SILVERED_HUNTER_COAT,
                net.thaumcraft.occulta.OccultaItems.SILVERED_HUNTER_LEGS,
                net.thaumcraft.occulta.OccultaItems.SILVERED_HUNTER_BOOTS,
                net.thaumcraft.occulta.OccultaItems.GARLICKED_HUNTER_HAT,
                net.thaumcraft.occulta.OccultaItems.GARLICKED_HUNTER_COAT,
                net.thaumcraft.occulta.OccultaItems.GARLICKED_HUNTER_LEGS,
                net.thaumcraft.occulta.OccultaItems.GARLICKED_HUNTER_BOOTS);
        // a armadura de fortaleza, com o modelo do ModelFortressArmor
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.FortressArmorRenderer.LAYER,
                net.thaumcraft.client.render.model.FortressArmorModel::createLayer);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(net.thaumcraft.client.render.FortressArmorRenderer::new,
                net.thaumcraft.registry.TCItems.FORTRESS_HELMET, net.thaumcraft.registry.TCItems.FORTRESS_CHESTPLATE,
                net.thaumcraft.registry.TCItems.FORTRESS_LEGGINGS);
        // as duas do Maleficium: o mesmo modelo, com a folha de cada uma
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(
                context -> new net.thaumcraft.client.render.FortressArmorRenderer(context,
                        Thaumcraft.id("textures/models/void_fortress_armor.png")),
                net.thaumcraft.maleficium.MaleficiumItems.VOID_FORTRESS_HELMET,
                net.thaumcraft.maleficium.MaleficiumItems.VOID_FORTRESS_CHESTPLATE,
                net.thaumcraft.maleficium.MaleficiumItems.VOID_FORTRESS_LEGGINGS);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(
                context -> new net.thaumcraft.client.render.FortressArmorRenderer(context,
                        Thaumcraft.id("textures/models/shadow_fortress_armor.png")),
                net.thaumcraft.maleficium.MaleficiumItems.SHADOW_FORTRESS_HELMET,
                net.thaumcraft.maleficium.MaleficiumItems.SHADOW_FORTRESS_CHESTPLATE,
                net.thaumcraft.maleficium.MaleficiumItems.SHADOW_FORTRESS_LEGGINGS);
        // o arreio taumostático, com o ModelHoverHarness
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.HoverHarnessRenderer.LAYER,
                net.thaumcraft.client.render.HoverHarnessRenderer::createLayer);
        net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(net.thaumcraft.client.render.HoverHarnessRenderer::new,
                net.thaumcraft.registry.TCItems.HOVER_HARNESS);
        // o golem, com a pele da matéria de que ele é feito
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.GolemRenderer.LAYER,
                net.thaumcraft.client.render.GolemModel::createBodyLayer);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.GolemRenderer.DAMAGE,
                net.thaumcraft.client.render.GolemModel::createBodyLayer);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.GolemRenderer.ACCESSORIES,
                net.thaumcraft.client.render.GolemAccessoriesModel::createLayer);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.GOLEM_BOBBER,
                net.thaumcraft.client.render.GolemBobberRenderer::new);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.DART,
                net.thaumcraft.client.render.DartRenderer::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.GOLEM,
                net.thaumcraft.client.gui.GolemScreen::new);
        // o baú itinerante
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.TrunkRenderer.LAYER, net.thaumcraft.client.render.TrunkRenderer.Model::createLayer);
        net.minecraft.client.renderer.entity.EntityRenderers.register(net.thaumcraft.registry.TCEntities.TRAVELING_TRUNK,
                net.thaumcraft.client.render.TrunkRenderer::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.TRUNK,
                net.thaumcraft.client.gui.TrunkScreen::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("traveling_trunk"), net.thaumcraft.client.render.TrunkRenderer.Unbaked.CODEC);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.FLUX_SCRUBBER, net.thaumcraft.client.render.FluxScrubberRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("flux_scrubber"), net.thaumcraft.client.render.FluxScrubberRenderer.Unbaked.CODEC);
        // o anel eldritch: o altar e o capstone (a mesma peça, texturas diferentes) e o obelisco
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ELDRITCH_ALTAR, net.thaumcraft.client.render.EldritchCapRenderer.altar());
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ELDRITCH_CAP, net.thaumcraft.client.render.EldritchCapRenderer.cap());
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ELDRITCH_OBELISK, net.thaumcraft.client.render.EldritchObeliskRenderer::new);
        net.thaumcraft.block.entity.eldritch.EldritchObeliskBlockEntity.ObeliskFx.client = (level, x, y, z, target) ->
                net.thaumcraft.client.fx.Wisp.fx4(x, y, z, target, 5, true, 1.0f);
        // o estandarte, no mundo e na mão
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.BANNER, net.thaumcraft.client.render.BannerRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("banner"), net.thaumcraft.client.render.BannerRenderer.Unbaked.CODEC);
        // e o do Magia Naturalis, que é o mesmo estandarte com a figura do ramo
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.naturalis.NaturalisBlocks.BANNER_ENTITY, net.thaumcraft.client.render.BannerRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.GOLEM,
                net.thaumcraft.client.render.GolemRenderer::new);
        // as criaturas: os zumbis, o fogo-fátuo e o morcego de fogo
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.BRAINY_ZOMBIE, net.thaumcraft.client.render.BrainyZombieRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.GIANT_BRAINY_ZOMBIE, net.thaumcraft.client.render.BrainyZombieRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.WISP, net.thaumcraft.client.render.WispRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.FireBatRenderer.LAYER, net.thaumcraft.client.render.FireBatModel::createBodyLayer);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.FIREBAT, net.thaumcraft.client.render.FireBatRenderer::new);
        // o pech, a rajada dele (que é só os fogos-fátuos) e a tela de troca
        net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(
                net.thaumcraft.client.render.PechRenderer.LAYER, net.thaumcraft.client.render.PechModel::createBodyLayer);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.PECH, net.thaumcraft.client.render.PechRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.PECH_BLAST, net.minecraft.client.renderer.entity.NoopRenderer::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.PECH,
                net.thaumcraft.client.gui.PechScreen::new);
        // o nó de aura é uma nuvem de bolhas, e quem a pinta é este desenhista
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.NODE, net.thaumcraft.client.render.NodeRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("wand"), net.thaumcraft.client.render.WandRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("alembic"), net.thaumcraft.client.render.AlembicItemRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("obelisk"), net.thaumcraft.client.render.ObeliskItemRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("essence_conduit"), net.thaumcraft.client.render.EssenceConduitItemRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("black_aurem"), net.thaumcraft.client.render.BlackAuremItemRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("celestial_prism"), net.thaumcraft.client.render.CelestialPrismItemRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("calefactor"), net.thaumcraft.client.render.CalefactorItemRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("arcane_reconstructor"), net.thaumcraft.client.render.ArcaneReconstructorItemRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("statue_of_worship"),
                net.thaumcraft.occulta.client.StatueOfWorshipItemRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("tube_valve"), net.thaumcraft.client.render.TubeValveItemRenderer.Unbaked.CODEC);

        // o que os Óculos da Revelação mostram no recipiente na mira
        net.thaumcraft.client.render.GogglesOverlay.init();
        // o vapor do cano que sangra, com os tufos de fumaça do próprio mod
        net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance().register(
                net.thaumcraft.registry.TCParticles.VENT, net.thaumcraft.client.particle.VentParticle.Provider::new);
        net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance().register(
                net.thaumcraft.registry.TCParticles.SPELL,
                net.thaumcraft.client.particle.SpellParticle.Provider::new);
        net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance().register(
                net.thaumcraft.registry.TCParticles.VENT_LARGE, sprites -> new net.thaumcraft.client.particle.VentParticle.Provider(sprites, 2.0f));

        // o jarro mostra o que guarda: a névoa na cor do aspecto e, com rótulo, o símbolo dele na frente
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.JAR, net.thaumcraft.client.render.JarRenderer::new);
        // o tubo mostra a essência correndo por dentro dele
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.TUBE, net.thaumcraft.client.render.TubeRenderer::new);
        // e a valvula, cujo manipulo gira e rosqueia conforme abre e fecha
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.TUBE_VALVE,
                net.thaumcraft.client.render.TubeValveRenderer::new);
        // e o alambique, que é de metal fechado, só se lê com os Óculos da Revelação
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ALEMBIC,
                net.thaumcraft.client.render.AlembicRenderer::new);

        // o pedestal mostra o que segura: pairando um dedo acima do prato e girando devagar
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.PEDESTAL,
                net.thaumcraft.client.render.PedestalRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.CRUCIBLE, net.thaumcraft.client.render.CrucibleRenderer::new);
        // as variantes do tubo: o estreito se desenha como o tubo; o de mão única e o tampão têm anéis
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.TUBE_RESTRICT,
                context -> (net.minecraft.client.renderer.blockentity.BlockEntityRenderer) new net.thaumcraft.client.render.TubeRenderer(context));
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.TUBE_FILTER, net.thaumcraft.client.render.TubeFilterRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.TUBE_ONEWAY, net.thaumcraft.client.render.TubeVariantRenderers.Oneway::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.TUBE_BUFFER, net.thaumcraft.client.render.TubeVariantRenderers.Buffer::new);
        // o buraco do Buraco Portátil: as paredes de estrelas e as faíscas das quinas
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.HOLE, net.thaumcraft.client.render.HoleRenderer::new);
        // o vidro dos espelhos: prateado sem par, o céu de estrelas com par
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.MIRROR, net.thaumcraft.client.render.MirrorRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ESSENTIA_MIRROR, net.thaumcraft.client.render.MirrorRenderer::new);
        // a fornalha alquímica avançada (o modelo inteiro sai do meio) e o reservatório de essência
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ADVANCED_ALCHEMICAL_FURNACE, net.thaumcraft.client.render.AdvancedAlchemicalFurnaceRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ESSENTIA_RESERVOIR, net.thaumcraft.client.render.EssentiaReservoirRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.THAUMATORIUM, net.thaumcraft.client.render.ThaumatoriumRenderer::new);
        net.thaumcraft.block.AdvancedAlchemicalFurnaceBlock.clientEffects = (level, x, y, z, size) ->
                net.thaumcraft.client.fx.SlimyBubble.spawn(x, y, z, size, net.thaumcraft.client.fx.SlimyBubble.purple(level.getRandom()), level.getRandom());
        // a tabela de aspectos que o servidor montou; no jogo de um jogador só, o servidor é esta mesma máquina
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.ObjectAspectsSync.TYPE, (payload, context) -> context.client().execute(() -> {
                    if (!context.client().hasSingleplayerServer()) {
                        net.thaumcraft.api.aspects.ObjectAspects.accept(payload.table());
                    }
                }));
        // as pedras de pavimento: a faísca verde da de Viagem e as runas da de Proteção
        net.thaumcraft.block.PavingStoneBlock.clientEffects = new net.thaumcraft.block.PavingStoneBlock.ClientEffects() {
            @Override
            public void sparkle(net.minecraft.core.BlockPos pos, int colour, int count) {
                net.thaumcraft.client.fx.GenericFx.blockSparkle(pos.getX(), pos.getY(), pos.getZ(), colour, count);
            }

            @Override
            public void runes(net.minecraft.core.BlockPos pos, double y, float r, float g, float b, int duration, float gravity) {
                net.thaumcraft.client.fx.BlockRunes.spawn(pos.getX(), y, pos.getZ(), r, g, b, duration, gravity);
            }
        };
        // as mesas do ModelArcaneWorkbench: a bancada arcana (com a varinha deitada) e o item de cada mesa
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ARCANE_WORKBENCH, net.thaumcraft.client.render.ArcaneWorkbenchRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("workbench"), net.thaumcraft.client.render.WorkbenchModel.Unbaked.CODEC);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.DECONSTRUCTION_TABLE, net.thaumcraft.client.render.DeconstructionTableRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ETHEREAL_BLOOM, net.thaumcraft.client.render.EtherealBloomRenderer::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.DECONSTRUCTION_TABLE,
                net.thaumcraft.client.gui.DeconstructionTableScreen::new);
        // os fluidos (o purificante e a morte líquida), as bolhas deles e a tela do spa arcano
        net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry.register(net.thaumcraft.registry.TCFluids.PURIFYING,
                net.thaumcraft.registry.TCFluids.PURIFYING_FLOWING, new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                        new net.minecraft.client.resources.model.sprite.Material(Thaumcraft.id("block/fluidpure"), true),
                        new net.minecraft.client.resources.model.sprite.Material(Thaumcraft.id("block/fluidpure"), true), null, null));
        net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry.register(net.thaumcraft.registry.TCFluids.DEATH,
                net.thaumcraft.registry.TCFluids.DEATH_FLOWING, new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                        new net.minecraft.client.resources.model.sprite.Material(Thaumcraft.id("block/fluiddeath"), true),
                        new net.minecraft.client.resources.model.sprite.Material(Thaumcraft.id("block/fluiddeath"), true), null, null));
        net.thaumcraft.fluid.ThaumFluid.clientEffects = new net.thaumcraft.fluid.ThaumFluid.ClientEffects() {
            @Override
            public void purifying(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int meta, net.minecraft.util.RandomSource random) {
                net.thaumcraft.client.fx.Bubble.spawn(pos.getX() + random.nextFloat(), pos.getY() + 0.125f * (8 - meta),
                        pos.getZ() + random.nextFloat(), 1.0f, 1.0f, 1.0f, 0.25f, 0, random);
            }

            @Override
            public void death(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int meta, net.minecraft.util.RandomSource random) {
                float h = random.nextFloat() * 0.075f;
                int red = (int) ((0.3f - random.nextFloat() * 0.1f) * 255), blue = (int) ((0.4f + random.nextFloat() * 0.1f) * 255);
                net.thaumcraft.client.fx.SlimyBubble.spawn(pos.getX() + random.nextFloat(), pos.getY() + 0.1f + 0.225f * meta,
                        pos.getZ() + random.nextFloat(), 0.075f + h, 0xCC000000 | red << 16 | blue, random);
            }
        };
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.ARCANE_SPA,
                net.thaumcraft.client.gui.ArcaneSpaScreen::new);
        // os jarros especiais: o cérebro na salmoura e o nó preso (o desenhista do nó, um tanto mais baixo)
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.BRAIN_JAR, net.thaumcraft.client.render.SpecialJarRenderers.Brain::new);
        registerNodeJar();
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("special_jar"), net.thaumcraft.client.render.SpecialJarRenderers.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("research_table"), net.thaumcraft.client.render.ResearchTableRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("fortress_blade"), net.thaumcraft.client.render.FortressBladeRenderer.Unbaked.CODEC);
        net.thaumcraft.block.NodeJarBlock.clientEffects = pos -> {
            for (int yy = -1; yy < 3; yy++) for (int xx = -1; xx < 2; xx++) for (int zz = -1; zz < 2; zz++) {
                net.thaumcraft.client.fx.GenericFx.blockSparkle(pos.getX() + xx, pos.getY() + yy, pos.getZ() + zz, -9999, 5);
            }
        };
        // o pedestal de recarga: a varinha girando em cima e a linha até o nó de que bebe
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.WAND_PEDESTAL, net.thaumcraft.client.render.WandPedestalRenderer::new);
        // a broca arcana: a broca e a base com os modelos do original, a tela, o facho e as migalhas
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ARCANE_BORE, net.thaumcraft.client.render.ArcaneBoreRenderers.Bore::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ARCANE_BORE_BASE, net.thaumcraft.client.render.ArcaneBoreRenderers.Base::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("arcane_bore"), net.thaumcraft.client.render.ArcaneBoreRenderers.Unbaked.CODEC);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.ARCANE_BORE,
                net.thaumcraft.client.gui.ArcaneBoreScreen::new);
        net.thaumcraft.block.entity.ArcaneBoreBlockEntity.clientEffects = new net.thaumcraft.block.entity.ArcaneBoreBlockEntity.ClientEffects() {
            @Override
            public Object beam(net.minecraft.world.level.Level level, double px, double py, double pz, double tx, double ty, double tz,
                               int type, int colour, boolean reverse, float endMod, Object old, int impact) {
                return net.thaumcraft.client.fx.BoreFx.beam(level, px, py, pz, tx, ty, tz, type, colour, reverse, endMod, old, impact);
            }

            @Override
            public void digFx(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos from, net.minecraft.core.BlockPos to,
                              net.minecraft.world.level.block.state.BlockState state) {
                net.thaumcraft.client.fx.BoreFx.dig(level, from, to, state);
            }
        };
        // o manipulador focal: a mesa com o foco girando em cima, a tela e as estrelinhas de quando trabalha
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.FOCAL_MANIPULATOR, net.thaumcraft.client.render.FocalManipulatorRenderer::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.FOCAL_MANIPULATOR,
                net.thaumcraft.client.gui.FocalManipulatorScreen::new);
        net.thaumcraft.block.entity.FocalManipulatorBlockEntity.clientEffects = (level, pos) -> {
            var r = level.getRandom();
            net.thaumcraft.client.fx.ThaumFx.add(new net.thaumcraft.client.fx.GenericFx(
                    pos.getX() + 0.5 + (r.nextFloat() - r.nextFloat()) * 0.3f, pos.getY() + 1.25 + (r.nextFloat() - r.nextFloat()) * 0.3f,
                    pos.getZ() + 0.5 + (r.nextFloat() - r.nextFloat()) * 0.3f, 0.0, 0.0, 0.0, 0.5f + r.nextFloat() * 0.4f,
                    1.0f - r.nextFloat() * 0.4f, 1.0f - r.nextFloat() * 0.4f, 0.8f, false, 112, 9, 1, 6 + r.nextInt(5), 0,
                    0.7f + r.nextFloat() * 0.4f));
        };
        // o fole, com o modelo do original, no chão e na mão
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.BELLOWS, net.thaumcraft.client.render.BellowsRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("bellows"), net.thaumcraft.client.render.BellowsRenderer.Unbaked.CODEC);
        // os minérios e cristais: a veia da pedra infundida na cor do aspecto, o aglomerado de cristal e a faísca dele
        int[] veins = {16777086, 16727041, 37119, 40960, 15650047, 5592439};
        int vein = 0;
        for (var stone : net.thaumcraft.registry.TCBlocks.INFUSED_STONE.values()) {
            net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                    java.util.List.of(net.minecraft.client.color.block.BlockTintSources.constant(0xFF000000 | veins[vein++])), stone);
        }
        // as velas: o corpo e os pingos na cor de cada uma (o colorMultiplier do BlockCandle); o pavio sem tinta
        for (int i = 0; i < net.thaumcraft.registry.TCBlocks.CANDLE_COLOURS.length; i++) {
            net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                    java.util.List.of(net.minecraft.client.color.block.BlockTintSources.constant(0xFF000000 | net.thaumcraft.registry.TCBlocks.CANDLE_TINTS[i])),
                    net.thaumcraft.registry.TCBlocks.TALLOW_CANDLES.get(net.thaumcraft.registry.TCBlocks.CANDLE_COLOURS[i]));
        }
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.CRYSTAL_CLUSTER, net.thaumcraft.client.render.CrystalClusterRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("crystal_cluster"), net.thaumcraft.client.render.CrystalClusterRenderer.Unbaked.CODEC);
        net.thaumcraft.block.CrystalClusterBlock.clientEffects = (level, pos, colour, random) ->
                net.thaumcraft.client.fx.Spark.spawn(new net.minecraft.world.phys.Vec3(pos.getX() + 0.3 + random.nextFloat() * 0.4,
                        pos.getY() + 0.3 + random.nextFloat() * 0.4, pos.getZ() + 0.3 + random.nextFloat() * 0.4),
                        0.2f + random.nextFloat() * 0.1f, 0xCC000000 | colour, random);
        // a rede de vis: estabilizadores, transdutor, nó energizado, relés e carregador
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.NODE_STABILIZER, net.thaumcraft.client.render.NodeStabilizerRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.NODE_CONVERTER, net.thaumcraft.client.render.NodeConverterRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ENERGIZED_NODE, net.thaumcraft.client.render.EnergizedNodeRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.VIS_RELAY, context -> new net.thaumcraft.client.render.VisRelayRenderer<>(context));
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.WORKBENCH_CHARGER, context -> new net.thaumcraft.client.render.VisRelayRenderer<>(context));
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("node_stabilizer"), net.thaumcraft.client.render.NodeStabilizerRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("node_converter"), net.thaumcraft.client.render.NodeConverterRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("vis_relay"), net.thaumcraft.client.render.VisRelayRenderer.Unbaked.CODEC);
        // a alquimia: a centrífuga, o cristalizador e a cor da essência cristalizada
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.CENTRIFUGE, net.thaumcraft.client.render.CentrifugeRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("centrifuge"), net.thaumcraft.client.render.CentrifugeRenderer.Unbaked.CODEC);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ESSENTIA_CRYSTALIZER, net.thaumcraft.client.render.EssentiaCrystalizerRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("essentia_crystalizer"), net.thaumcraft.client.render.EssentiaCrystalizerRenderer.Unbaked.CODEC);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("essentia_reservoir"), net.thaumcraft.client.render.EssentiaReservoirRenderer.Unbaked.CODEC);
        net.thaumcraft.client.render.AspectTint.register();
        net.thaumcraft.client.render.SinisterActive.register();
        // a tecla de trocar foco, com o menu radial, e a tela da bolsa de focos
        net.thaumcraft.client.FocusRadial.init();
        // a Pressa nas botas: o empurrão é do lado de quem anda
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            if (minecraft.player != null && !minecraft.isPaused()) net.thaumcraft.event.Enchantments.haste(minecraft.player);
        });
        // o arquiteto: a tecla G e a prévia da área
        net.thaumcraft.client.ArchitectKey.init();
        net.thaumcraft.client.render.ArchitectOverlay.init();
        // as casas de amuleto, anel e cinto do Baubles
        net.thaumcraft.client.BaublesClient.init();
        net.thaumcraft.client.RunicHud.init();
        net.thaumcraft.client.HoverClient.init();
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.HOVER_HARNESS,
                net.thaumcraft.client.gui.HoverHarnessScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.FOCUS_POUCH,
                net.thaumcraft.client.gui.FocusPouchScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.HAND_MIRROR,
                net.thaumcraft.client.gui.HandMirrorScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(net.thaumcraft.registry.TCMenus.THAUMATORIUM,
                net.thaumcraft.client.gui.ThaumatoriumScreen::new);
        // as botas do viajante: o empurrão de quem anda é do lado de quem joga
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            var player = client.player;
            if (player != null && !client.isPaused()
                    && player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).getItem() instanceof net.thaumcraft.item.TravellerBootsItem) {
                net.thaumcraft.item.TravellerBootsItem.tickWorn(player);
            }
            // e as do caminhante do vazio, do Maleficium
            if (player != null && !client.isPaused()) net.thaumcraft.maleficium.MaleficiumEvents.clientTick(player);
        });
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.HUNGRY_CHEST, net.thaumcraft.client.render.HungryChestRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("hungry_chest"), net.thaumcraft.client.render.HungryChestRenderer.Unbaked.CODEC);
        // o levitador: o brilho de dentro, verde da terra em cima e roxo dos lados, e a faísca que sobe dele
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                java.util.List.of(net.minecraft.client.color.block.BlockTintSources.constant(0xFF00A000),
                        net.minecraft.client.color.block.BlockTintSources.constant(0xFFDD11FF)),
                net.thaumcraft.registry.TCBlocks.LEVITATOR);
        net.thaumcraft.block.LevitatorBlock.clientEffects = (x, y, z, random) ->
                net.thaumcraft.client.fx.Sparkle.spawn(random, x, y, z, 1.0f, 3, -0.3f);
        net.thaumcraft.block.entity.LevitatorBlockEntity.sneaking = player -> player.isShiftKeyDown();
        // as lâmpadas: o corpo é bloco comum, e o bocal que as prende vem do desenhista
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.ARCANE_LAMP, net.thaumcraft.client.render.ArcaneLampRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.GROWTH_LAMP, net.thaumcraft.client.render.ArcaneLampRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.FERTILITY_LAMP, net.thaumcraft.client.render.ArcaneLampRenderer::new);
        net.thaumcraft.item.CrystalEssenceItem.known = aspect -> {
            var player = net.minecraft.client.Minecraft.getInstance().player;
            return player == null || net.thaumcraft.research.Knowledges.of(player).hasDiscovered(aspect);
        };
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.INFUSION_MATRIX, net.thaumcraft.client.render.InfusionMatrixRenderer::new);
        SpecialModelRenderers.ID_MAPPER.put(Thaumcraft.id("infusion_matrix"), net.thaumcraft.client.render.InfusionMatrixRenderer.Unbaked.CODEC);
        // os pilares do altar de infusão, com o modelo do original
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.INFUSION_PILLAR, net.thaumcraft.client.render.InfusionPillarRenderer::new);
        // o bloco protegido, com o bloco guardado e as runas do foco de Proteção; e o escudo que acende na batida
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.WARDED, net.thaumcraft.client.render.WardedRenderer::new);
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
                net.thaumcraft.client.fx.BlockWardFx::clientTick);
        net.thaumcraft.block.entity.HoleBlockEntity.clientEffects = net.thaumcraft.client.render.HoleRenderer::sparkles;
        // a mesa de pesquisa: o desenhista da mesa inteira e a tela do tabuleiro
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.RESEARCH_TABLE, net.thaumcraft.client.render.ResearchTableRenderer::new);
        net.minecraft.client.gui.screens.MenuScreens.register(
                net.thaumcraft.registry.TCMenus.RESEARCH_TABLE, net.thaumcraft.client.gui.ResearchTableScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(
                net.thaumcraft.registry.TCMenus.ARCANE_WORKBENCH,
                net.thaumcraft.client.gui.ArcaneWorkbenchScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(
                net.thaumcraft.registry.TCMenus.ALCHEMICAL_FURNACE,
                net.thaumcraft.client.gui.AlchemicalFurnaceScreen::new);
        // a mácula vem cinza na textura, como no original: o solo e as fibras pegam a cor do capim do lugar (a média
        // dos nove em volta, que no bioma maculado é 0x6D40C9)
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                java.util.List.of(net.minecraft.client.color.block.BlockTintSources.grass()),
                net.thaumcraft.registry.TCBlocks.TAINT_SOIL,
                net.thaumcraft.registry.TCBlocks.TAINT_FIBRES);
        net.thaumcraft.client.render.TaintFibreModel.init();
        TaintClient.init();
        CrucibleClient.init();
        net.thaumcraft.client.render.FluxModel.init();
        // as bolhas da gosma de fluxo: o FXBubble na cor de sempre (rosa), quase transparente, na altura da gosma
        net.thaumcraft.block.FluxGooBlock.clientEffects = (level, pos, meta) -> {
            var random = level.getRandom();
            net.thaumcraft.client.fx.Bubble.spawn(pos.getX() + random.nextFloat(), pos.getY() + 0.125f * meta, pos.getZ() + random.nextFloat(),
                    1.0f, 0.0f, 0.5f, 0.25f, 0, random);
        };
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                net.thaumcraft.registry.TCEntities.FALLING_TAINT, net.thaumcraft.client.render.FallingTaintRenderer::new);
        net.thaumcraft.entity.FallingTaintEntity.landEffect = net.thaumcraft.client.fx.TaintFx::land;
        net.thaumcraft.block.TaintBlock.clientDrip = (level, x, y, z) -> {
            if (level instanceof net.minecraft.client.multiplayer.ClientLevel client) net.thaumcraft.client.fx.TaintFx.droplet(client, x, y, z, 0.3f, 0.1f, 0.8f);
        };
        // as folhas das árvores mágicas: a da grande-madeira pega o verde da folhagem do lugar, a do
        // pinheiro-de-prata tem o cinza-azulado fixo do original, 8952234
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                java.util.List.of(net.minecraft.client.color.block.BlockTintSources.foliage()),
                net.thaumcraft.registry.TCBlocks.GREATWOOD_LEAVES);
        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                java.util.List.of(net.minecraft.client.color.block.BlockTintSources.constant(
                        0xFF000000 | net.thaumcraft.block.MagicalLeavesBlock.SILVERWOOD_COLOR)),
                net.thaumcraft.registry.TCBlocks.SILVERWOOD_LEAVES);
        // e a faísca que as do pinheiro soltam de vez em quando: o sparkle de tamanho dois e cor sete
        net.thaumcraft.block.MagicalLeavesBlock.clientEffects = (level, pos, random) ->
                net.thaumcraft.client.fx.Sparkle.spawn(random,
                        pos.getX() + 0.5f + random.nextFloat() - random.nextFloat(),
                        pos.getY() + 0.5f + random.nextFloat() - random.nextFloat(),
                        pos.getZ() + 0.5f + random.nextFloat() - random.nextFloat(), 2.0f, 7, 0.0f);
        // o vidro protegido emendado
        net.thaumcraft.client.render.WardedGlassModel.init();
        // a fornalha infernal: as paredes que formam o desenho grande de cada face, as faíscas de quando ela se forma
        // e a lava que espirra pela boca
        net.thaumcraft.client.render.InfernalFurnaceModel.init();
        net.thaumcraft.block.InfernalFurnaceBlock.clientEffects = (level, pos) ->
                net.thaumcraft.client.fx.GenericFx.blockSparkle(pos.getX(), pos.getY(), pos.getZ(), 0xFF6600, 5);
        net.thaumcraft.block.entity.InfernalFurnaceBlockEntity.clientEffects = (level, pos, fx, fz) -> {
            var random = level.getRandom();
            level.addParticle(net.minecraft.core.particles.ParticleTypes.LAVA,
                    pos.getX() + 0.5 + (random.nextFloat() - random.nextFloat()) * 0.3 + fx,
                    pos.getY() + 0.3,
                    pos.getZ() + 0.5 + (random.nextFloat() - random.nextFloat()) * 0.3 + fz, 0.0, 0.0, 0.0);
        };
        net.thaumcraft.block.ShimmerleafBlock.clientEffects = net.thaumcraft.client.fx.Wisp::colored;
        // o cogumelo-vis: a chaminha roxa que encolhe e cai
        net.thaumcraft.block.VishroomBlock.clientEffects = (x, y, z) ->
                net.thaumcraft.client.fx.Wisp.coloredFalling(x, y, z, 0.1f, 0.5f, 0.3f, 0.8f, true, 0.015f);
        // a vagem de mana: a casca e o miolo que brilha
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.MANA_POD, net.thaumcraft.client.render.ManaPodRenderer::new);
        // o Nitor é um orbe de luz, e não um desenho chapado
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.thaumcraft.registry.TCBlockEntities.NITOR,
                net.thaumcraft.client.render.NitorRenderer::new);
        // as marcas do sino do golem, que só aparecem com o sino na mão
        net.thaumcraft.client.render.MarkerOverlay.init();

        AspectTooltip.init();
        WandHud.init();
        // o Thaumonomicon abre o mapa das pesquisas, e nada disso encosta no lado do servidor
        net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((player, level, hand) -> {
            if (!level.isClientSide() || !player.getItemInHand(hand).is(net.thaumcraft.registry.TCItems.THAUMONOMICON)) {
                return net.minecraft.world.InteractionResult.PASS;
            }
            net.minecraft.client.Minecraft.getInstance().setScreenAndShow(
                    new net.thaumcraft.client.gui.ThaumonomiconScreen());
            return net.minecraft.world.InteractionResult.SUCCESS;
        });
        // a broca arcana: o bloco da vez e o som do bloco que saiu
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.BoreDig.TYPE, (payload, context) -> context.client().execute(() -> {
                    var level = context.client().level;
                    if (level != null && level.getBlockEntity(payload.pos()) instanceof net.thaumcraft.block.entity.ArcaneBoreBlockEntity bore) {
                        bore.boreEvent(payload.id(), payload.param());
                    }
                }));
        // o resumo do exame chega do servidor e vai para o canto da tela
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.BlockSparkle.TYPE, (payload, context) -> context.client().execute(() ->
                        net.thaumcraft.client.fx.GenericFx.blockSparkle(payload.pos().getX(), payload.pos().getY(),
                                payload.pos().getZ(), payload.colour(), 1)));
        // o choque do fogo-fátuo: o bolt de uma criatura na outra (do pé de quem dá até o peito de quem leva)
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.EntityZap.TYPE, (payload, context) -> context.client().execute(() -> {
                    var level = context.client().level;
                    if (level == null) return;
                    var source = level.getEntity(payload.source());
                    var target = level.getEntity(payload.target());
                    if (source == null || target == null) return;
                    net.thaumcraft.client.fx.LightningBolt bolt = new net.thaumcraft.client.fx.LightningBolt(source.getX(), source.getY(), source.getZ(),
                            target.getX(), target.getY() + target.getEyeHeight() - 0.7, target.getZ(), level.getRandom().nextLong(), 3, 0.4f, 4);
                    bolt.defaultFractal();
                    bolt.setType(0);
                    bolt.finalizeBolt();
                }));
        // o raio de um nó a outro: o nodeBolt de tipo 0 e o estalo baixinho
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.BlockZap.TYPE, (payload, context) -> context.client().execute(() -> {
                    var level = context.client().level;
                    if (level == null) return;
                    net.thaumcraft.client.fx.LightningBolt bolt = new net.thaumcraft.client.fx.LightningBolt(payload.from().x, payload.from().y,
                            payload.from().z, payload.to().x, payload.to().y, payload.to().z, level.getRandom().nextLong(), 10, 4.0f, 5);
                    bolt.defaultFractal();
                    bolt.setType(0);
                    bolt.finalizeBolt();
                    level.playLocalSound(payload.from().x, payload.from().y, payload.from().z, net.thaumcraft.registry.TCSounds.ZAP.value(),
                            net.minecraft.sounds.SoundSource.BLOCKS, 0.1f, 1.0f + level.getRandom().nextFloat() * 0.2f, false);
                }));
        // a matriz de infusão: as runas do pedestal, as migalhas que ela puxa, a experiência e os raios da instabilidade
        net.thaumcraft.block.entity.InfusionMatrixBlockEntity.clientEffects = new net.thaumcraft.block.entity.InfusionMatrixBlockEntity.ClientEffects() {
            @Override
            public void runes(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pedestal, float r, float g, float b) {
                net.thaumcraft.client.fx.BlockRunes.spawn(pedestal.getX(), pedestal.getY(), pedestal.getZ(), r, g, b, 25, -0.03f);
            }

            @Override
            public void pedestal(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pedestal, net.minecraft.core.BlockPos matrix,
                                 net.minecraft.world.item.ItemStack stack) {
                if (level instanceof net.minecraft.client.multiplayer.ClientLevel client) {
                    net.thaumcraft.client.fx.InfusionFx.fromPedestal(client, pedestal, matrix, stack);
                }
            }

            @Override
            public void experience(net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity from, net.minecraft.core.BlockPos matrix) {
                var random = level.getRandom();
                for (int a = 0; a < 4; a++) {
                    net.thaumcraft.client.fx.InfusionFx.experience(from.getX() + (random.nextFloat() - random.nextFloat()) * from.getBbWidth(),
                            from.getBoundingBox().minY + random.nextFloat() * from.getBbHeight(),
                            from.getZ() + (random.nextFloat() - random.nextFloat()) * from.getBbWidth(), matrix, random);
                }
            }

            @Override
            public void bolt(net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to) {
                NodeClient.nodeBolt(from, to);
            }
        };
        net.thaumcraft.block.PedestalBlock.clientEffects = (pos, colour, count) ->
                net.thaumcraft.client.fx.GenericFx.blockSparkle(pos.getX(), pos.getY(), pos.getZ(), colour, count);
        // os avisos do canto: o PacketAspectDiscovery, o PacketAspectPool e o PacketWarpMessage
        PlayerNotifications.init();
        // as runas do thaumômetro enquanto ele lê (o blockRunes do doScan)
        net.thaumcraft.item.ThaumometerItem.runes = (level, target) -> net.thaumcraft.client.fx.BlockRunes.spawn(
                target.x(), target.y(), target.z(), 0.3f + level.getRandom().nextFloat() * 0.7f, 0.0f,
                0.3f + level.getRandom().nextFloat() * 0.7f, target.runes(), 0.03f);
        // a distorção na tela: a vinheta, a névoa e os filtros das poções; e as bolhas do sabão
        WarpClient.init();
        ResearchPopup.init();
        // as ferramentas mágicas: faíscas, bolhas, a varredura de minérios da picareta e o redemoinho da espada
        net.thaumcraft.item.ToolFx.client = new net.thaumcraft.item.ToolFx.Client() {
            @Override
            public void sparkle(net.minecraft.core.BlockPos pos, int colour, int count) {
                net.thaumcraft.client.fx.GenericFx.blockSparkle(pos.getX(), pos.getY(), pos.getZ(), colour, count);
            }

            @Override
            public void bubble(net.minecraft.world.level.Level level, double x, double y, double z, float r, float g, float b) {
                net.thaumcraft.client.fx.Bubble.spawn(x, y, z, r, g, b, 1.0f, 1, level.getRandom());
            }

            @Override
            public void oreScan(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
                net.thaumcraft.client.fx.OreScan.start(level, pos);
            }

            @Override
            public void smokeSpiral(net.minecraft.world.level.Level level, double x, double y, double z, float radius, int start, int miny, int colour) {
                net.thaumcraft.client.fx.SmokeSpiral.spawn(x, y, z, radius, start, miny, colour, level.getRandom());
            }
        };
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.BlockBubble.TYPE, (payload, context) -> context.client().execute(() -> {
                    var level = context.client().level;
                    if (level == null) return;
                    var random = level.getRandom();
                    float r = (payload.colour() >> 16 & 255) / 255.0f, g = (payload.colour() >> 8 & 255) / 255.0f, b = (payload.colour() & 255) / 255.0f;
                    var p = payload.pos();
                    for (int a = 0; a < 2; a++) {
                        net.thaumcraft.client.fx.Bubble.spawn(p.getX(), p.getY() + random.nextFloat(), p.getZ() + random.nextFloat(), r, g, b, 1.0f, 1, random);
                        net.thaumcraft.client.fx.Bubble.spawn(p.getX() + 1, p.getY() + random.nextFloat(), p.getZ() + random.nextFloat(), r, g, b, 1.0f, 1, random);
                        net.thaumcraft.client.fx.Bubble.spawn(p.getX() + random.nextFloat(), p.getY() + random.nextFloat(), p.getZ(), r, g, b, 1.0f, 1, random);
                        net.thaumcraft.client.fx.Bubble.spawn(p.getX() + random.nextFloat(), p.getY() + random.nextFloat(), p.getZ() + 1, r, g, b, 1.0f, 1, random);
                    }
                }));
        net.thaumcraft.item.SanitySoapItem.clientEffects = (level, x, y, z, r, g, b) ->
                net.thaumcraft.client.fx.Bubble.spawn(x, y, z, r, g, b, 1.0f, 1, level.getRandom());
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.AspectDiscovery.TYPE, (payload, context) -> context.client().execute(() -> {
                    var aspect = net.thaumcraft.api.aspects.Aspect.of(payload.tag());
                    var player = context.client().player;
                    if (aspect == null || player == null) return;
                    String text = net.minecraft.network.chat.Component.translatable("tc.addaspectdiscovery", aspect.name()).getString();
                    PlayerNotifications.add("§6" + text, aspect);
                    player.playSound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, 0.2f, 0.5f + player.getRandom().nextFloat() * 0.2f);
                }));
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.Notice.TYPE, (payload, context) -> context.client().execute(() -> {
                    var text = payload.arg().isEmpty()
                            ? net.minecraft.network.chat.Component.translatable(payload.key())
                            : net.minecraft.network.chat.Component.translatable(payload.key(), net.minecraft.network.chat.Component.translatable(payload.arg()));
                    PlayerNotifications.add(text.getString());
                }));
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.AspectPool.TYPE, (payload, context) -> context.client().execute(() -> {
                    var aspect = net.thaumcraft.api.aspects.Aspect.of(payload.tag());
                    var player = context.client().player;
                    if (aspect == null || player == null || payload.amount() <= 0) return;
                    String text = net.minecraft.network.chat.Component.translatable("tc.addaspectpool", payload.amount(), aspect.name()).getString();
                    PlayerNotifications.add(text, aspect);
                    for (int a = 0; a < payload.amount(); a++) PlayerNotifications.addAspect(aspect);
                    if (System.currentTimeMillis() > lastPoolSound) {
                        player.playSound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, 0.1f, 0.9f + player.getRandom().nextFloat() * 0.2f);
                        lastPoolSound = System.currentTimeMillis() + 100L;
                    }
                }));
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.WarpMessage.TYPE, (payload, context) -> context.client().execute(() -> {
                    var player = context.client().player;
                    int data = payload.amount();
                    if (player == null || data == 0) return;
                    if (payload.kind() == net.thaumcraft.research.Warp.PERMANENT && data > 0) {
                        player.playSound(net.thaumcraft.registry.TCSounds.WHISPERS.value(), 0.5f, 1.0f);
                        PlayerNotifications.add(net.minecraft.network.chat.Component.translatable("tc.addwarp").getString());
                    } else if (payload.kind() == net.thaumcraft.research.Warp.STICKY) {
                        if (data > 0) player.playSound(net.thaumcraft.registry.TCSounds.WHISPERS.value(), 0.5f, 1.0f);
                        PlayerNotifications.add(net.minecraft.network.chat.Component.translatable(
                                data < 0 ? "tc.removewarpsticky" : "tc.addwarpsticky").getString());
                    } else if (payload.kind() == net.thaumcraft.research.Warp.TEMPORARY && data > 0) {
                        PlayerNotifications.add(net.minecraft.network.chat.Component.translatable("tc.addwarptemp").getString());
                    }
                }));
        // a essência vindo pelo ar (o sourceFX do EssentiaHandler) e o que a matriz de infusão puxa (o dela)
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.EssentiaSource.TYPE, (payload, context) -> context.client().execute(() ->
                        net.thaumcraft.client.fx.EssentiaTrail.source(payload.pos(), payload.source(), payload.colour())));
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.START_CLIENT_TICK.register(
                net.thaumcraft.client.fx.EssentiaTrail::clientTick);
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                net.thaumcraft.net.TCNetwork.InfusionSource.TYPE, (payload, context) -> context.client().execute(() -> {
                    var level = context.client().level;
                    if (level != null && level.getBlockEntity(payload.pos()) instanceof net.thaumcraft.block.entity.InfusionMatrixBlockEntity matrix) {
                        matrix.addSourceFx(payload.dx(), payload.dy(), payload.dz(), payload.entity());
                    }
                }));
    }

    /** O nó no jarro usa o desenhista do nó: a peça dele é um nó de outro tipo. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerNodeJar() {
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                (net.minecraft.world.level.block.entity.BlockEntityType) net.thaumcraft.registry.TCBlockEntities.NODE_JAR,
                (net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider) net.thaumcraft.client.render.NodeRenderer::new);
    }
}
