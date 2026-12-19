package net.thaumcraft.arcana.mob;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.thaumcraft.registry.TCParticles;

/**
 * A <b>Dríade</b>: o {@code EntityDryad}. Uma moça da mata que foge de quem bate e segue quem traz uma muda.
 *
 * <p>Não ataca ninguém. Às vezes solta uma faísca verde em cima da cabeça. Morta, deixa uma essência de vida
 * uma vez em dez; a essência de natureza do original nunca cai, porque a conta dele sorteia de zero a zero.
 */
public class DryadEntity extends PathfinderMob {
    public DryadEntity(EntityType<? extends DryadEntity> tipo, Level level) {
        super(tipo, level);
    }

    /**
     * Vinte de vida e a velocidade de base do 1.7.10, que o original não mexia. E o alcance da isca, que o jogo de
     * hoje lê num atributo: sem ele, a Dríade derruba o servidor na primeira vez que procura quem segura uma muda.
     * Os dez blocos são os dos animais do jogo.
     */
    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.TEMPT_RANGE, 10.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 0.68));
        this.goalSelector.addGoal(1, new TemptGoal(this, 0.5, pilha -> pilha.is(ItemTags.SAPLINGS), false));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.5));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        // uma faísca verde em cima da cabeça, uma vez em cem
        if (this.level().isClientSide() && this.random.nextInt(100) == 3) {
            this.level().addParticle(ColorParticleOption.create(TCParticles.SPELL, 0xFF1ACC1A),
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.4, this.getY() + 2.0,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.4, 0.0, 0.02, 0.0);
        }
    }
}
