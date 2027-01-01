// O acabamento de um molde de aldeia: o que no jogo se ajeita sozinho quando se põe um bloco, e num molde não.
//
// O salto-de-encaixe põe as peças sem avisar os vizinhos. Vidraça, grade e cerca ficam como o molde disser, e por
// isso as ligações delas têm de vir prontas; e a tocha que o original deixava encostada na parede tem de ser a de
// parede. No fim, o que precisa de apoio e não o tem é erro, e o molde não sai.

/** Os blocos de face cheia que estes prédios usam. */
const CHEIO = /(planks|_log|cobblestone|sandstone|podzol)$/;
const VIDRO = /:(glass_pane|iron_bars)$/;
const CERCA = /_fence$/;
const LADOS = { north: [0, 0, -1], south: [0, 0, 1], west: [-1, 0, 0], east: [1, 0, 0] };
const OPOSTO = { north: 'south', south: 'north', west: 'east', east: 'west' };

/**
 * @param paleta a paleta do molde, que pode crescer
 * @param bloco  (nome, props) => índice na paleta
 * @param pano   os índices, na ordem do ind
 */
function acabamento({ paleta, bloco, pano, ind, LARGURA, ALTURA, FUNDO }) {
  const dentro = (x, y, z) => x >= 0 && x < LARGURA && y >= 0 && y < ALTURA && z >= 0 && z < FUNDO;
  const em = (x, y, z) => dentro(x, y, z) ? paleta[pano[ind(x, y, z)]] : { Name: 'minecraft:structure_void' };
  const ao = (x, y, z, lado) => em(x + LADOS[lado][0], y + LADOS[lado][1], z + LADOS[lado][2]);
  const cheio = b => CHEIO.test(b.Name);
  /** Se a face de cima segura alguma coisa. */
  const segura = b => cheio(b) || (b.Properties && (b.Properties.half === 'top' || b.Properties.type === 'top'));
  const erros = [];

  const cada = faz => {
    for (let y = 0; y < ALTURA; y++)
      for (let z = 0; z < FUNDO; z++)
        for (let x = 0; x < LARGURA; x++) faz(x, y, z, em(x, y, z));
  };

  cada((x, y, z, b) => {
    const nome = b.Name;
    if (VIDRO.test(nome) || CERCA.test(nome)) {
      const igual = VIDRO.test(nome) ? VIDRO : CERCA;
      const props = { waterlogged: 'false' };
      for (const lado of Object.keys(LADOS)) {
        const v = ao(x, y, z, lado);
        props[lado] = String(igual.test(v.Name) || cheio(v));
      }
      pano[ind(x, y, z)] = bloco(nome, props);
    } else if (nome === 'minecraft:torch' && !segura(em(x, y - 1, z))) {
      const parede = Object.keys(LADOS).find(lado => cheio(ao(x, y, z, lado)));
      if (parede) pano[ind(x, y, z)] = bloco('minecraft:wall_torch', { facing: OPOSTO[parede] });
      else erros.push('tocha no ar em ' + [x, y, z]);
    }
  });

  cada((x, y, z, b) => {
    if (/:(ladder|wall_torch|\w+_wall_sign)$/.test(b.Name) && !cheio(ao(x, y, z, OPOSTO[b.Properties.facing]))) {
      erros.push(b.Name + ' sem parede em ' + [x, y, z]);
    }
    if (/_door$/.test(b.Name) && b.Properties.half === 'lower' && !cheio(em(x, y - 1, z))) erros.push('porta sem chão em ' + [x, y, z]);
  });
  if (erros.length) throw new Error(erros.join('; '));
}

module.exports = { acabamento };
