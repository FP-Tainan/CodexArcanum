package net.thaumcraft.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.thaumcraft.arcana.Affinity;
import net.thaumcraft.arcana.AffinityData;
import net.thaumcraft.arcana.ArcanaBlocks;
import net.thaumcraft.arcana.ArcanaDrops;
import net.thaumcraft.arcana.ArcanaItems;
import net.thaumcraft.arcana.Mana;
import net.thaumcraft.arcana.SkillData;
import net.thaumcraft.arcana.SkillTree;
import net.thaumcraft.arcana.utility.ArcanaBagMenu;
import net.thaumcraft.arcana.utility.JournalItem;
import net.thaumcraft.arcana.utility.MagiciansWorkbenchBlockEntity;
import net.thaumcraft.arcana.utility.MagiciansWorkbenchMenu;

import java.util.List;
import java.util.Map;

/** Os utensílios do Ars Magica 2: as bolsas, o diário, os tomos, os orbes, o cajado e a Bancada do Mago. */
public class ArcanaUtilityGameTest {
    private static ServerPlayer gente(GameTestHelper helper) {
        ServerPlayer quem = helper.makeMockServerPlayerInLevel();
        quem.setGameMode(GameType.SURVIVAL);
        return quem;
    }

    private static InteractionResult usa(GameTestHelper helper, ServerPlayer quem, ItemStack coisa) {
        quem.setItemInHand(InteractionHand.MAIN_HAND, coisa);
        return coisa.getItem().use(helper.getLevel(), quem, InteractionHand.MAIN_HAND);
    }

    /** A bolsa de runas só aceita runa, guarda ao fechar, e a casa dela não sai do lugar. */
    @GameTest
    public void theRuneBagKeepsOnlyRunes(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        quem.getInventory().setItem(0, new ItemStack(ArcanaItems.RUNE_BAG));
        quem.getInventory().setSelectedSlot(0);
        ArcanaBagMenu.Runes tela = new ArcanaBagMenu.Runes(1, quem.getInventory(), 0);
        helper.assertTrue(tela.getSlot(0).mayPlace(new ItemStack(ArcanaItems.RUNES.get(DyeColor.RED))), "runa entra");
        helper.assertTrue(tela.getSlot(0).mayPlace(new ItemStack(ArcanaItems.RUNE_BLANK)), "a runa em branco também");
        helper.assertFalse(tela.getSlot(0).mayPlace(new ItemStack(Items.DIRT)), "terra não entra");
        helper.assertFalse(tela.getSlot(16 + 27).mayPickup(quem), "a bolsa aberta fica onde está");
        tela.getSlot(5).set(new ItemStack(ArcanaItems.RUNES.get(DyeColor.RED), 4));
        tela.removed(quem);
        var dentro = quem.getInventory().getItem(0).getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        helper.assertTrue(dentro.nonEmptyItemCopyStream().anyMatch(p -> p.is(ArcanaItems.RUNES.get(DyeColor.RED)) && p.getCount() == 4),
                "as runas ficaram na bolsa");
        helper.succeed();
    }

    /** A de essências: as treze do original, e mais nada. */
    @GameTest
    public void theEssenceBagKeepsOnlyEssences(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        quem.getInventory().setItem(2, new ItemStack(ArcanaItems.ESSENCE_BAG));
        ArcanaBagMenu.Essences tela = new ArcanaBagMenu.Essences(1, quem.getInventory(), 2);
        helper.assertTrue(tela.getSlot(0).mayPlace(new ItemStack(ArcanaItems.ESSENCES.get("fire_essence"))), "essência entra");
        helper.assertTrue(tela.getSlot(0).mayPlace(new ItemStack(ArcanaItems.ESSENCES.get("base_essence_core"))), "o núcleo também");
        helper.assertFalse(tela.getSlot(0).mayPlace(new ItemStack(ArcanaItems.RUNES.get(DyeColor.RED))), "runa não");
        helper.assertTrue(tela.slots.size() == 12 + 36, "doze casas e a mochila");
        helper.succeed();
    }

    /** O diário: dez pontos de cada vez, e só para o dono. */
    @GameTest
    public void theJournalStoresExperience(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        quem.giveExperienceLevels(5);
        int antes = JournalItem.points(quem);
        ItemStack diário = new ItemStack(ArcanaItems.JOURNAL);
        quem.setShiftKeyDown(true);
        usa(helper, quem, diário);
        helper.assertTrue(JournalItem.stored(diário) == 10, "guardou dez: " + JournalItem.stored(diário));
        helper.assertTrue(JournalItem.points(quem) == antes - 10, "e saíram de quem usou");
        helper.assertTrue(quem.getName().getString().equals(JournalItem.owner(diário)), "e o nome ficou na primeira página");
        // os bonecos de prova têm todos o mesmo nome: o diário passa a ser de outra pessoa
        diário.set(net.thaumcraft.arcana.ArcanaComponents.JOURNAL_OWNER, "Outra Pessoa");
        ServerPlayer outro = gente(helper);
        outro.giveExperienceLevels(5);
        usa(helper, outro, diário);
        helper.assertTrue(JournalItem.stored(diário) == 10, "o outro não tira nada");
        diário.set(net.thaumcraft.arcana.ArcanaComponents.JOURNAL_OWNER, quem.getName().getString());
        quem.setShiftKeyDown(false);
        usa(helper, quem, diário);
        helper.assertTrue(JournalItem.stored(diário) == 0 && JournalItem.points(quem) == antes, "o dono tira de volta");
        helper.succeed();
    }

    /** Os tomos: vinte numa Afinidade; o geral destranca e tira vinte de todas. */
    @GameTest
    public void theAffinityTomesTeach(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        ItemStack fogo = new ItemStack(ArcanaItems.AFFINITY_TOMES.get(Affinity.FIRE), 2);
        usa(helper, quem, fogo);
        helper.assertTrue(AffinityData.of(quem).raw(Affinity.FIRE) == 20.0f, "vinte de fogo");
        helper.assertTrue(fogo.getCount() == 1, "gastou um tomo");
        AffinityData.set(quem, new AffinityData(Map.of(Affinity.FIRE, 100.0f, Affinity.ICE, 10.0f), AffinityData.of(quem).falloff(), true));
        usa(helper, quem, new ItemStack(ArcanaItems.AFFINITY_TOMES.get(Affinity.NONE)));
        AffinityData agora = AffinityData.of(quem);
        helper.assertFalse(agora.locked(), "o geral destranca");
        helper.assertTrue(agora.raw(Affinity.FIRE) == 80.0f && agora.raw(Affinity.ICE) == 0.0f, "e tira vinte de todas");
        helper.succeed();
    }

    /** O orbe: só em quem já é mago, e um ponto a mais da cor dele. */
    @GameTest
    public void theInfinityOrbGivesAPoint(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        ItemStack orbe = new ItemStack(ArcanaItems.INFINITY_ORBS.get(SkillTree.Point.GREEN), 2);
        int antes = SkillData.of(quem).free(SkillTree.Point.GREEN);
        usa(helper, quem, orbe);
        helper.assertTrue(orbe.getCount() == 2 && SkillData.of(quem).free(SkillTree.Point.GREEN) == antes, "quem não é mago fica vesgo");
        Mana.set(quem, new Mana(1, 0.0f, 0.0f, 0.0f));
        usa(helper, quem, orbe);
        helper.assertTrue(orbe.getCount() == 1, "gastou o orbe");
        helper.assertTrue(SkillData.of(quem).free(SkillTree.Point.GREEN) == antes + 1, "um ponto verde a mais");
        helper.assertTrue(SkillData.of(quem).bonus().get(SkillTree.Point.GREEN) == 1, "guardado como presente");
        helper.assertTrue(ArcanaDrops.ORBS.size() == 15, "os quinze lugares dos baús");
        helper.succeed();
    }

    /** O cajado: num nó de Etherium, lê; fora dele, passa. */
    @GameTest
    public void theMagitechStaffReadsNodes(GameTestHelper helper) {
        ServerPlayer quem = gente(helper);
        ItemStack cajado = new ItemStack(ArcanaItems.MAGITECH_STAFF);
        quem.setItemInHand(InteractionHand.MAIN_HAND, cajado);
        BlockPos terra = new BlockPos(1, 1, 1), nó = new BlockPos(2, 2, 2);
        helper.setBlock(nó, ArcanaBlocks.ASTRAL_BARRIER);
        var naTerra = new UseOnContext(quem, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(terra)), Direction.UP, helper.absolutePos(terra), false));
        helper.assertTrue(cajado.getItem().useOn(naTerra) == InteractionResult.PASS, "na terra não há o que ler");
        var noNó = new UseOnContext(quem, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(nó)), Direction.UP, helper.absolutePos(nó), false));
        helper.assertTrue(cajado.getItem().useOn(noNó) == InteractionResult.CONSUME, "no nó, lê");
        helper.succeed();
    }

    /** A bancada cria, gasta do depósito antes de desmontar a grade, lembra a receita e a monta de novo. */
    @GameTest
    public void theWorkbenchCraftsAndRemembers(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 2, 1);
        helper.setBlock(onde, ArcanaBlocks.MAGICIANS_WORKBENCH);
        MagiciansWorkbenchBlockEntity bancada = helper.getBlockEntity(onde, MagiciansWorkbenchBlockEntity.class);
        ServerPlayer quem = gente(helper);
        bancada.setItem(0, new ItemStack(Items.OAK_LOG));
        bancada.setItem(MagiciansWorkbenchBlockEntity.STORAGE_START, new ItemStack(Items.OAK_LOG, 5));
        MagiciansWorkbenchMenu tela = new MagiciansWorkbenchMenu(1, quem.getInventory(), bancada);
        helper.assertTrue(tela.getSlot(tela.resultA).getItem().is(Items.OAK_PLANKS), "o tronco dá tábuas");
        helper.assertTrue(tela.resultB - tela.segundaInicio == 4, "sem a melhoria, a segunda grade é dois por dois");
        tela.clicked(tela.resultA, 0, ContainerInput.PICKUP, quem);
        helper.assertTrue(tela.getCarried().is(Items.OAK_PLANKS) && tela.getCarried().getCount() == 4, "levou as tábuas");
        helper.assertTrue(bancada.getItem(0).is(Items.OAK_LOG), "a grade continua montada");
        helper.assertTrue(bancada.getItem(MagiciansWorkbenchBlockEntity.STORAGE_START).getCount() == 4, "o tronco saiu do depósito");
        helper.assertTrue(bancada.memory().size() == 1 && bancada.memory().getFirst().output().is(Items.OAK_PLANKS), "lembrou a receita");
        tela.setCarried(ItemStack.EMPTY);
        tela.clickMenuButton(quem, MagiciansWorkbenchMenu.CLEAR_FIRST);
        helper.assertTrue(bancada.getItem(0).isEmpty(), "a grade foi limpa");
        int noDepósito = 0;
        for (int i = MagiciansWorkbenchBlockEntity.STORAGE_START; i < MagiciansWorkbenchBlockEntity.RUNES_START; i++) {
            if (bancada.getItem(i).is(Items.OAK_LOG)) noDepósito += bancada.getItem(i).getCount();
        }
        helper.assertTrue(noDepósito == 5, "e o tronco voltou para o depósito: " + noDepósito);
        tela.clickMenuButton(quem, MagiciansWorkbenchMenu.RECALL);
        helper.assertTrue(bancada.getItem(0).is(Items.OAK_LOG), "a lembrança montou a grade");
        tela.clickMenuButton(quem, MagiciansWorkbenchMenu.LOCK);
        helper.assertTrue(bancada.memory().getFirst().locked(), "e a lembrança se tranca");
        tela.removed(quem);
        helper.succeed();
    }

    /** A melhoria: come o item e a segunda grade vira três por três. */
    @GameTest
    public void theWorkbenchUpgrade(GameTestHelper helper) {
        BlockPos onde = new BlockPos(1, 2, 1);
        helper.setBlock(onde, ArcanaBlocks.MAGICIANS_WORKBENCH);
        ServerPlayer quem = gente(helper);
        ItemStack melhoria = new ItemStack(ArcanaItems.WORKBENCH_UPGRADE);
        quem.setItemInHand(InteractionHand.MAIN_HAND, melhoria);
        helper.useBlock(onde, quem);
        MagiciansWorkbenchBlockEntity bancada = helper.getBlockEntity(onde, MagiciansWorkbenchBlockEntity.class);
        helper.assertTrue(bancada.upgraded(), "a bancada foi melhorada");
        helper.assertTrue(melhoria.isEmpty(), "e comeu a melhoria");
        MagiciansWorkbenchMenu tela = new MagiciansWorkbenchMenu(1, quem.getInventory(), bancada);
        helper.assertTrue(tela.resultB - tela.segundaInicio == 9, "a segunda grade é três por três");
        tela.removed(quem);
        helper.succeed();
    }

    @GameTest
    public void theRecipesExist(GameTestHelper helper) {
        var receitas = helper.getLevel().getServer().getRecipeManager();
        for (String nome : List.of("rune_bag", "essence_bag", "journal", "magitech_staff", "magicians_workbench", "workbench_upgrade")) {
            var chave = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,
                    net.thaumcraft.Thaumcraft.id(nome));
            helper.assertTrue(receitas.byKey(chave).isPresent(), "falta a receita " + nome);
        }
        helper.succeed();
    }
}
