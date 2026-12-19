package net.thaumcraft.arcana.client.boss;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.thaumcraft.arcana.boss.GuardianAction;

/** O que o desenho de um Guardião precisa: a ação, há quanto tempo está nela, e os detalhes de cada um. */
public class GuardianRenderState extends LivingEntityRenderState {
    public GuardianAction ação = GuardianAction.IDLE;
    /** As batidas na ação, com a fração da batida corrente. */
    public float tempo;
    /** O Guardião da Terra: o braço do Golpe, e se a pedra está na mão. */
    public boolean braçoEsquerdo;
    public boolean pedra;
    /** O Guardião da Água: se é uma cópia, que gira os orbes para o outro lado. */
    public boolean cópia;
    /** O Guardião da Natureza: se a foice está na mão. */
    public boolean foice = true;
    /** O Guardião do Inverno: os braços que não estão no ar. */
    public boolean braçoE = true, braçoD = true;
    /** O Guardião do Fogo debaixo da terra. */
    public boolean debaixo;
    /** Para onde a runa do Guardião Arcano está virada, em radianos. */
    public float runa;
    /** O Guardião do Fim: o relógio das asas (com a fração da batida), o passo delas, e se batem agora. */
    public float asas, passoAsas;
    public boolean asasBatem;
}
