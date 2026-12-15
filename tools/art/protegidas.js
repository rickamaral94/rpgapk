// Artes pintadas que os geradores procedurais nunca podem sobrescrever.
// Vale para qualquer pasta de saída: o nome basta.
const fs = require('fs');
const path = require('path');

const ARTE = path.join(__dirname, '../../arte');
const PINTURAS = new Set(
  fs.readdirSync(ARTE, { withFileTypes: true })
    .filter((d) => d.isDirectory())
    .flatMap((d) => fs.readdirSync(path.join(ARTE, d.name)))
    .filter((f) => f.endsWith('.png'))
    .map((f) => f.slice(0, -4)),
);

/**
 * Verdadeiro quando a imagem é uma pintura da coleção. São três casos:
 * - existe PNG original em arte/;
 * - é um retrato jogável: os 40 são pinturas, e o desenho procedural antigo nunca volta, mesmo se o JPG sumir;
 * - é a capa inicial, composta das capas pintadas por compose-capa-inicio.py.
 */
function protegida(name) {
  return PINTURAS.has(name) || name === 'capa_inicio' || name.startsWith('retrato_');
}

module.exports = { protegida, PINTURAS };
