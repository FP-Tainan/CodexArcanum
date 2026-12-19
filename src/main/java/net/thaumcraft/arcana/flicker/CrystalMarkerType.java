package net.thaumcraft.arcana.flicker;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

/**
 * Os oito <b>Cristais Marcadores</b> do transporte de itens: as metades 0 a 7 do {@code BlockCrystalMarker}.
 *
 * <p>Os de <b>entrada</b> dizem de onde o Flicker do Ar tira; os de <b>saída</b>, para onde leva. Os de filtro
 * guardam até nove itens que dizem quais coisas valem (e, nos de regular, quantas).
 */
public enum CrystalMarkerType {
    /** Entrada: tira tudo. */
    IMPORT("import", true, false, false, 0xF0B003),
    /** Saída: aceita tudo. */
    EXPORT("export", false, true, false, 0x1A1AE0),
    /** Saída que só aceita o que o baú já tem. */
    LIKE_EXPORT("like_export", false, true, false, 0x1AA600),
    /** Saída que só aceita o que está no filtro. */
    SET_EXPORT("set_export", false, true, true, 0x16B8E0),
    /** Saída que enche só até a quantidade do filtro. */
    REGULATE_EXPORT("regulate_export", false, true, true, 0x8F14A8),
    /** Os dois: enche até a quantidade do filtro e entrega o que passar dela. */
    REGULATE_MULTI("regulate_multi", true, true, true, 0xEB9C4D),
    /** Entrada que só tira o que está no filtro. */
    SET_IMPORT("set_import", true, false, true, 0xFF0000),
    /** Saída final: aceita tudo, sempre por último. */
    FINAL_EXPORT("final_export", false, true, false, 0xFFFFFF);

    public final String name;
    public final boolean input;
    public final boolean output;
    public final boolean filtered;
    public final int color;

    CrystalMarkerType(String name, boolean input, boolean output, boolean filtered, int color) {
        this.name = name;
        this.input = input;
        this.output = output;
        this.filtered = filtered;
        this.color = color;
    }

    /** O nível de luz: 3 nos simples, 4 nos de filtro, 5 nos de regular, como no original. */
    public int light() {
        return switch (this) {
            case IMPORT, EXPORT, FINAL_EXPORT -> 3;
            case LIKE_EXPORT, SET_EXPORT, SET_IMPORT -> 4;
            case REGULATE_EXPORT, REGULATE_MULTI -> 5;
        };
    }

    /** Se um marcador de entrada deixa sair aquele item do baú dele. */
    public boolean canExport(CrystalMarkerBlockEntity marca, ItemStack pilha, Container baú) {
        return switch (this) {
            case IMPORT -> true;
            case REGULATE_MULTI -> marca.filterHas(pilha)
                    && marca.filterCount(pilha) < CrystalMarkerBlockEntity.likeCount(baú, pilha, marca.face());
            case SET_IMPORT -> marca.filterHas(pilha);
            default -> false;
        };
    }

    /** Quanto de uma pilha um marcador de saída aceita no baú dele, e põe lá. */
    public int accept(CrystalMarkerBlockEntity marca, Container baú, ItemStack pilha) {
        int cabe = switch (this) {
            case EXPORT, FINAL_EXPORT -> pilha.getCount();
            case LIKE_EXPORT -> CrystalMarkerBlockEntity.likeCount(baú, pilha, marca.face()) > 0 ? pilha.getCount() : 0;
            case SET_EXPORT -> marca.filterHas(pilha) ? pilha.getCount() : 0;
            case REGULATE_EXPORT, REGULATE_MULTI -> marca.filterHas(pilha)
                    ? Math.min(pilha.getCount(),
                    marca.filterCount(pilha) - CrystalMarkerBlockEntity.likeCount(baú, pilha, marca.face())) : 0;
            default -> 0;
        };
        if (cabe <= 0) return 0;
        ItemStack sobra = HopperBlockEntity.addItem(null, baú, pilha.copyWithCount(cabe), marca.face());
        int foi = cabe - sobra.getCount();
        if (foi > 0) baú.setChanged();
        return foi;
    }
}
