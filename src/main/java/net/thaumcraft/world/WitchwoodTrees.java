package net.thaumcraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.thaumcraft.arcana.ArcanaBlocks;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * As duas árvores de madeira-de-bruxa: o {@code WitchwoodTreeHuge} e o {@code WitchwoodTreeSmall} da
 * 1.4.0.009.
 *
 * <p>A <b>grande</b> é a "árvore grande" do jogo de 2014 — o carvalho de galhos — feita de madeira-de-bruxa:
 * um tronco de cinco a dezoito de altura, galhos que saem dele em diagonal, e bolas de folhas na ponta de
 * cada galho. A conta é a do original, linha a linha, com o mesmo sorteio; só muda a mão que pousa o bloco.
 *
 * <p>A <b>pequena</b> é o carvalho comum, com tronco de quatro a seis. Ela só nasce dentro da Floresta de
 * Madeira-de-Bruxa, nove vezes em cada dez; a décima é uma grande.
 *
 * <p><b>As folhas saem com a distância já contada.</b> A folha de hoje guarda a que distância está de uma
 * tora e cai quando passa de seis; a de 2014 não guardava nada e só olhava à volta quando algo lhe mexia.
 * Pousada sem a conta, toda folha nasceria "longe" e cairia na primeira batida — e por isso, no fim, o
 * gerador mede a distância de cada uma, pelas folhas, até a tora mais perto. As que ficam soltas no ar,
 * sem galho que lhes chegue, caem com o tempo, como no jogo de hoje.
 */
public final class WitchwoodTrees {

    private WitchwoodTrees() {
    }

    /** A árvore grande: é a que a muda faz e a que nasce sozinha pelo mundo. */
    public static boolean huge(LevelAccessor nível, RandomSource sorte, BlockPos base) {
        return new Grande(nível, sorte.nextLong()).generate(base.getX(), base.getY(), base.getZ());
    }

    /** E a pequena, que só a floresta tem. */
    public static boolean small(LevelAccessor nível, RandomSource sorte, BlockPos base) {
        Obra obra = new Obra(nível);
        int x = base.getX(), y = base.getY(), z = base.getZ();
        int altura = sorte.nextInt(3) + 4;
        if (y < nível.getMinY() + 1 || y + altura + 1 > nível.getMaxY()) return false;

        for (int j = y; j <= y + 1 + altura; j++) {
            int raio = 1;
            if (j == y) raio = 0;
            if (j >= y + 1 + altura - 2) raio = 2;
            for (int i = x - raio; i <= x + raio; i++) {
                for (int k = z - raio; k <= z + raio; k++) {
                    if (!replaceable(nível.getBlockState(new BlockPos(i, j, k)))) return false;
                }
            }
        }

        BlockPos chão = new BlockPos(x, y - 1, z);
        if (!soil(nível, base) || y >= nível.getMaxY() - altura - 1) return false;
        // o onPlantGrow do Forge: a relva e a terra lavrada debaixo do tronco viram terra
        BlockState solo = nível.getBlockState(chão);
        if (solo.is(Blocks.GRASS_BLOCK) || solo.is(Blocks.FARMLAND)) {
            nível.setBlock(chão, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
        }

        for (int j = y - 3 + altura; j <= y + altura; j++) {
            int camada = j - (y + altura);
            int raio = 1 - camada / 2;
            for (int i = x - raio; i <= x + raio; i++) {
                int dx = i - x;
                for (int k = z - raio; k <= z + raio; k++) {
                    int dz = k - z;
                    if (Math.abs(dx) != raio || Math.abs(dz) != raio || sorte.nextInt(2) != 0 && camada != 0) {
                        BlockState aí = nível.getBlockState(new BlockPos(i, j, k));
                        if (aí.isAir() || aí.is(BlockTags.LEAVES)) obra.leaf(new BlockPos(i, j, k));
                    }
                }
            }
        }
        for (int j = 0; j < altura; j++) {
            BlockPos onde = new BlockPos(x, y + j, z);
            BlockState aí = nível.getBlockState(onde);
            if (aí.isAir() || aí.is(BlockTags.LEAVES)) obra.log(onde, Direction.Axis.Y);
        }
        obra.finish();
        return true;
    }

    /** O chão onde uma muda ficaria: o {@code canSustainPlant} com a muda do jogo. */
    static boolean soil(LevelAccessor nível, BlockPos base) {
        return Blocks.OAK_SAPLING.defaultBlockState().canSurvive(nível, base);
    }

    /** O {@code isReplaceable} do gerador de árvores de 2014: ar, folha, tora, relva, terra, muda e cipó. */
    private static boolean replaceable(BlockState aí) {
        return aí.isAir() || aí.is(BlockTags.LEAVES) || aí.is(BlockTags.LOGS) || aí.is(Blocks.GRASS_BLOCK)
                || aí.is(Blocks.DIRT) || aí.is(BlockTags.SAPLINGS) || aí.is(Blocks.VINE);
    }

    /**
     * O que uma árvore pousa: as toras na hora, as folhas no fim, já com a distância delas.
     *
     * <p>Adiar as folhas não muda a árvore: o gerador só pergunta ao mundo se uma casa tem ar ou folha, e
     * isso é verdade antes e depois de ela ter uma folha nossa.
     */
    private static final class Obra {
        private final LevelAccessor nível;
        private final Set<BlockPos> toras = new LinkedHashSet<>();
        private final Set<BlockPos> folhas = new LinkedHashSet<>();

        Obra(LevelAccessor nível) {
            this.nível = nível;
        }

        void log(BlockPos onde, Direction.Axis eixo) {
            this.nível.setBlock(onde, ArcanaBlocks.WITCHWOOD_LOG.defaultBlockState()
                    .setValue(RotatedPillarBlock.AXIS, eixo), Block.UPDATE_ALL);
            this.toras.add(onde.immutable());
            this.folhas.remove(onde);
        }

        void leaf(BlockPos onde) {
            if (!this.toras.contains(onde)) this.folhas.add(onde.immutable());
        }

        /** Mede, pelas folhas, a que distância cada uma está da tora mais perto, e pousa-as. */
        void finish() {
            Map<BlockPos, Integer> distância = new HashMap<>();
            ArrayDeque<BlockPos> fila = new ArrayDeque<>();
            for (BlockPos tora : this.toras) {
                distância.put(tora, 0);
                fila.add(tora);
            }
            while (!fila.isEmpty()) {
                BlockPos aqui = fila.poll();
                int d = distância.get(aqui);
                if (d >= LeavesBlock.DECAY_DISTANCE - 1) continue;
                for (Direction lado : Direction.values()) {
                    BlockPos ali = aqui.relative(lado);
                    if (this.folhas.contains(ali) && !distância.containsKey(ali)) {
                        distância.put(ali, d + 1);
                        fila.add(ali);
                    }
                }
            }
            BlockState folha = ArcanaBlocks.WITCHWOOD_LEAVES.defaultBlockState();
            for (BlockPos onde : this.folhas) {
                int d = distância.getOrDefault(onde, LeavesBlock.DECAY_DISTANCE);
                // longe demais do tronco para as contas de hoje: no original a folha nascida da árvore só
                // apodrecia quando algo mudava perto dela, e estas ficariam; aqui ficam também, como no TreeLeaves
                BlockState pousa = folha.setValue(LeavesBlock.DISTANCE, d)
                        .setValue(LeavesBlock.PERSISTENT, d >= LeavesBlock.DECAY_DISTANCE);
                this.nível.setBlock(onde, pousa,
                        Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    /** O {@code WitchwoodTreeHuge}, com os nomes de 2014 traduzidos e a conta intacta. */
    private static final class Grande {
        /** Os pares de eixos "outros": para cada eixo maior, os dois que andam com ele. */
        private static final byte[] OUTROS = {2, 0, 0, 1, 2, 1};

        private final LevelAccessor nível;
        private final Random sorte;
        private final Obra obra;
        private final int[] base = {0, 0, 0};
        private int heightLimit;
        private int height;
        private final double heightAttenuation = 0.818;
        private final double branchSlope = 0.68;
        private final double scaleWidth = 1.0;
        private final double leafDensity = 1.0;
        private final int heightLimitLimit = 14;
        private final int leafDistanceLimit = 5;
        private int[][] leafNodes;

        Grande(LevelAccessor nível, long semente) {
            this.nível = nível;
            this.sorte = new Random(semente);
            this.obra = new Obra(nível);
        }

        boolean generate(int x, int y, int z) {
            this.base[0] = x;
            this.base[1] = y;
            this.base[2] = z;
            this.heightLimit = 5 + this.sorte.nextInt(this.heightLimitLimit);
            if (!this.validTreeLocation()) return false;
            this.generateLeafNodeList();
            this.generateLeaves();
            this.generateTrunk();
            this.generateLeafNodeBases();
            this.obra.finish();
            return true;
        }

        private BlockState at(int[] p) {
            return this.nível.getBlockState(new BlockPos(p[0], p[1], p[2]));
        }

        /** O que um galho ou uma folha atravessa: ar, ou folha de madeira-de-bruxa. */
        private static boolean passable(BlockState aí) {
            return aí.isAir() || aí.is(ArcanaBlocks.WITCHWOOD_LEAVES);
        }

        private void generateLeafNodeList() {
            this.height = (int) (this.heightLimit * this.heightAttenuation);
            if (this.height >= this.heightLimit) this.height = this.heightLimit - 1;

            int porCamada = (int) (1.382 + Math.pow(this.leafDensity * this.heightLimit / 13.0, 2.0));
            if (porCamada < 1) porCamada = 1;

            int[][] nós = new int[porCamada * this.heightLimit][4];
            int j = this.base[1] + this.heightLimit - this.leafDistanceLimit;
            int k = 1;
            int topo = this.base[1] + this.height;
            int camada = j - this.base[1];
            nós[0][0] = this.base[0];
            nós[0][1] = j;
            nós[0][2] = this.base[2];
            nós[0][3] = topo;
            j--;

            while (camada >= 0) {
                int tentativa = 0;
                float tamanho = this.layerSize(camada);
                if (tamanho < 0.0f) {
                    j--;
                    camada--;
                    continue;
                }
                double meio = 0.5;
                while (tentativa < porCamada) {
                    double alcance = this.scaleWidth * tamanho * (this.sorte.nextFloat() + 0.328);
                    double ângulo = this.sorte.nextFloat() * 2.0 * Math.PI;
                    int nx = Mth.floor(alcance * Math.sin(ângulo) + this.base[0] + meio);
                    int nz = Mth.floor(alcance * Math.cos(ângulo) + this.base[2] + meio);
                    int[] nó = {nx, j, nz};
                    int[] acima = {nx, j + this.leafDistanceLimit, nz};
                    if (this.checkBlockLine(nó, acima) == -1) {
                        int[] pé = {this.base[0], this.base[1], this.base[2]};
                        double distância = Math.sqrt(Math.pow(Math.abs(this.base[0] - nó[0]), 2.0)
                                + Math.pow(Math.abs(this.base[2] - nó[2]), 2.0));
                        double queda = distância * this.branchSlope;
                        if (nó[1] - queda > topo) pé[1] = topo;
                        else pé[1] = (int) (nó[1] - queda);
                        if (this.checkBlockLine(pé, nó) == -1) {
                            nós[k][0] = nx;
                            nós[k][1] = j;
                            nós[k][2] = nz;
                            nós[k][3] = pé[1];
                            k++;
                        }
                    }
                    tentativa++;
                }
                j--;
                camada--;
            }
            this.leafNodes = new int[k][4];
            System.arraycopy(nós, 0, this.leafNodes, 0, k);
        }

        private void genTreeLayer(int x, int y, int z, float raio, int eixo) {
            int r = (int) (raio + 0.618);
            byte a = OUTROS[eixo];
            byte b = OUTROS[eixo + 3];
            int[] centro = {x, y, z};
            int[] p = {0, 0, 0};
            p[eixo] = centro[eixo];
            for (int i = -r; i <= r; i++) {
                p[a] = centro[a] + i;
                for (int k = -r; k <= r; k++) {
                    double d = Math.pow(Math.abs(i) + 0.5, 2.0) + Math.pow(Math.abs(k) + 0.5, 2.0);
                    if (d > raio * raio) continue;
                    p[b] = centro[b] + k;
                    if (passable(this.at(p))) this.obra.leaf(new BlockPos(p[0], p[1], p[2]));
                }
            }
        }

        private float layerSize(int camada) {
            if (camada < this.heightLimit * 0.3) return -1.618f;
            float metade = this.heightLimit / 2.0f;
            float falta = this.heightLimit / 2.0f - camada;
            float r;
            if (falta == 0.0f) r = metade;
            else if (Math.abs(falta) >= metade) r = 0.0f;
            else r = (float) Math.sqrt(Math.pow(Math.abs(metade), 2.0) - Math.pow(Math.abs(falta), 2.0));
            return r * 0.5f;
        }

        private float leafSize(int camada) {
            if (camada < 0 || camada >= this.leafDistanceLimit) return -1.0f;
            return camada != 0 && camada != this.leafDistanceLimit - 1 ? 3.0f : 2.0f;
        }

        private void generateLeafNode(int x, int y, int z) {
            for (int camada = y; camada < y + this.leafDistanceLimit; camada++) {
                this.genTreeLayer(x, camada, z, this.leafSize(camada - y), 1);
            }
        }

        private void placeBlockLine(int[] de, int[] para) {
            int[] delta = {0, 0, 0};
            byte maior = 0;
            for (byte i = 0; i < 3; i++) {
                delta[i] = para[i] - de[i];
                if (Math.abs(delta[i]) > Math.abs(delta[maior])) maior = i;
            }
            if (delta[maior] == 0) return;
            byte a = OUTROS[maior];
            byte b = OUTROS[maior + 3];
            int passo = delta[maior] > 0 ? 1 : -1;
            double ta = (double) delta[a] / delta[maior];
            double tb = (double) delta[b] / delta[maior];
            int[] p = {0, 0, 0};
            for (int j = 0, fim = delta[maior] + passo; j != fim; j += passo) {
                p[maior] = Mth.floor(de[maior] + j + 0.5);
                p[a] = Mth.floor(de[a] + j * ta + 0.5);
                p[b] = Mth.floor(de[b] + j * tb + 0.5);
                // o eixo da tora: o do lado para que o galho mais anda, ou de pé no começo dele
                int ax = Math.abs(p[0] - de[0]);
                int az = Math.abs(p[2] - de[2]);
                int m = Math.max(ax, az);
                Direction.Axis eixo = Direction.Axis.Y;
                if (m > 0) eixo = ax == m ? Direction.Axis.X : Direction.Axis.Z;
                this.obra.log(new BlockPos(p[0], p[1], p[2]), eixo);
            }
        }

        private void generateLeaves() {
            for (int[] nó : this.leafNodes) this.generateLeafNode(nó[0], nó[1], nó[2]);
        }

        private boolean leafNodeNeedsBase(int altura) {
            return altura >= this.heightLimit * 0.2;
        }

        private void generateTrunk() {
            int[] pé = {this.base[0], this.base[1], this.base[2]};
            int[] topo = {this.base[0], this.base[1] + this.height, this.base[2]};
            this.placeBlockLine(pé, topo);
        }

        private void generateLeafNodeBases() {
            int[] pé = {this.base[0], this.base[1], this.base[2]};
            for (int[] nó : this.leafNodes) {
                int[] ponta = {nó[0], nó[1], nó[2]};
                pé[1] = nó[3];
                if (this.leafNodeNeedsBase(pé[1] - this.base[1])) this.placeBlockLine(pé, ponta);
            }
        }

        /** Até onde se anda em linha reta sem bater em nada: -1 se se chega ao fim. */
        private int checkBlockLine(int[] de, int[] para) {
            int[] delta = {0, 0, 0};
            byte maior = 0;
            for (byte i = 0; i < 3; i++) {
                delta[i] = para[i] - de[i];
                if (Math.abs(delta[i]) > Math.abs(delta[maior])) maior = i;
            }
            if (delta[maior] == 0) return -1;
            byte a = OUTROS[maior];
            byte b = OUTROS[maior + 3];
            int passo = delta[maior] > 0 ? 1 : -1;
            double ta = (double) delta[a] / delta[maior];
            double tb = (double) delta[b] / delta[maior];
            int[] p = {0, 0, 0};
            int j = 0;
            int fim = delta[maior] + passo;
            for (; j != fim; j += passo) {
                p[maior] = de[maior] + j;
                p[a] = Mth.floor(de[a] + j * ta);
                p[b] = Mth.floor(de[b] + j * tb);
                if (!passable(this.at(p))) break;
            }
            return j == fim ? -1 : Math.abs(j);
        }

        private boolean validTreeLocation() {
            int[] pé = {this.base[0], this.base[1], this.base[2]};
            int[] topo = {this.base[0], this.base[1] + this.heightLimit - 1, this.base[2]};
            if (!soil(this.nível, new BlockPos(pé[0], pé[1], pé[2]))) return false;
            int livre = this.checkBlockLine(pé, topo);
            if (livre == -1) return true;
            if (livre < 6) return false;
            this.heightLimit = livre;
            return true;
        }
    }
}
