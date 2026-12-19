package net.thaumcraft.test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;

/**
 * As metas de IA do jogo leem atributos que não vêm em todo bicho: a isca lê o {@code tempt_range}, a mira lê o
 * {@code follow_range}, e o golpe comum, o {@code attack_damage}. Um bicho que use uma delas sem ter o atributo
 * derruba o servidor na primeira vez que pensa — e as provas que o põem parado não veem isso. Esta prova olha
 * todos os bichos do mod de uma vez, sem os pôr no mundo.
 */
public class MobAttributesGameTest {
    private static final Field METAS, ALVOS;

    static {
        try {
            METAS = Mob.class.getDeclaredField("goalSelector");
            ALVOS = Mob.class.getDeclaredField("targetSelector");
            METAS.setAccessible(true);
            ALVOS.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
    }

    private static List<Goal> metas(Mob bicho) throws IllegalAccessException {
        List<Goal> todas = new ArrayList<>();
        for (Field f : new Field[]{METAS, ALVOS}) {
            for (WrappedGoal meta : ((GoalSelector) f.get(bicho)).getAvailableGoals()) todas.add(meta.getGoal());
        }
        return todas;
    }

    /** Se a classe do bicho troca o golpe comum por um dela: aí o atributo de dano pode não ser lido. */
    private static boolean golpePróprio(Class<?> classe) {
        for (Class<?> c = classe; c != null && c != Mob.class; c = c.getSuperclass()) {
            for (var m : c.getDeclaredMethods()) {
                if (m.getName().equals("doHurtTarget") && m.getParameterCount() == 2) return true;
            }
        }
        return false;
    }

    @GameTest
    public void everyMobHasTheAttributesItsGoalsRead(GameTestHelper helper) throws IllegalAccessException {
        List<String> faltas = new ArrayList<>();
        int olhados = 0;
        for (EntityType<?> tipo : BuiltInRegistries.ENTITY_TYPE) {
            var id = BuiltInRegistries.ENTITY_TYPE.getKey(tipo);
            if (!id.getNamespace().equals("thaumcraft")) continue;
            Entity coisa = tipo.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
            if (!(coisa instanceof Mob bicho)) continue;
            olhados++;
            for (Goal meta : metas(bicho)) {
                Holder<Attribute> precisa = null;
                if (meta instanceof TemptGoal) precisa = Attributes.TEMPT_RANGE;
                else if (meta instanceof TargetGoal) precisa = Attributes.FOLLOW_RANGE;
                else if (meta instanceof MeleeAttackGoal && !golpePróprio(bicho.getClass())) precisa = Attributes.ATTACK_DAMAGE;
                if (precisa != null && bicho.getAttribute(precisa) == null) {
                    faltas.add(id.getPath() + " (" + meta.getClass().getSimpleName() + " sem " + precisa.getRegisteredName() + ")");
                }
            }
            bicho.discard();
        }
        if (olhados < 20) helper.fail("devia olhar todos os bichos do mod, olhou " + olhados);
        if (!faltas.isEmpty()) helper.fail("bichos sem o atributo que a IA lê: " + String.join(", ", faltas));
        helper.succeed();
    }
}
