package net.thaumcraft.test;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaDamage;
import net.thaumcraft.arcana.ArcanaEffects;
import net.thaumcraft.arcana.ArcanaEntities;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.armor.Imbuements;
import net.thaumcraft.arcana.boss.EarthGuardianEntity;
import net.thaumcraft.arcana.boss.GuardianAction;
import net.thaumcraft.arcana.boss.GuardianEntity;
import net.thaumcraft.arcana.boss.GuardianRelics;
import net.thaumcraft.arcana.boss.GuardianSummons;
import net.thaumcraft.arcana.boss.WaterGuardianEntity;

/** Os Guardiões da Terra e da Água, as incrustações que os chamam e as duas relíquias que eles largam. */
public class ArcanaGuardiansGameTest {
    private static final BlockPos MEIO = new BlockPos(4, 2, 4);

    private static <T extends Mob> T quieto(GameTestHelper helper, EntityType<T> tipo) {
        T bicho = helper.spawn(tipo, MEIO);
        bicho.setNoAi(true);
        return bicho;
    }

    /** Vida, armadura e nível como no original; não somem nem aceitam laço. */
    @GameTest
    public void theyHaveTheOriginalAttributes(GameTestHelper helper) {
        EarthGuardianEntity terra = quieto(helper, ArcanaEntities.EARTH_GUARDIAN);
        WaterGuardianEntity água = quieto(helper, ArcanaEntities.WATER_GUARDIAN);
        if (terra.getAttributeValue(Attributes.MAX_HEALTH) != 140.0 || terra.getAttributeValue(Attributes.ARMOR) != 23.0)
            helper.fail("o Guardião da Terra tem cento e quarenta de vida e vinte e três de armadura");
        if (água.getAttributeValue(Attributes.MAX_HEALTH) != 75.0 || água.getAttributeValue(Attributes.ARMOR) != 10.0)
            helper.fail("o Guardião da Água tem setenta e cinco de vida e dez de armadura");
        if (terra.magicLevel() != 50 || água.magicLevel() != 10) helper.fail("os níveis são cinquenta e dez");
        if (terra.removeWhenFarAway(100000.0) || !terra.requiresCustomPersistence() || terra.canBeLeashed())
            helper.fail("um Guardião nunca some e não aceita laço");
        helper.succeed();
    }

    /** Nenhum golpe tira mais de sete; a Terra leva o dobro do gelo e um quarto do raio. */
    @GameTest
    public void theDamageIsCappedAndShaped(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        EarthGuardianEntity forte = quieto(helper, ArcanaEntities.EARTH_GUARDIAN);
        forte.hurtServer(level, level.damageSources().magic(), 20.0f);
        if (forte.getHealth() != 133.0f) helper.fail("vinte de dano viram sete, ficou com " + forte.getHealth());
        EarthGuardianEntity gelo = quieto(helper, ArcanaEntities.EARTH_GUARDIAN);
        gelo.hurtServer(level, ArcanaDamage.frost(level, quem), 3.0f);
        if (gelo.getHealth() != 134.0f) helper.fail("três de gelo viram seis na Terra, ficou com " + gelo.getHealth());
        EarthGuardianEntity raio = quieto(helper, ArcanaEntities.EARTH_GUARDIAN);
        raio.hurtServer(level, ArcanaDamage.lightning(level, quem), 4.0f);
        if (raio.getHealth() != 139.0f) helper.fail("quatro de raio viram um na Terra, ficou com " + raio.getHealth());
        for (int i = 0; i < 10; i++) {
            WaterGuardianEntity água = quieto(helper, ArcanaEntities.WATER_GUARDIAN);
            água.hurtServer(level, ArcanaDamage.frost(level, quem), 5.0f);
            if (água.getHealth() != 75.0f) helper.fail("o gelo não fere a Água");
            água.discard();
        }
        helper.succeed();
    }

    /** Flecha nunca fere; e se quem atirou está longe, o Guardião vai até ele. */
    @GameTest
    public void arrowsNeverHurtAndCallTheGuardian(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        EarthGuardianEntity terra = quieto(helper, ArcanaEntities.EARTH_GUARDIAN);
        Pig perto = helper.spawn(EntityTypes.PIG, MEIO.offset(1, 0, 0));
        Arrow flecha = new Arrow(EntityTypes.ARROW, level);
        flecha.setOwner(perto);
        flecha.setPos(terra.position());
        terra.hurtServer(level, level.damageSources().arrow(flecha, perto), 6.0f);
        if (terra.getHealth() != 140.0f) helper.fail("a flecha não fere");
        if (terra.distanceToSqr(helper.absoluteVec(Vec3.atBottomCenterOf(MEIO))) > 1.0) helper.fail("de perto, ele não se move");
        perto.setPos(terra.getX() + 40.0, terra.getY(), terra.getZ());
        terra.hurtServer(level, level.damageSources().arrow(flecha, perto), 6.0f);
        boolean foi = terra.distanceToSqr(perto) < 1.0;
        terra.discard();
        perto.discard();
        if (!foi) helper.fail("de longe, ele vai até quem atirou");
        helper.succeed();
    }

    /** O Silêncio não pega, e sufocado ele quebra os blocos em volta em vez de se ferir. */
    @GameTest
    public void silenceFailsAndWallsBreak(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        EarthGuardianEntity terra = quieto(helper, ArcanaEntities.EARTH_GUARDIAN);
        terra.addEffect(new MobEffectInstance(ArcanaEffects.SILENCE, 200));
        terra.forceAddEffect(new MobEffectInstance(ArcanaEffects.SILENCE, 200), null);
        if (terra.hasEffect(ArcanaEffects.SILENCE)) helper.fail("o Silêncio não pega num Guardião");
        helper.setBlock(MEIO.offset(1, 1, 0), Blocks.STONE);
        helper.setBlock(MEIO.offset(-1, 0, 1), Blocks.DIRT);
        terra.hurtServer(level, level.damageSources().inWall(), 1.0f);
        if (terra.getHealth() != 140.0f) helper.fail("sufocar não fere");
        helper.assertBlockPresent(Blocks.AIR, MEIO.offset(1, 1, 0));
        helper.assertBlockPresent(Blocks.AIR, MEIO.offset(-1, 0, 1));
        helper.succeed();
    }

    /** A Água faz duas cópias; uma cópia ferida some com as duas e libera o golpe forte do verdadeiro. */
    @GameTest
    public void theWaterGuardianClonesItself(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        WaterGuardianEntity água = quieto(helper, ArcanaEntities.WATER_GUARDIAN);
        água.cloneSelf(level);
        List<WaterGuardianEntity> cópias = água.clones();
        if (cópias.size() != 2) helper.fail("são duas cópias");
        for (WaterGuardianEntity cópia : cópias) {
            if (!cópia.isClone() || cópia.master() != água) helper.fail("a cópia sabe de quem é");
            if (cópia.isActionValid(GuardianAction.CLONE)) helper.fail("cópia não se copia");
            if (cópia.shouldDropExperience()) helper.fail("cópia não dá experiência");
        }
        if (água.isActionValid(GuardianAction.CASTING)) helper.fail("sem o golpe forte, o lançamento longo não vale");
        cópias.get(0).hurtServer(level, ArcanaDamage.lightning(level, quem), 1.0f);
        if (!água.uberAvailable()) helper.fail("ferir a cópia libera o golpe forte");
        if (cópias.stream().anyMatch(c -> !c.isRemoved())) helper.fail("e as duas cópias somem");
        if (!água.isActionValid(GuardianAction.CASTING) || água.isActionValid(GuardianAction.SPINNING))
            helper.fail("com o golpe forte, só o lançamento vale");
        helper.succeed();
    }

    /** O verdadeiro se esquiva de mais da metade dos golpes. */
    @GameTest
    public void theWaterGuardianDodges(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        int feriu = 0;
        for (int i = 0; i < 60; i++) {
            WaterGuardianEntity água = quieto(helper, ArcanaEntities.WATER_GUARDIAN);
            if (água.hurtServer(level, level.damageSources().magic(), 1.0f)) feriu++;
            água.discard();
        }
        if (feriu < 8 || feriu > 40) helper.fail("ele se esquiva seis em dez; feriu " + feriu + " em sessenta");
        helper.succeed();
    }

    /** O anel: oito incrustações iguais em volta, na mesma altura, uma acima ou uma abaixo. */
    @GameTest
    public void theRingNeedsEightOfTheSameMetal(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        chão(helper);
        anel(helper, ArcanaBlocks.IRON_INLAY);
        if (GuardianSummons.ring(level, helper.absolutePos(MEIO)) != ArcanaBlocks.IRON_INLAY) helper.fail("oito de ferro são um anel");
        helper.setBlock(MEIO.offset(1, 0, 1), ArcanaBlocks.GOLD_INLAY);
        if (GuardianSummons.ring(level, helper.absolutePos(MEIO)) != null) helper.fail("um de ouro no meio desfaz o anel");
        helper.setBlock(MEIO.offset(1, 0, 1), Blocks.STONE);
        if (GuardianSummons.ring(level, helper.absolutePos(MEIO)) != null) helper.fail("um buraco desfaz o anel");
        helper.succeed();
    }

    private static void chão(GameTestHelper helper) {
        for (int i = -3; i <= 3; i++) {
            for (int j = -3; j <= 3; j++) helper.setBlock(MEIO.offset(i, -1, j), Blocks.STONE);
        }
    }

    private static void anel(GameTestHelper helper, Block incrustação) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i != 0 || j != 0) helper.setBlock(MEIO.offset(i, 0, j), incrustação);
            }
        }
    }

    private static void altarDaTerra(GameTestHelper helper, boolean tochas) {
        chão(helper);
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) helper.setBlock(MEIO.offset(i, -1, j), i == 0 && j == 0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.OBSIDIAN);
        }
        anel(helper, ArcanaBlocks.IRON_INLAY);
        if (tochas) {
            for (BlockPos t : new BlockPos[]{MEIO.west(2), MEIO.east(2), MEIO.north(2), MEIO.south(2)}) {
                helper.setBlock(t, ArcanaBlocks.VINTEUM_TORCH);
            }
        }
    }

    private static ItemEntity joga(GameTestHelper helper, ItemStack coisa) {
        BlockPos onde = helper.absolutePos(MEIO);
        ItemEntity item = new ItemEntity(helper.getLevel(), onde.getX() + 0.5, onde.getY() + 0.05, onde.getZ() + 0.5, coisa, 0.0, 0.0, 0.0);
        helper.getLevel().addFreshEntity(item);
        return item;
    }

    /**
     * O Guardião da Terra, do começo ao fim: as três pedras param no altar e ele entra na fila para aparecer um
     * bloco acima. A prova o tira da fila antes que ele abra espaço quebrando tudo em volta.
     */
    @GameTest(maxTicks = 100)
    public void theEarthGuardianIsSummonedOnTheAltar(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        altarDaTerra(helper, true);
        List<ItemEntity> itens = List.of(joga(helper, new ItemStack(Items.EMERALD)),
                joga(helper, new ItemStack(ArcanaItems.MATERIALS.get("blue_topaz"))),
                joga(helper, new ItemStack(ArcanaItems.MATERIALS.get("chimerite"))));
        if (!GuardianSummons.watched(itens.get(0))) helper.fail("a esmeralda é vigiada");
        BlockPos onde = helper.absolutePos(MEIO);
        helper.onEachTick(() -> {
            List<GuardianEntity> fila = GuardianSummons.takeQueued(level, helper.getBounds());
            if (fila.isEmpty()) return;
            GuardianEntity veio = fila.get(0);
            if (!(veio instanceof EarthGuardianEntity)) helper.fail("veio o Guardião errado: " + veio);
            if (veio.getX() != onde.getX() + 0.5 || veio.getY() != onde.getY() + 1 || veio.getZ() != onde.getZ() + 0.5)
                helper.fail("ele aparece um bloco acima do anel, no meio");
            if (itens.stream().anyMatch(i -> !i.isRemoved())) helper.fail("as oferendas somem");
            helper.succeed();
        });
    }

    /** Sem as quatro tochas de vinteum, nada acontece, e as pedras ficam. */
    @GameTest
    public void theEarthAltarNeedsTheTorches(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        altarDaTerra(helper, false);
        List<ItemEntity> itens = List.of(joga(helper, new ItemStack(Items.EMERALD)),
                joga(helper, new ItemStack(ArcanaItems.MATERIALS.get("blue_topaz"))),
                joga(helper, new ItemStack(ArcanaItems.MATERIALS.get("chimerite"))));
        GuardianSummons.onItemInRing(level, helper.absolutePos(MEIO), ArcanaBlocks.IRON_INLAY);
        if (!GuardianSummons.takeQueued(level, helper.getBounds()).isEmpty()) helper.fail("sem as tochas não vem ninguém");
        if (itens.stream().anyMatch(ItemEntity::isRemoved)) helper.fail("e as pedras ficam");
        helper.succeed();
    }

    /** O Guardião da Água: barco e balde d'água num anel de redstone, debaixo de chuva, num bioma de água. */
    @GameTest
    public void theWaterGuardianComesWithTheRain(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        chão(helper);
        anel(helper, ArcanaBlocks.REDSTONE_INLAY);
        BlockPos onde = helper.absolutePos(MEIO);
        List<ItemEntity> itens = List.of(joga(helper, new ItemStack(Items.OAK_BOAT)), joga(helper, new ItemStack(Items.WATER_BUCKET)));
        Holder<Biome> antes = level.getBiome(onde);
        Holder<Biome> rio = level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.RIVER);
        var tempo = level.getWeatherData();
        boolean chovia = tempo.isRaining();
        float nível = level.getRainLevel(1.0f);
        List<GuardianEntity> seco, molhado;
        try {
            tempo.setRaining(false);
            level.setRainLevel(0.0f);
            GuardianSummons.onItemInRing(level, onde, ArcanaBlocks.REDSTONE_INLAY);
            seco = GuardianSummons.takeQueued(level, helper.getBounds());
            tempo.setRaining(true);
            level.setRainLevel(1.0f);
            GuardianSummons.onItemInRing(level, onde, ArcanaBlocks.REDSTONE_INLAY);
            List<GuardianEntity> naPlanície = GuardianSummons.takeQueued(level, helper.getBounds());
            if (!naPlanície.isEmpty()) helper.fail("fora de um bioma de água, a chuva não basta");
            FillBiomeCommand.fill(level, onde.offset(-2, -2, -2), onde.offset(2, 3, 2), rio);
            GuardianSummons.onItemInRing(level, onde, ArcanaBlocks.REDSTONE_INLAY);
            molhado = GuardianSummons.takeQueued(level, helper.getBounds());
        } finally {
            tempo.setRaining(chovia);
            level.setRainLevel(nível);
            FillBiomeCommand.fill(level, onde.offset(-2, -2, -2), onde.offset(2, 3, 2), antes);
        }
        if (!seco.isEmpty()) helper.fail("sem chuva não vem");
        if (molhado.size() != 1 || !(molhado.get(0) instanceof WaterGuardianEntity)) helper.fail("com chuva no rio, vem o Guardião da Água");
        if (itens.stream().anyMatch(i -> !i.isRemoved())) helper.fail("o barco e o balde somem");
        helper.succeed();
    }

    private static Minecart carrinho(GameTestHelper helper, Block incrustação, RailShape forma, BlockPos onde, Vec3 anda) {
        ServerLevel level = helper.getLevel();
        BlockPos lá = helper.absolutePos(onde);
        helper.setBlock(onde.below(), Blocks.STONE);
        level.setBlock(lá, incrustação.defaultBlockState().setValue(RailBlock.SHAPE, forma), Block.UPDATE_CLIENTS | Block.UPDATE_SKIP_ON_PLACE);
        Minecart carrinho = EntityTypes.MINECART.create(level, EntitySpawnReason.COMMAND);
        carrinho.setPos(lá.getX() + 0.5, lá.getY(), lá.getZ() + 0.5);
        carrinho.setDeltaMovement(anda);
        return carrinho;
    }

    private static void passa(GameTestHelper helper, Minecart carrinho, BlockPos onde) {
        BlockPos lá = helper.absolutePos(onde);
        BlockState estado = helper.getLevel().getBlockState(lá);
        estado.entityInside(helper.getLevel(), lá, carrinho, InsideBlockEffectApplier.NOOP, true);
    }

    /** A de redstone acelera um décimo; a de ferro devolve o carrinho pela metade da rapidez. */
    @GameTest
    public void redstoneSpeedsAndIronBounces(GameTestHelper helper) {
        BlockPos a = MEIO.offset(-2, 0, 0), b = MEIO.offset(2, 0, 0);
        Minecart rápido = carrinho(helper, ArcanaBlocks.REDSTONE_INLAY, RailShape.EAST_WEST, a, new Vec3(0.5, 0.0, 0.0));
        passa(helper, rápido, a);
        if (Math.abs(rápido.getDeltaMovement().x - 0.55) > 1.0e-6) helper.fail("a redstone acelera um décimo: " + rápido.getDeltaMovement());
        Minecart volta = carrinho(helper, ArcanaBlocks.IRON_INLAY, RailShape.NORTH_SOUTH, b, new Vec3(0.0, 0.0, 0.4));
        passa(helper, volta, b);
        if (Math.abs(volta.getDeltaMovement().z + 0.2) > 1.0e-6) helper.fail("o ferro devolve pela metade: " + volta.getDeltaMovement());
        if (Math.abs(volta.getZ() - (helper.absolutePos(b).getZ() - 0.02)) > 1.0e-6) helper.fail("e põe o carrinho fora do bloco");
        Minecart curva = carrinho(helper, ArcanaBlocks.REDSTONE_INLAY, RailShape.NORTH_EAST, MEIO, new Vec3(0.5, 0.0, 0.0));
        passa(helper, curva, MEIO);
        if (curva.getDeltaMovement().x != 0.5) helper.fail("na curva nada acontece");
        helper.succeed();
    }

    /** A de ouro salta o carrinho até a próxima de ouro à frente, a até oito blocos, e espera antes de saltar de novo. */
    @GameTest
    public void goldTeleportsTheCart(GameTestHelper helper) {
        BlockPos de = MEIO.offset(-3, 0, 0), para = MEIO.offset(2, 0, 0);
        helper.setBlock(para.below(), Blocks.STONE);
        helper.getLevel().setBlock(helper.absolutePos(para), ArcanaBlocks.GOLD_INLAY.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST),
                Block.UPDATE_CLIENTS | Block.UPDATE_SKIP_ON_PLACE);
        Minecart salta = carrinho(helper, ArcanaBlocks.GOLD_INLAY, RailShape.EAST_WEST, de, new Vec3(0.3, 0.0, 0.0));
        passa(helper, salta, de);
        BlockPos lá = helper.absolutePos(para);
        if (salta.distanceToSqr(lá.getX() + 0.5, lá.getY(), lá.getZ() + 0.5) > 1.0e-6) helper.fail("ele salta para o meio da outra: " + salta.position());
        salta.setPos(helper.absolutePos(de).getX() + 0.5, salta.getY(), salta.getZ());
        passa(helper, salta, de);
        if (salta.distanceToSqr(lá.getX() + 0.5, lá.getY(), lá.getZ() + 0.5) < 1.0) helper.fail("e espera antes de saltar de novo");
        Minecart outro = carrinho(helper, ArcanaBlocks.GOLD_INLAY, RailShape.EAST_WEST, de, new Vec3(-0.3, 0.0, 0.0));
        passa(helper, outro, de);
        if (outro.distanceToSqr(helper.absolutePos(de).getX() + 0.5, outro.getY(), helper.absolutePos(de).getZ() + 0.5) > 1.0e-6)
            helper.fail("para trás não há outra de ouro");
        helper.succeed();
    }

    /** O soco de pedra: com a Armadura da Terra e de mão vazia, quatro a mais e o alvo voa. */
    @GameTest
    public void theEarthArmorPunches(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(MEIO)));
        Pig alvo = helper.spawn(EntityTypes.PIG, MEIO.offset(1, 0, 0));
        alvo.setNoAi(true);
        if (GuardianRelics.hurt(alvo, level.damageSources().playerAttack(quem), 2.0f) != 2.0f) helper.fail("sem a armadura, nada muda");
        quem.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ArcanaItems.EARTH_GUARDIAN_ARMOR));
        if (GuardianRelics.hurt(alvo, level.damageSources().playerAttack(quem), 2.0f) != 6.0f) helper.fail("com ela, quatro a mais");
        if (alvo.getDeltaMovement().x < 1.5 || alvo.getDeltaMovement().y < 0.3) helper.fail("e o alvo voa para longe: " + alvo.getDeltaMovement());
        quem.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STICK));
        if (GuardianRelics.hurt(alvo, level.damageSources().playerAttack(quem), 2.0f) != 2.0f) helper.fail("com algo na mão, não");
        if (quem.getItemBySlot(EquipmentSlot.CHEST).getItem() != ArcanaItems.EARTH_GUARDIAN_ARMOR
                || ArcanaItems.EARTH_GUARDIAN_ARMOR.components().get(net.minecraft.core.component.DataComponents.EQUIPPABLE).slot() != EquipmentSlot.CHEST)
            helper.fail("a armadura vai no peito");
        helper.succeed();
    }

    /** Os Orbes: a água não leva quem os veste, e debaixo d'água a respiração não acaba. */
    @GameTest
    public void theWaterOrbsKeepYouBreathing(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        if (GuardianRelics.ignoresCurrents(quem)) helper.fail("sem os Orbes a correnteza leva");
        quem.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ArcanaItems.WATER_GUARDIAN_ORBS));
        if (!GuardianRelics.ignoresCurrents(quem)) helper.fail("com os Orbes, não leva");
        if (quem.isPushedByFluid()) helper.fail("e o jogo sabe disso");
        for (int y = 0; y <= 2; y++) helper.setBlock(MEIO.offset(0, y, 0), Blocks.WATER);
        quem.setPos(helper.absoluteVec(Vec3.atBottomCenterOf(MEIO)));
        helper.runAfterDelay(3, () -> {
            quem.doTick();
            GuardianRelics.tick(quem);
            MobEffectInstance tem = quem.getEffect(ArcanaEffects.WATER_BREATHING);
            if (tem == null || tem.getAmplifier() != 2) helper.fail("na água, ganha a Respiração Aquática");
            helper.succeed();
        });
    }

    /** O saque: orbe azul só de jogador, até três essências e a relíquia com Alma Presa às vezes. */
    @GameTest
    public void theyDropTheirRelics(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        var orbe = ArcanaItems.INFINITY_ORBS.get(net.thaumcraft.arcana.SkillTree.Point.BLUE);
        int armaduras = 0, orbes = 0;
        EarthGuardianEntity terra = quieto(helper, ArcanaEntities.EARTH_GUARDIAN);
        for (int i = 0; i < 200; i++) {
            for (ItemStack c : larga(level, terra, quem)) {
                if (c.is(orbe)) orbes++;
                if (c.is(ArcanaItems.ESSENCES.get("earth_essence")) && c.getCount() > 3) helper.fail("no máximo três essências");
                if (c.is(ArcanaItems.EARTH_GUARDIAN_ARMOR)) {
                    armaduras++;
                    if (!Imbuements.soulbound(c)) helper.fail("a relíquia vem com Alma Presa");
                }
            }
        }
        if (orbes != 200) helper.fail("morto por jogador, sempre o orbe azul");
        if (armaduras < 30 || armaduras > 95) helper.fail("a armadura sai três vezes em dez, deu " + armaduras + " em 200");
        int semJogador = 0;
        for (int i = 0; i < 100; i++) {
            for (ItemStack c : larga(level, terra, null)) {
                if (c.is(orbe)) helper.fail("sem jogador, nada de orbe");
                if (c.is(ArcanaItems.EARTH_GUARDIAN_ARMOR)) semJogador++;
            }
        }
        if (semJogador == 0) helper.fail("a relíquia da Terra não exige jogador");
        WaterGuardianEntity água = quieto(helper, ArcanaEntities.WATER_GUARDIAN);
        boolean orbesDaÁgua = false;
        for (int i = 0; i < 100 && !orbesDaÁgua; i++) {
            orbesDaÁgua = larga(level, água, quem).stream().anyMatch(c -> c.is(ArcanaItems.WATER_GUARDIAN_ORBS));
        }
        if (!orbesDaÁgua) helper.fail("a Água larga os Orbes");
        helper.succeed();
    }

    private static List<ItemStack> larga(ServerLevel level, LivingEntity bicho, ServerPlayer quem) {
        var fonte = quem == null ? level.damageSources().generic() : level.damageSources().playerAttack(quem);
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, bicho)
                .withParameter(LootContextParams.ORIGIN, bicho.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, fonte)
                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, quem)
                .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, quem)
                .withOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER, quem)
                .create(LootContextParamSets.ENTITY);
        var tabela = level.getServer().reloadableRegistries().getLootTable(bicho.getType().getDefaultLootTable().orElseThrow());
        return tabela.getRandomItems(params);
    }

    /** Ovos, incrustações e relíquias na aba; as relíquias com Alma Presa. */
    @GameTest
    public void theTabShowsTheGuardians(GameTestHelper helper) {
        var aba = net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getValue(net.thaumcraft.Thaumcraft.id("arcana"));
        aba.buildContents(new net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters(
                helper.getLevel().enabledFeatures(), false, helper.getLevel().registryAccess()));
        var tudo = aba.getDisplayItems();
        for (var qual : List.of(ArcanaBlocks.REDSTONE_INLAY.asItem(), ArcanaBlocks.IRON_INLAY.asItem(), ArcanaBlocks.GOLD_INLAY.asItem())) {
            if (tudo.stream().noneMatch(c -> c.is(qual))) helper.fail("falta " + qual + " na aba");
        }
        for (String ovo : List.of("earth_guardian_spawn_egg", "water_guardian_spawn_egg")) {
            var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.thaumcraft.Thaumcraft.id(ovo));
            if (tudo.stream().noneMatch(c -> c.is(item))) helper.fail("falta o " + ovo);
        }
        for (var relíquia : ArcanaItems.RELICS) {
            if (tudo.stream().noneMatch(c -> c.is(relíquia) && Imbuements.soulbound(c))) helper.fail("falta " + relíquia + " com Alma Presa");
        }
        helper.succeed();
    }
}
