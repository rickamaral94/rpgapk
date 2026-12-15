// Arte original da aventura medieval "A Coroa de Brasa": cenas, criaturas, retratos e mapa,
// tudo em SVG procedural, renderizado para JPEG com o Chromium do Playwright.
// Uso: node tools/art/generate-art-medieval.js app/src/main/assets/img
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

const OUT = process.argv[2] || 'app/src/main/assets/img';
const { protegida } = require('./protegidas');
fs.mkdirSync(OUT, { recursive: true });

let seed = 7;
const rnd = () => { seed = (seed * 16807) % 2147483647; return (seed - 1) / 2147483646; };
const R = (a, b) => a + rnd() * (b - a);
const pick = (arr) => arr[Math.floor(rnd() * arr.length)];
const W = 1024, H = 576;

const grad = (id, stops, vertical = true) => `<linearGradient id="${id}" x1="0" y1="0" x2="${vertical ? 0 : 1}" y2="${vertical ? 1 : 0}">${stops.map((c, i) => `<stop offset="${i / (stops.length - 1)}" stop-color="${c}"/>`).join('')}</linearGradient>`;
const rgrad = (id, inner, outer, op = 0) => `<radialGradient id="${id}"><stop offset="0" stop-color="${inner}"/><stop offset="1" stop-color="${outer}" stop-opacity="${op}"/></radialGradient>`;
const defs = (extra = '') => `<defs>
  <filter id="blur3"><feGaussianBlur stdDeviation="3"/></filter>
  <filter id="blur8"><feGaussianBlur stdDeviation="8"/></filter>
  <filter id="blur20"><feGaussianBlur stdDeviation="20"/></filter>
  <filter id="grain"><feTurbulence type="fractalNoise" baseFrequency="0.9" numOctaves="2" result="n"/><feColorMatrix type="saturate" values="0"/><feComponentTransfer><feFuncA type="table" tableValues="0 0.07"/></feComponentTransfer><feBlend in="SourceGraphic" mode="multiply"/></filter>
  ${rgrad('glowFire', '#ffb04a', '#ff7a1a')}${rgrad('glowGreen', '#9dff9a', '#3aff6a')}${rgrad('glowMoon', '#fff7d6', '#fff7d6')}${rgrad('glowBlue', '#9ad0ff', '#4a90ff')}${rgrad('glowRed', '#ff6a3a', '#ff2a0a')}
  ${extra}</defs>`;

// ---------- elementos ----------
const stars = (n, maxY) => Array.from({ length: n }, () => `<circle cx="${R(0, W)}" cy="${R(0, maxY)}" r="${R(0.5, 1.8)}" fill="#fff" opacity="${R(0.3, 0.9)}"/>`).join('');
const moon = (x, y, r) => `<circle cx="${x}" cy="${y}" r="${r * 3}" fill="url(#glowMoon)" opacity="0.6"/><circle cx="${x}" cy="${y}" r="${r}" fill="#f3ecd2"/>`;
function ridge(y, amp, color, step = 60, op = 1) { let d = `M0 ${H} L0 ${y}`; for (let x = 0; x <= W + step; x += step) d += ` L${x} ${y + R(-amp, amp)}`; return `<path d="${d} L${W} ${H} Z" fill="${color}" opacity="${op}"/>`; }
function mountain(x, base, w, h, color, cleft = false, snow = null) {
  let s = `<path d="M${x - w / 2} ${base} L${x - w * 0.12} ${base - h * 0.95} L${x} ${base - h} L${x + w * 0.1} ${base - h * 0.9} L${x + w / 2} ${base} Z" fill="${color}"/>`;
  if (cleft) s += `<path d="M${x - 6} ${base - h + 4} L${x + 14} ${base - h * 0.55} L${x - 4} ${base - h * 0.3} L${x + 8} ${base}" stroke="#1a0c08" stroke-width="10" fill="none"/><path d="M${x - 4} ${base - h + 6} L${x + 10} ${base - h * 0.55}" stroke="#ff6a2a" stroke-width="3" opacity="0.8"/>`;
  if (snow) s += `<path d="M${x - w * 0.12} ${base - h * 0.95} L${x} ${base - h} L${x + w * 0.1} ${base - h * 0.9} L${x + w * 0.153} ${base - h * 0.78} L${x + w * 0.1} ${base - h * 0.82} L${x + w * 0.06} ${base - h * 0.76} L${x + w * 0.01} ${base - h * 0.83} L${x - w * 0.05} ${base - h * 0.77} L${x - w * 0.1} ${base - h * 0.84} L${x - w * 0.18} ${base - h * 0.8} Z" fill="${snow}" opacity="0.9"/>`;
  return s;
}
function smoke(x, y, n = 8, color = '#7a5a5a') { let s = ''; for (let i = 0; i < n; i++) s += `<ellipse cx="${x + i * R(6, 18)}" cy="${y - i * 28}" rx="${20 + i * 9}" ry="${14 + i * 5}" fill="${color}" opacity="${0.55 - i * 0.05}" filter="url(#blur8)"/>`; return s; }
function fog(y, n, color = '#dfe7ec', op = 0.3) { let s = ''; for (let i = 0; i < n; i++) s += `<ellipse cx="${R(-100, W + 100)}" cy="${y + R(-40, 40)}" rx="${R(120, 300)}" ry="${R(20, 50)}" fill="${color}" opacity="${R(op * 0.5, op)}" filter="url(#blur20)"/>`; return s; }
function tree(x, y, s, color = '#1c2a1c', trunk = '#2a1d14') {
  return `<rect x="${x - 5 * s}" y="${y - 40 * s}" width="${10 * s}" height="${40 * s}" fill="${trunk}"/>` +
    [0, 1, 2].map(i => `<path d="M${x - (38 - i * 8) * s} ${y - (30 + i * 30) * s} L${x} ${y - (90 + i * 30) * s} L${x + (38 - i * 8) * s} ${y - (30 + i * 30) * s} Z" fill="${color}"/>`).join('');
}
function oak(x, y, s, color = '#24331f', trunk = '#2e2016') {
  return `<path d="M${x - 8 * s} ${y} L${x - 5 * s} ${y - 60 * s} L${x - 30 * s} ${y - 95 * s} M${x - 5 * s} ${y - 60 * s} L${x + 25 * s} ${y - 100 * s}" stroke="${trunk}" stroke-width="${12 * s}" fill="none"/>` +
    Array.from({ length: 7 }, () => `<circle cx="${x + R(-55, 55) * s}" cy="${y - R(80, 150) * s}" r="${R(28, 45) * s}" fill="${color}"/>`).join('');
}
function forest(y, n, color, s1 = 0.8, s2 = 1.4) { let s = ''; for (let i = 0; i < n; i++) s += tree(R(-20, W + 20), y + R(-10, 20), R(s1, s2), color); return s; }
function cottage(x, y, w, h, lit = true, wall = '#cdbb98', roof = '#a08040') {
  const win = lit ? '#ffcf70' : '#2a2a30';
  return `<rect x="${x}" y="${y}" width="${w}" height="${h}" fill="${wall}"/><path d="M${x - 10} ${y + 4} L${x + w / 2} ${y - h * 0.75} L${x + w + 10} ${y + 4} Z" fill="${roof}"/>` +
    Array.from({ length: 6 }, (_, i) => `<path d="M${x - 8 + i * (w + 16) / 6} ${y + 2} l${w * 0.08} ${-h * 0.12}" stroke="#7a5a28" stroke-width="2"/>`).join('') +
    `<rect x="${x + w * 0.15}" y="${y + h * 0.3}" width="${w * 0.2}" height="${h * 0.25}" fill="${win}"/><rect x="${x + w * 0.55}" y="${y + h * 0.4}" width="${w * 0.22}" height="${h * 0.6}" fill="#4a3020"/>` +
    (lit ? `<circle cx="${x + w * 0.25}" cy="${y + h * 0.42}" r="${w * 0.45}" fill="url(#glowFire)" opacity="0.35"/>` : '');
}
function village(x0, y, n, lit = true) { let s = '', x = x0; for (let i = 0; i < n; i++) { const w = R(50, 80), h = R(36, 52); s += cottage(x, y - h + R(-8, 8), w, h, lit && rnd() > 0.3); x += w + R(14, 40); } return s; }
function castle(x, y, s, color = '#3a3a44', lit = true, banner = '#151515') {
  const win = lit ? '#ffcf70' : '#15151a';
  let c = `<rect x="${x - 120 * s}" y="${y - 90 * s}" width="${240 * s}" height="${90 * s}" fill="${color}"/>`;
  for (let i = 0; i < 12; i++) c += `<rect x="${x - 120 * s + i * 20 * s}" y="${y - 100 * s}" width="${12 * s}" height="${12 * s}" fill="${color}"/>`;
  for (const tx of [-130, 110]) { c += `<rect x="${x + tx * s}" y="${y - 160 * s}" width="${30 * s}" height="${160 * s}" fill="${color}"/><path d="M${x + (tx - 6) * s} ${y - 160 * s} L${x + (tx + 15) * s} ${y - 205 * s} L${x + (tx + 36) * s} ${y - 160 * s} Z" fill="#2a1e1e"/><rect x="${x + (tx + 10) * s}" y="${y - 130 * s}" width="${8 * s}" height="${14 * s}" fill="${win}"/>`; }
  c += `<rect x="${x - 30 * s}" y="${y - 200 * s}" width="${60 * s}" height="${200 * s}" fill="${color}"/>`;
  for (let i = 0; i < 4; i++) c += `<rect x="${x - 30 * s + i * 16 * s}" y="${y - 212 * s}" width="${10 * s}" height="${12 * s}" fill="${color}"/>`;
  c += `<line x1="${x}" y1="${y - 212 * s}" x2="${x}" y2="${y - 260 * s}" stroke="#222" stroke-width="${3 * s}"/><path d="M${x} ${y - 260 * s} l${36 * s} ${8 * s} l${-36 * s} ${10 * s} Z" fill="${banner}"/><path d="M${x + 8 * s} ${y - 252 * s} l${8 * s} ${4 * s} l${-6 * s} ${3 * s}" stroke="#cfd3d8" stroke-width="${2 * s}" fill="none"/>`;
  c += `<path d="M${x - 22 * s} ${y} L${x - 22 * s} ${y - 40 * s} Q${x} ${y - 66 * s} ${x + 22 * s} ${y - 40 * s} L${x + 22 * s} ${y} Z" fill="#1a1410"/>`;
  for (const [wx, wy] of [[-10, -170], [-10, -140], [-80, -60], [70, -60]]) c += `<rect x="${x + wx * s}" y="${y + wy * s}" width="${8 * s}" height="${16 * s}" fill="${win}"/>`;
  return c;
}
function wizardTower(x, y, s, lit = true) {
  return `<path d="M${x - 40 * s} ${y} L${x - 28 * s} ${y - 300 * s} L${x + 28 * s} ${y - 300 * s} L${x + 40 * s} ${y} Z" fill="#1c1a24"/>` +
    `<path d="M${x - 44 * s} ${y - 300 * s} L${x} ${y - 400 * s} L${x + 44 * s} ${y - 300 * s} Z" fill="#2a1f3a"/>` +
    [0.2, 0.45, 0.7].map(f => `<rect x="${x - 8 * s}" y="${y - 300 * s * f - 30 * s}" width="${16 * s}" height="${24 * s}" fill="${lit ? '#9ad0ff' : '#101018'}" opacity="0.9"/>`).join('') +
    (lit ? `<circle cx="${x}" cy="${y - 290 * s}" r="${60 * s}" fill="url(#glowBlue)" opacity="0.45"/>` : '');
}
function hero(x, y, s, color = '#14161c', kind = 'sword') {
  let w = '';
  if (kind === 'sword') w = `<line x1="${x + 14 * s}" y1="${y - 20 * s}" x2="${x + 30 * s}" y2="${y - 70 * s}" stroke="#c8ccd4" stroke-width="${3 * s}"/>`;
  if (kind === 'bow') w = `<path d="M${x + 18 * s} ${y - 70 * s} Q${x + 34 * s} ${y - 40 * s} ${x + 18 * s} ${y - 10 * s}" stroke="#6a4a28" stroke-width="${3 * s}" fill="none"/><line x1="${x + 18 * s}" y1="${y - 70 * s}" x2="${x + 18 * s}" y2="${y - 10 * s}" stroke="#ddd" stroke-width="1"/>`;
  if (kind === 'staff') w = `<line x1="${x + 16 * s}" y1="${y}" x2="${x + 20 * s}" y2="${y - 85 * s}" stroke="#6a4a28" stroke-width="${3 * s}"/><circle cx="${x + 20 * s}" cy="${y - 88 * s}" r="${5 * s}" fill="#9ad0ff"/><circle cx="${x + 20 * s}" cy="${y - 88 * s}" r="${22 * s}" fill="url(#glowBlue)" opacity="0.7"/>`;
  if (kind === 'fire') w = `<circle cx="${x + 20 * s}" cy="${y - 40 * s}" r="${7 * s}" fill="#ffcf70"/><circle cx="${x + 20 * s}" cy="${y - 40 * s}" r="${30 * s}" fill="url(#glowFire)" opacity="0.8"/>`;
  if (kind === 'mace') w = `<line x1="${x + 14 * s}" y1="${y - 20 * s}" x2="${x + 24 * s}" y2="${y - 58 * s}" stroke="#6a4a28" stroke-width="${3 * s}"/><circle cx="${x + 24 * s}" cy="${y - 60 * s}" r="${6 * s}" fill="#d8c070"/>`;
  const head = kind === 'staff' ? `<path d="M${x - 12 * s} ${y - 48 * s} L${x} ${y - 82 * s} L${x + 12 * s} ${y - 48 * s} Z" fill="${color}"/><circle cx="${x}" cy="${y - 50 * s}" r="${8 * s}" fill="${color}"/>` : kind === 'bow' ? `<path d="M${x - 9 * s} ${y - 52 * s} Q${x} ${y - 75 * s} ${x + 9 * s} ${y - 52 * s} L${x + 7 * s} ${y - 40 * s} L${x - 7 * s} ${y - 40 * s} Z" fill="${color}"/>` : `<circle cx="${x}" cy="${y - 50 * s}" r="${8 * s}" fill="${color}"/>`;
  return `${head}<path d="M${x - 14 * s} ${y} L${x - 11 * s} ${y - 40 * s} Q${x} ${y - 46 * s} ${x + 11 * s} ${y - 40 * s} L${x + 14 * s} ${y} Z" fill="${color}"/>` + w + (kind === 'sword' ? `<ellipse cx="${x - 14 * s}" cy="${y - 25 * s}" rx="${8 * s}" ry="${12 * s}" fill="${color}" stroke="#8a7a5a" stroke-width="${1.5 * s}"/>` : '');
}
function party(x, y, s, color = '#0e1014') { return hero(x, y, s, color, 'sword') + hero(x + 45 * s, y + 4, s, color, 'bow') + hero(x + 90 * s, y, s, color, 'staff') + hero(x + 135 * s, y + 3, s, color, 'mace'); }
function goblin(x, y, s, color = '#2e3a1e', eyes = '#ffd84a') {
  return `<path d="M${x - 10 * s} ${y} L${x - 8 * s} ${y - 22 * s} Q${x} ${y - 26 * s} ${x + 8 * s} ${y - 22 * s} L${x + 10 * s} ${y} Z" fill="${color}"/><circle cx="${x}" cy="${y - 30 * s}" r="${8 * s}" fill="${color}"/>` +
    `<path d="M${x - 7 * s} ${y - 32 * s} L${x - 22 * s} ${y - 40 * s} L${x - 6 * s} ${y - 27 * s} Z M${x + 7 * s} ${y - 32 * s} L${x + 22 * s} ${y - 40 * s} L${x + 6 * s} ${y - 27 * s} Z" fill="${color}"/>` +
    `<circle cx="${x - 3 * s}" cy="${y - 31 * s}" r="${1.6 * s}" fill="${eyes}"/><circle cx="${x + 3 * s}" cy="${y - 31 * s}" r="${1.6 * s}" fill="${eyes}"/><line x1="${x + 10 * s}" y1="${y}" x2="${x + 14 * s}" y2="${y - 45 * s}" stroke="#4a3020" stroke-width="${2 * s}"/>`;
}
function skeleton(x, y, s, op = 1, eye = '#7aff8a') {
  const b = '#d8d0b8';
  return `<g opacity="${op}"><circle cx="${x}" cy="${y - 52 * s}" r="${8 * s}" fill="${b}"/><circle cx="${x - 3 * s}" cy="${y - 53 * s}" r="${2 * s}" fill="${eye}"/><circle cx="${x + 3 * s}" cy="${y - 53 * s}" r="${2 * s}" fill="${eye}"/>` +
    `<line x1="${x}" y1="${y - 44 * s}" x2="${x}" y2="${y - 18 * s}" stroke="${b}" stroke-width="${3 * s}"/>` +
    [0, 1, 2].map(i => `<line x1="${x - 8 * s}" y1="${y - (38 - i * 6) * s}" x2="${x + 8 * s}" y2="${y - (38 - i * 6) * s}" stroke="${b}" stroke-width="${2 * s}"/>`).join('') +
    `<path d="M${x - 12 * s} ${y - 40 * s} L${x - 16 * s} ${y - 20 * s} M${x + 12 * s} ${y - 40 * s} L${x + 18 * s} ${y - 24 * s} M${x} ${y - 18 * s} L${x - 8 * s} ${y} M${x} ${y - 18 * s} L${x + 8 * s} ${y}" stroke="${b}" stroke-width="${2.5 * s}"/>` +
    `<line x1="${x + 18 * s}" y1="${y - 24 * s}" x2="${x + 30 * s}" y2="${y - 60 * s}" stroke="#8a7a6a" stroke-width="${3 * s}"/><circle cx="${x}" cy="${y - 52 * s}" r="${20 * s}" fill="url(#glowGreen)" opacity="0.25"/></g>`;
}
function orc(x, y, s, color = '#3e4a30') {
  return `<path d="M${x - 18 * s} ${y} L${x - 15 * s} ${y - 46 * s} Q${x} ${y - 54 * s} ${x + 15 * s} ${y - 46 * s} L${x + 18 * s} ${y} Z" fill="${color}"/><circle cx="${x}" cy="${y - 58 * s}" r="${11 * s}" fill="${color}"/>` +
    `<path d="M${x - 4 * s} ${y - 52 * s} l-2 ${-5 * s} M${x + 4 * s} ${y - 52 * s} l2 ${-5 * s}" stroke="#eee" stroke-width="${2 * s}"/>` +
    `<line x1="${x + 18 * s}" y1="${y - 10 * s}" x2="${x + 28 * s}" y2="${y - 70 * s}" stroke="#4a3020" stroke-width="${3 * s}"/><path d="M${x + 26 * s} ${y - 72 * s} q${14 * s} ${6 * s} 0 ${18 * s} q${-6 * s} ${-9 * s} 0 ${-18 * s}" fill="#aab"/>`;
}
function tent(x, y, w, h, color = '#7a5a3a') { return `<path d="M${x - w / 2} ${y} L${x} ${y - h} L${x + w / 2} ${y} Z" fill="${color}"/><path d="M${x} ${y - h} L${x - w * 0.12} ${y} L${x + w * 0.12} ${y} Z" fill="#2a1a10"/><line x1="${x}" y1="${y - h}" x2="${x}" y2="${y - h - 16}" stroke="#3a2a1a" stroke-width="3"/>`; }
function campfire(x, y, s = 1) { return `<circle cx="${x}" cy="${y - 10 * s}" r="${90 * s}" fill="url(#glowFire)" opacity="0.55"/><path d="M${x - 16 * s} ${y} l${16 * s} ${-40 * s} l${16 * s} ${40 * s} Z" fill="#ff9a30"/><path d="M${x - 8 * s} ${y} l${8 * s} ${-24 * s} l${8 * s} ${24 * s} Z" fill="#ffe08a"/><path d="M${x - 22 * s} ${y + 4} l${44 * s} -6 M${x - 22 * s} ${y - 2} l${44 * s} 8" stroke="#3a2416" stroke-width="${5 * s}"/>`; }
function web(cx, cy, r, op = 0.5) { let s = ''; for (let i = 0; i < 10; i++) { const a = i * Math.PI / 5; s += `<line x1="${cx}" y1="${cy}" x2="${cx + Math.cos(a) * r}" y2="${cy + Math.sin(a) * r}" stroke="#dfe4ea" stroke-width="1.2" opacity="${op}"/>`; } for (let k = 1; k <= 5; k++) { let d = ''; for (let i = 0; i <= 10; i++) { const a = i * Math.PI / 5; const rr = r * k / 5; d += `${i ? 'L' : 'M'}${cx + Math.cos(a) * rr} ${cy + Math.sin(a) * rr} `; } s += `<path d="${d}" stroke="#dfe4ea" stroke-width="1" fill="none" opacity="${op}"/>`; } return s; }
function spider(x, y, s, color = '#0c0a0e') { let legs = ''; for (let i = 0; i < 4; i++) for (const d of [-1, 1]) legs += `<path d="M${x} ${y} q${d * (30 + i * 8) * s} ${(-30 + i * 14) * s} ${d * (50 + i * 10) * s} ${(10 + i * 14) * s}" stroke="${color}" stroke-width="${4 * s}" fill="none"/>`; return legs + `<ellipse cx="${x}" cy="${y + 12 * s}" rx="${22 * s}" ry="${26 * s}" fill="${color}"/><circle cx="${x}" cy="${y - 10 * s}" r="${13 * s}" fill="${color}"/>` + [-6, -2, 2, 6].map(dx => `<circle cx="${x + dx * s}" cy="${y - 12 * s}" r="${1.6 * s}" fill="#ff4a4a"/>`).join(''); }
function dragonSleeping(x, y, s, color = '#7a2a1a', eyeOpen = false) {
  return `<ellipse cx="${x}" cy="${y}" rx="${260 * s}" ry="${90 * s}" fill="${color}"/>` +
    `<path d="M${x + 200 * s} ${y - 10 * s} Q${x + 330 * s} ${y - 40 * s} ${x + 350 * s} ${y + 40 * s} L${x + 250 * s} ${y + 50 * s} Z" fill="${color}"/>` +
    `<path d="M${x + 330 * s} ${y - 4 * s} l${30 * s} ${-60 * s} l${6 * s} ${50 * s} Z M${x + 300 * s} ${y - 20 * s} l${10 * s} ${-55 * s} l${14 * s} ${48 * s} Z" fill="#3a1a12"/>` +
    `<path d="M${x - 260 * s} ${y + 20 * s} Q${x - 380 * s} ${y + 60 * s} ${x - 330 * s} ${y + 90 * s}" stroke="${color}" stroke-width="${30 * s}" fill="none" stroke-linecap="round"/>` +
    Array.from({ length: 9 }, (_, i) => `<path d="M${x - 200 * s + i * 45 * s} ${y - 82 * s} l${14 * s} ${-28 * s} l${14 * s} ${28 * s} Z" fill="#4a1a10"/>`).join('') +
    `<path d="M${x - 80 * s} ${y - 70 * s} Q${x - 20 * s} ${y - 220 * s} ${x + 120 * s} ${y - 80 * s} Z" fill="#5a1e14" opacity="0.9"/>` +
    (eyeOpen ? `<ellipse cx="${x + 300 * s}" cy="${y + 10 * s}" rx="${14 * s}" ry="${8 * s}" fill="#ffd24a"/><ellipse cx="${x + 300 * s}" cy="${y + 10 * s}" rx="${3 * s}" ry="${8 * s}" fill="#1a0a04"/><circle cx="${x + 300 * s}" cy="${y + 10 * s}" r="${40 * s}" fill="url(#glowFire)" opacity="0.5"/>` : `<path d="M${x + 288 * s} ${y + 10 * s} q${12 * s} ${6 * s} ${24 * s} 0" stroke="#1a0a04" stroke-width="${3 * s}" fill="none"/>`);
}
function dragonRising(x, y, s, color = '#8a2a18') {
  return `<path d="M${x - 260 * s} ${y - 60 * s} L${x - 420 * s} ${y - 300 * s} L${x - 330 * s} ${y - 250 * s} L${x - 300 * s} ${y - 330 * s} L${x - 230 * s} ${y - 240 * s} L${x - 170 * s} ${y - 300 * s} L${x - 80 * s} ${y - 90 * s} Z" fill="#5a1a10"/>` +
    `<path d="M${x + 260 * s} ${y - 60 * s} L${x + 420 * s} ${y - 300 * s} L${x + 330 * s} ${y - 250 * s} L${x + 300 * s} ${y - 330 * s} L${x + 230 * s} ${y - 240 * s} L${x + 170 * s} ${y - 300 * s} L${x + 80 * s} ${y - 90 * s} Z" fill="#5a1a10"/>` +
    `<ellipse cx="${x}" cy="${y}" rx="${150 * s}" ry="${110 * s}" fill="${color}"/>` +
    `<path d="M${x - 40 * s} ${y - 80 * s} Q${x - 30 * s} ${y - 220 * s} ${x} ${y - 240 * s} Q${x + 30 * s} ${y - 220 * s} ${x + 40 * s} ${y - 80 * s} Z" fill="${color}"/>` +
    `<path d="M${x - 50 * s} ${y - 250 * s} Q${x} ${y - 290 * s} ${x + 50 * s} ${y - 250 * s} L${x + 30 * s} ${y - 200 * s} Q${x} ${y - 190 * s} ${x - 30 * s} ${y - 200 * s} Z" fill="${color}"/>` +
    `<path d="M${x - 36 * s} ${y - 262 * s} l${-30 * s} ${-50 * s} l${46 * s} ${36 * s} Z M${x + 36 * s} ${y - 262 * s} l${30 * s} ${-50 * s} l${-46 * s} ${36 * s} Z" fill="#2a0e08"/>` +
    `<ellipse cx="${x - 18 * s}" cy="${y - 245 * s}" rx="${8 * s}" ry="${4 * s}" fill="#ffd24a"/><ellipse cx="${x + 18 * s}" cy="${y - 245 * s}" rx="${8 * s}" ry="${4 * s}" fill="#ffd24a"/>` +
    `<path d="M${x - 60 * s} ${y - 20 * s} Q${x} ${y + 30 * s} ${x + 60 * s} ${y - 20 * s}" stroke="#2a0e08" stroke-width="${6 * s}" fill="none"/><ellipse cx="${x}" cy="${y - 30 * s}" rx="${14 * s}" ry="${18 * s}" fill="#1a0604"/><circle cx="${x}" cy="${y - 30 * s}" r="${10 * s}" fill="#ff6a2a" opacity="0.7"/>`;
}
function crown(x, y, s, glow = true) {
  return (glow ? `<circle cx="${x}" cy="${y}" r="${70 * s}" fill="url(#glowFire)" opacity="0.8"/>` : '') +
    `<path d="M${x - 30 * s} ${y + 12 * s} L${x - 30 * s} ${y - 10 * s} L${x - 18 * s} ${y} L${x - 8 * s} ${y - 18 * s} L${x} ${y - 4 * s} L${x + 8 * s} ${y - 18 * s} L${x + 18 * s} ${y} L${x + 30 * s} ${y - 10 * s} L${x + 30 * s} ${y + 12 * s} Z" fill="#3a2e2a" stroke="#8a6a4a" stroke-width="${2 * s}"/><circle cx="${x}" cy="${y + 2 * s}" r="${6 * s}" fill="#ff7a2a"/><circle cx="${x}" cy="${y + 2 * s}" r="${3 * s}" fill="#ffe08a"/>`;
}
function interior(wallTop, wallBot, floor = "#3a2c20") { return `<rect width="${W}" height="${H}" fill="url(#wallG)"/><rect y="${H * 0.72}" width="${W}" height="${H * 0.28}" fill="${floor}"/>` + Array.from({ length: 12 }, (_, i) => `<line x1="${i * 90}" y1="${H * 0.72}" x2="${i * 90 - 60}" y2="${H}" stroke="#00000033" stroke-width="2"/>`).join(''); }
function stoneWall(y1, y2, color = '#3a3a40') { let s = `<rect y="${y1}" width="${W}" height="${y2 - y1}" fill="${color}"/>`; for (let y = y1; y < y2; y += 34) for (let x = ((y / 34) % 2) * 40 - 40; x < W; x += 80) s += `<rect x="${x}" y="${y}" width="78" height="32" fill="none" stroke="#00000044" stroke-width="2"/>`; return s; }
function torch(x, y, s = 1) { return `<circle cx="${x}" cy="${y}" r="${80 * s}" fill="url(#glowFire)" opacity="0.6"/><rect x="${x - 3 * s}" y="${y}" width="${6 * s}" height="${26 * s}" fill="#4a3020"/><path d="M${x - 8 * s} ${y} Q${x} ${y - 30 * s} ${x + 8 * s} ${y} Z" fill="#ffb04a"/>`; }
function table(x, y, w) { return `<rect x="${x}" y="${y}" width="${w}" height="12" fill="#5b3a26"/><rect x="${x + 8}" y="${y + 12}" width="8" height="50" fill="#432a1b"/><rect x="${x + w - 16}" y="${y + 12}" width="8" height="50" fill="#432a1b"/>`; }
function banner(x, y, w, h, color = '#151515') { return `<path d="M${x} ${y} L${x + w} ${y} L${x + w} ${y + h} L${x + w / 2} ${y + h - 20} L${x} ${y + h} Z" fill="${color}"/><path d="M${x + w * 0.3} ${y + h * 0.4} q${w * 0.2} ${-h * 0.15} ${w * 0.4} 0 q${-w * 0.1} ${h * 0.05} ${-w * 0.15} ${h * 0.15}" stroke="#cfd3d8" stroke-width="3" fill="none"/>`; }
function caveArch(color = '#0b0f14') { return `<path d="M0 0 L${W} 0 L${W} ${H} L${W * 0.86} ${H} Q${W * 0.82} ${H * 0.18} ${W * 0.5} ${H * 0.1} Q${W * 0.18} ${H * 0.18} ${W * 0.14} ${H} L0 ${H} Z" fill="${color}"/>`; }
function stalactites(n, color = '#0a0c10') { return Array.from({ length: n }, (_, i) => `<path d="M${i * (W / n) + R(0, 30)} 0 l${R(8, 16)} ${R(40, 140)} l${R(8, 16)} ${-R(40, 140)}" fill="${color}"/>`).join(''); }
function gold(y, n) { return Array.from({ length: n }, () => `<ellipse cx="${R(0, W)}" cy="${R(y, H)}" rx="${R(4, 10)}" ry="${R(2, 4)}" fill="${pick(['#e8b84a', '#d8a030', '#f0cc6a', '#b88020'])}"/>`).join(''); }
function skullsWall(y1, y2) { let s = ''; for (let y = y1; y < y2; y += 30) for (let x = 0; x < W; x += 34) s += `<circle cx="${x + R(-3, 3) + (y / 30 % 2) * 17}" cy="${y}" r="12" fill="#cfc6a8"/><circle cx="${x - 4 + (y / 30 % 2) * 17}" cy="${y}" r="3" fill="#2a2418"/><circle cx="${x + 4 + (y / 30 % 2) * 17}" cy="${y}" r="3" fill="#2a2418"/>`; return s; }
function candle(x, y, c = '#7aff8a') { return `<circle cx="${x}" cy="${y - 8}" r="26" fill="url(#glowGreen)" opacity="0.5"/><rect x="${x - 3}" y="${y - 4}" width="6" height="14" fill="#2a3a2a"/><ellipse cx="${x}" cy="${y - 8}" rx="3" ry="6" fill="${c}"/>`; }
function mill(x, y, s) { return `<rect x="${x}" y="${y - 120 * s}" width="${120 * s}" height="${120 * s}" fill="#8a7a5a"/><path d="M${x - 12 * s} ${y - 116 * s} L${x + 60 * s} ${y - 190 * s} L${x + 132 * s} ${y - 116 * s} Z" fill="#6a4a2a"/><circle cx="${x - 10 * s}" cy="${y - 50 * s}" r="${60 * s}" fill="none" stroke="#4a3020" stroke-width="${8 * s}"/>` + Array.from({ length: 8 }, (_, i) => { const a = i * Math.PI / 4; return `<line x1="${x - 10 * s}" y1="${y - 50 * s}" x2="${x - 10 * s + Math.cos(a) * 60 * s}" y2="${y - 50 * s + Math.sin(a) * 60 * s}" stroke="#4a3020" stroke-width="${5 * s}"/>`; }).join('') + `<rect x="${x + 70 * s}" y="${y - 60 * s}" width="${30 * s}" height="${60 * s}" fill="#2a1a10"/>`; }
function bridge(x1, x2, y) { return `<path d="M${x1} ${y} Q${(x1 + x2) / 2} ${y - 90} ${x2} ${y} L${x2} ${y + 30} Q${(x1 + x2) / 2} ${y - 50} ${x1} ${y + 30} Z" fill="#5a5650"/>` + Array.from({ length: 12 }, (_, i) => `<line x1="${x1 + i * (x2 - x1) / 12}" y1="${y - 40}" x2="${x1 + i * (x2 - x1) / 12}" y2="${y + 30}" stroke="#00000033" stroke-width="2"/>`).join(''); }
function troll(x, y, s, color = '#4a5a3a') { return `<ellipse cx="${x}" cy="${y - 60 * s}" rx="${50 * s}" ry="${70 * s}" fill="${color}"/><circle cx="${x}" cy="${y - 140 * s}" r="${30 * s}" fill="${color}"/><ellipse cx="${x}" cy="${y - 130 * s}" rx="${10 * s}" ry="${14 * s}" fill="#3a4a2a"/><circle cx="${x - 10 * s}" cy="${y - 148 * s}" r="${3 * s}" fill="#ffcf4a"/><circle cx="${x + 10 * s}" cy="${y - 148 * s}" r="${3 * s}" fill="#ffcf4a"/><path d="M${x - 50 * s} ${y - 90 * s} L${x - 80 * s} ${y - 10 * s} M${x + 50 * s} ${y - 90 * s} L${x + 70 * s} ${y - 160 * s}" stroke="${color}" stroke-width="${22 * s}" stroke-linecap="round"/><rect x="${x + 55 * s}" y="${y - 260 * s}" width="${26 * s}" height="${130 * s}" rx="${10 * s}" fill="#4a3020" transform="rotate(20 ${x + 68 * s} ${y - 195 * s})"/>`; }
function tomb(x, y, w, h) { return `<rect x="${x}" y="${y}" width="${w}" height="${h}" fill="#4a4a50" stroke="#2a2a30" stroke-width="3"/><rect x="${x + 10}" y="${y - 22}" width="${w - 20}" height="24" rx="12" fill="#5a5a62"/>`; }
function armor(x, y, s, glow = '#6ab0ff') { return `<path d="M${x - 22 * s} ${y} L${x - 18 * s} ${y - 70 * s} Q${x} ${y - 80 * s} ${x + 18 * s} ${y - 70 * s} L${x + 22 * s} ${y} Z" fill="#7a808a"/><path d="M${x - 14 * s} ${y - 78 * s} L${x - 14 * s} ${y - 104 * s} Q${x} ${y - 116 * s} ${x + 14 * s} ${y - 104 * s} L${x + 14 * s} ${y - 78 * s} Z" fill="#8a909a"/><rect x="${x - 10 * s}" y="${y - 96 * s}" width="${20 * s}" height="${3 * s}" fill="${glow}"/><circle cx="${x}" cy="${y - 95 * s}" r="${24 * s}" fill="url(#glowBlue)" opacity="0.4"/><line x1="${x + 22 * s}" y1="${y - 10 * s}" x2="${x + 26 * s}" y2="${y - 120 * s}" stroke="#aab" stroke-width="${4 * s}"/>`; }

const PAL = {
  NIGHT: ['#0b1426', '#1d2f4d', '#3b4f6b'], DUSK: ['#2a2440', '#7a4a5a', '#d9845a'], DAWN: ['#6a7a9a', '#c9a9a0', '#f0d0a0'],
  DAY: ['#5a8ac0', '#9ac0d8', '#d8e4d0'], STORM: ['#2a2e3a', '#4a4e5a', '#6a6a70'], EMBER: ['#1a0a0a', '#4a1a10', '#a0401a'], FOREST: ['#0e1a14', '#1e2e24', '#3a4a3a'],
};
function scene(sky, body, wall = ['#4a3628', '#2b1f17']) {
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${W}" height="${H}" viewBox="0 0 ${W} ${H}">${defs(grad('sky', sky) + grad('wallG', wall))}<g filter="url(#grain)"><rect width="${W}" height="${H}" fill="url(#sky)"/>${body}</g></svg>`;
}

const scenes = {
  capa_inicio: () => scene(PAL.DUSK, stars(40, 160) + mountain(860, 360, 460, 300, '#2a1e24', true) + smoke(870, 60, 7) + ridge(370, 12, '#241c22') + castle(560, 330, 0.9, '#2e2a34') +
    `<path d="M40 360 L60 180 L84 180 L104 360 Z" fill="#e8e3d6"/><rect x="50" y="150" width="44" height="34" fill="#ffe9a6"/><path d="M60 167 L-300 120 L-300 220 Z" fill="#fff3c0" opacity="0.25"/><path d="M84 167 L420 120 L420 210 Z" fill="#fff3c0" opacity="0.25"/>` +
    ridge(430, 10, '#16121a') + fog(420, 10, '#e0d0d8', 0.25) + party(360, 520, 1.2, '#0a0a0e')),
  cena_javali: () => scene(PAL.NIGHT, interior() + `<rect x="760" y="140" width="220" height="250" fill="#2a1a10"/><path d="M760 140 L870 70 L980 140 Z" fill="#3a2418"/><rect x="800" y="260" width="140" height="130" fill="#1a0e08"/>` + campfire(870, 385, 1.1) +
    `<circle cx="300" cy="90" r="40" fill="#5a3a20"/><path d="M270 80 l-16 -20 l20 10 M330 80 l16 -20 l-20 10" stroke="#5a3a20" stroke-width="8"/><circle cx="290" cy="85" r="4" fill="#111"/><circle cx="310" cy="85" r="4" fill="#111"/><path d="M285 105 q15 10 30 0" stroke="#d8c8a8" stroke-width="4" fill="none"/>` +
    table(120, 400, 240) + table(470, 410, 220) + `<rect x="160" y="388" width="14" height="14" fill="#c8a060"/><rect x="300" y="388" width="14" height="14" fill="#c8a060"/>` +
    hero(170, 470, 1.4, '#2a1a14', 'sword') + hero(240, 480, 1.35, '#24201a', 'bow') + hero(560, 480, 1.4, '#1c1828', 'staff') + hero(640, 475, 1.35, '#30221a', 'mace') + hero(420, 500, 1.6, '#5a4a40')),
  cena_pedravau: () => scene(PAL.DUSK, mountain(820, 330, 420, 250, '#2a2026', true) + smoke(830, 90, 6) + castle(300, 250, 0.45, '#3a3640') + ridge(330, 10, '#2a2a22') + village(80, 430, 10, true) +
    `<ellipse cx="512" cy="470" rx="40" ry="14" fill="#5a5650"/><rect x="480" y="440" width="64" height="30" fill="#6a6660"/><path d="M476 420 L512 400 L548 420 Z" fill="#4a3020"/>` + hero(600, 520, 1.3, '#1a1418', 'mace') + fog(460, 8, '#e0d4d0', 0.2)),
  cena_moinho: () => scene(PAL.DUSK, ridge(330, 12, '#3a3a2a') + forest(350, 14, '#1e2a1c') + `<rect y="440" width="${W}" height="140" fill="#2a3a4a"/>` + Array.from({ length: 20 }, () => `<path d="M${R(0, W)} ${R(450, 570)} q12 -3 24 0" stroke="#8aa0b0" stroke-width="2" fill="none"/>`).join('') +
    mill(560, 440, 1.6) + smoke(700, 230, 5, '#4a4a4a') + `<line x1="520" y1="300" x2="560" y2="330" stroke="#3a2a1a" stroke-width="3"/><path d="M560 330 l6 -2" stroke="#111" stroke-width="5"/>` + hero(380, 470, 1.4, '#3a3a3a', 'bow') + `<ellipse cx="300" cy="470" rx="30" ry="8" fill="#e8e0d0" opacity="0.6"/>`),
  cena_estrada_floresta: () => scene(PAL.NIGHT, stars(50, 200) + moon(780, 90, 24) + forest(330, 20, '#0e1a14', 1.4, 2.2) + `<path d="M380 576 Q480 420 500 330 L540 330 Q580 420 700 576 Z" fill="#3a3024"/>` + forest(576, 12, '#08100c', 2.4, 3.2) +
    Array.from({ length: 6 }, () => { const x = R(100, 920), y = R(380, 470); return `<circle cx="${x}" cy="${y}" r="3" fill="#ffe04a"/><circle cx="${x + 10}" cy="${y}" r="3" fill="#ffe04a"/>`; }).join('') + party(450, 520, 0.9, '#07080a')),
  cena_toca_entrada: () => scene(PAL.DUSK, ridge(300, 30, '#4a3a2e') + ridge(360, 20, '#3a2e24') + `<ellipse cx="512" cy="400" rx="150" ry="110" fill="#0a0806"/>` + `<path d="M380 400 Q512 230 644 400" stroke="#2a2018" stroke-width="30" fill="none"/>` +
    [430, 470, 560, 600].map(x => `<circle cx="${x}" cy="${300 + R(-10, 10)}" r="12" fill="#d8d0b8"/>`).join('') + `<rect x="660" y="360" width="80" height="40" fill="#5a4030" transform="rotate(-8 700 380)"/><text x="672" y="388" font-family="serif" font-size="14" fill="#1a1008">GOBLIN SÓ</text>` +
    campfire(300, 480, 0.8) + goblin(260, 490, 1.6) + goblin(340, 495, 1.5) + party(640, 540, 1.0, '#120e0c')),
  cena_toca_salao: () => scene(PAL.FOREST, `<rect width="${W}" height="${H}" fill="#101410"/>` + caveArch('#060806') + stalactites(14, '#060806') + Array.from({ length: 24 }, () => { const x = R(60, 960), y = R(380, 560); return `<circle cx="${x}" cy="${y}" r="${R(14, 30)}" fill="url(#glowBlue)" opacity="0.5"/><path d="M${x - 8} ${y} q8 -14 16 0 Z" fill="#7ac0ff"/>`; }).join('') +
    `<rect x="440" y="300" width="140" height="110" fill="#5a3a20"/><circle cx="470" cy="300" r="30" fill="#6a4a28"/><circle cx="550" cy="300" r="30" fill="#6a4a28"/>` + goblin(512, 300, 2.4, '#3a4a22') + `<ellipse cx="512" cy="224" rx="22" ry="10" fill="#6a6a70"/>` +
    `<rect x="700" y="300" width="120" height="140" fill="none" stroke="#5a3a20" stroke-width="6"/>` + Array.from({ length: 6 }, (_, i) => `<line x1="${712 + i * 20}" y1="300" x2="${712 + i * 20}" y2="440" stroke="#5a3a20" stroke-width="5"/>`).join('') + hero(760, 440, 1.0, '#a04a2a') +
    Array.from({ length: 12 }, () => goblin(R(120, 960), R(470, 560), R(1.1, 1.5))).join('')),
  cena_vila_noite: () => scene(PAL.NIGHT, stars(40, 200) + mountain(800, 330, 400, 240, '#16141c', true) + smoke(810, 100, 6, '#3a2a2a') + village(60, 400, 11, true) +
    Array.from({ length: 9 }, (_, i) => skeleton(560 + i * 50 + R(-10, 10), 520 + R(-20, 20), R(1.2, 1.6))).join('') + party(150, 530, 1.2, '#0a0a0e') + torch(130, 440, 1) + fog(500, 10, '#c0e8c8', 0.2)),
  cena_castelo: () => scene(PAL.DAWN, mountain(860, 300, 360, 220, '#6a5a6a', true, '#ddd') + smoke(870, 90, 5, '#8a6a6a') + `<path d="M200 576 L260 320 L760 320 L820 576 Z" fill="#5a5048"/>` + castle(512, 330, 1.25, '#4a4650', true) + ridge(480, 10, '#3a4030') + `<path d="M470 576 Q490 470 512 420 Q534 470 554 576 Z" fill="#7a6a50"/>` + hero(500, 560, 1.0, '#1a1a20', 'sword') + hero(530, 562, 1.0, '#1a1a20', 'bow')),
  cena_encruzilhada_medieval: () => scene(PAL.DAY, mountain(760, 300, 420, 230, '#6a6070', true, '#eee') + smoke(770, 70, 6, '#8a7070') + ridge(320, 14, '#6a8a5a') + castle(170, 330, 0.4, '#5a5660', false) + wizardTower(900, 330, 0.35, false) + forest(360, 10, '#2a4a2a', 0.5, 0.8) + ridge(400, 10, '#5a7a4a') +
    `<path d="M512 576 L500 450 L300 380 M500 450 L760 390 M500 450 L520 360" stroke="#c8b890" stroke-width="18" fill="none" stroke-linecap="round"/>` + `<rect x="492" y="380" width="16" height="80" fill="#8a8a88"/><rect x="474" y="398" width="52" height="14" fill="#8a8a88"/>` + party(580, 540, 1.0, '#1a1a20')),
  cena_salao_castelo: () => scene(PAL.NIGHT, stoneWall(0, H * 0.72, '#34323a') + `<rect y="${H * 0.72}" width="${W}" height="${H * 0.28}" fill="#2a2420"/>` + banner(120, 40, 80, 220) + banner(824, 40, 80, 220) + `<rect x="420" y="160" width="180" height="150" fill="#1a1008"/>` + campfire(510, 305, 1.0) +
    `<rect x="470" y="330" width="80" height="110" fill="#4a2a1a"/><rect x="462" y="300" width="96" height="40" fill="#5a3420"/>` + hero(512, 430, 1.3, '#151518', 'sword') + hero(400, 470, 1.4, '#1a1a20') + hero(680, 470, 1.4, '#2a2a2e', 'sword') + table(150, 470, 300) + torch(300, 200) + torch(720, 200)),
  cena_cripta: () => scene(PAL.NIGHT, stoneWall(0, H, '#24242a') + `<path d="M0 0 L${W} 0 L${W} 80 Q512 20 0 80 Z" fill="#101014"/>` + tomb(80, 360, 180, 80) + tomb(764, 360, 180, 80) + tomb(390, 330, 244, 110) +
    `<rect x="470" y="310" width="84" height="22" rx="6" fill="#7a1a1a"/><path d="M490 316 l10 -6 l12 6 l12 -6 l10 6" stroke="#2a0808" stroke-width="2" fill="none"/>` + torch(250, 230) + torch(780, 230) + hero(300, 520, 1.4, '#0e0e12', 'mace') + hero(700, 520, 1.4, '#0e0e12', 'staff')),
  cena_aposentos: () => scene(PAL.NIGHT, interior() + `<rect x="80" y="90" width="200" height="300" fill="#3a2618"/>` + Array.from({ length: 5 }, (_, r) => Array.from({ length: 9 }, (_, i) => `<rect x="${90 + i * 20}" y="${100 + r * 58}" width="16" height="48" fill="${['#2a2a3a', '#3a2a2a', '#2a3a2a'][(i + r) % 3]}"/>`).join('')).join('') +
    `<rect x="500" y="330" width="260" height="16" fill="#5a3a26"/><rect x="510" y="346" width="240" height="80" fill="#4a2e1e"/><rect x="600" y="370" width="60" height="16" fill="#8a7a5a"/>` + `<rect x="560" y="300" width="40" height="30" fill="#e8e0c8" transform="rotate(-6 580 315)"/><circle cx="700" cy="310" r="8" fill="#3a6aaa"/>` + torch(860, 200) + hero(420, 480, 1.4, '#0a0a0e', 'sword')),
  cena_torre: () => scene(PAL.STORM, ridge(400, 10, '#3a4030') + `<path d="M300 576 Q512 380 724 576 Z" fill="#4a4a40"/>` + wizardTower(512, 440, 1.05, true) + armor(440, 470, 1.0) + armor(590, 470, 1.0) + `<path d="M520 120 l10 -8 l12 4 l-6 6 Z" fill="#111"/>` + party(150, 560, 1.1, '#101014')),
  cena_torre_topo: () => scene(PAL.NIGHT, interior() + `<circle cx="512" cy="40" r="300" fill="url(#glowBlue)" opacity="0.15"/>` + Array.from({ length: 3 }, (_, i) => `<rect x="${60 + i * 330}" y="60" width="220" height="260" fill="#2a1e14"/>` + Array.from({ length: 4 }, (_, r) => Array.from({ length: 10 }, (_, k) => `<rect x="${70 + i * 330 + k * 20}" y="${70 + r * 62}" width="16" height="52" fill="${['#5a2a6a', '#2a4a6a', '#6a4a2a', '#2a5a3a'][(k + r + i) % 4]}"/>`).join('')).join('')).join('') +
    table(300, 410, 420) + [360, 430, 520, 600].map((x, i) => `<rect x="${x}" y="${370 - i * 4}" width="18" height="${40 + i * 4}" rx="6" fill="${['#7aff8a', '#ff7aff', '#7ad0ff', '#ffd07a'][i]}" opacity="0.8"/>`).join('') +
    hero(700, 480, 1.6, '#2a1f3a', 'staff') + `<path d="M690 395 l14 -6 l10 4 l-8 6 Z" fill="#0a0a0a"/>` + `<ellipse cx="512" cy="40" rx="60" ry="14" fill="#3a5a3a"/>`),
  cena_bosque: () => scene(PAL.FOREST, Array.from({ length: 12 }, () => oak(R(0, W), R(420, 576), R(1.2, 2.2), '#101a12', '#1a140e')).join('') + web(300, 200, 140, 0.6) + web(780, 160, 120, 0.5) + spider(780, 150, 1.6) + spider(240, 110, 1.2) +
    `<ellipse cx="512" cy="330" rx="36" ry="60" fill="#dfe4ea" opacity="0.7"/>` + orc(512, 370, 1.0, '#3e4a30') + party(160, 560, 1.0, '#07080a') + fog(500, 8, '#a0b0a0', 0.25)),
  cena_acampamento_orc: () => scene(PAL.DUSK, forest(330, 18, '#1a2418', 1.4, 2.0) + `<rect y="380" width="${W}" height="196" fill="#4a3a2a"/>` + tent(150, 420, 160, 120) + tent(340, 400, 140, 110, '#6a4a30') + tent(760, 410, 170, 130, '#7a5a3a') + tent(920, 430, 140, 110, '#5a4a30') +
    campfire(512, 470, 1.4) + orc(512, 440, 1.8, '#4a5a3a') + `<path d="M500 372 l-6 -12 M524 372 l8 -10" stroke="#888" stroke-width="3"/>` + orc(640, 500, 1.3) + orc(400, 505, 1.3, '#3a4a2e') + orc(230, 520, 0.8, '#4a5a3a') + party(700, 560, 1.0, '#120e0c')),
  cena_conselho_guerra: () => scene(PAL.NIGHT, stoneWall(0, H * 0.72, '#34323a') + `<rect y="${H * 0.72}" width="${W}" height="${H * 0.28}" fill="#2a2420"/>` + banner(80, 30, 70, 200) + banner(874, 30, 70, 200) + torch(250, 150) + torch(780, 150) +
    `<rect x="200" y="360" width="624" height="80" fill="#5a3a26"/><rect x="260" y="340" width="500" height="40" fill="#d8c8a0"/><path d="M320 360 l80 -10 l60 6 l90 -8 l80 10 l60 -4" stroke="#6a5434" stroke-width="2" fill="none"/>` + mountain(700, 368, 60, 26, '#7a3a2a', true) +
    hero(260, 480, 1.4, '#1a1a20', 'sword') + hero(380, 470, 1.4, '#151518') + orc(560, 480, 1.4) + hero(680, 480, 1.4, '#2a1f3a', 'staff') + goblin(800, 480, 1.6)),
  cena_monte: () => scene(PAL.EMBER, stars(20, 120) + mountain(512, 470, 900, 420, '#2a1a18', true) + smoke(520, 60, 9, '#6a2a1a') + `<circle cx="512" cy="80" r="140" fill="url(#glowRed)" opacity="0.4"/>` + `<path d="M640 470 L640 400 Q680 370 720 400 L720 470 Z" fill="#0a0604"/><circle cx="680" cy="410" r="30" fill="url(#glowGreen)" opacity="0.4"/>` +
    ridge(470, 10, '#1a100e') + party(200, 560, 1.1, '#050404') + orc(400, 560, 1.0, '#2a2a20') + orc(440, 562, 1.0, '#2a2a20')),
  cena_ponte: () => scene(PAL.STORM, ridge(300, 20, '#3a3a34') + mountain(820, 320, 360, 220, '#2a2424', true) + smoke(830, 100, 5, '#5a4040') + `<rect y="430" width="${W}" height="146" fill="#14181c"/>` + Array.from({ length: 30 }, () => `<path d="M${R(0, W)} ${R(440, 570)} q10 -3 20 0" stroke="#4a5a60" stroke-width="2" fill="none"/>`).join('') + fog(450, 8, '#8a9a9a', 0.3) +
    bridge(160, 860, 420) + troll(512, 450, 1.0) + party(170, 420, 0.8, '#0a0a0c')),
  cena_minas: () => scene(PAL.EMBER, `<rect width="${W}" height="${H}" fill="#140c0a"/>` + `<path d="M260 576 L360 140 L664 140 L764 576 Z" fill="#2a1a14"/>` + Array.from({ length: 6 }, (_, i) => `<rect x="${330 + i * 2}" y="${160 + i * 70}" width="${364 - i * 4}" height="14" fill="#4a3020"/><rect x="${330 + i * 2}" y="${160 + i * 70}" width="14" height="70" fill="#4a3020"/><rect x="${680 - i * 2}" y="${160 + i * 70}" width="14" height="70" fill="#4a3020"/>`).join('') +
    `<path d="M440 576 L500 160 M584 576 L524 160" stroke="#5a5050" stroke-width="5"/>` + `<circle cx="512" cy="170" r="80" fill="url(#glowRed)" opacity="0.5"/><rect x="600" y="470" width="80" height="50" fill="#4a3a2a" transform="rotate(20 640 495)"/>` + goblin(420, 520, 1.6) + `<circle cx="436" cy="470" r="30" fill="url(#glowFire)" opacity="0.6"/>` + hero(480, 540, 1.3, '#0a0606', 'sword') + hero(540, 545, 1.3, '#0a0606', 'staff')),
  cena_ossario: () => scene(PAL.NIGHT, `<rect width="${W}" height="${H}" fill="#14140f"/>` + skullsWall(20, 380) + `<path d="M330 576 L420 240 L604 240 L694 576 Z" fill="#0a0a08"/>` + [120, 260, 760, 900].map(x => candle(x, 250)).join('') + [200, 820].map(x => candle(x, 120)).join('') +
    skeleton(380, 520, 1.9) + skeleton(640, 520, 1.9) + skeleton(512, 470, 1.5) + `<ellipse cx="800" cy="500" rx="30" ry="40" fill="#5a5a50"/><circle cx="800" cy="452" r="16" fill="#6a6a5a"/><circle cx="794" cy="450" r="3" fill="#ff4a4a"/><circle cx="806" cy="450" r="3" fill="#ff4a4a"/>` + party(130, 560, 1.0, '#050505')),
  cena_salao_dragao: () => scene(PAL.EMBER, `<rect width="${W}" height="${H}" fill="#1a0a06"/>` + caveArch('#0a0402') + stalactites(16, '#0a0402') + gold(430, 260) + dragonSleeping(470, 400, 0.9) +
    `<rect x="760" y="380" width="80" height="60" fill="#3a2a24"/>` + hero(800, 380, 1.4, '#0a0a0a', 'staff') + crown(800, 240, 1.0) + skeleton(700, 470, 1.2) + skeleton(890, 470, 1.2) + `<circle cx="820" cy="260" r="40" fill="url(#glowGreen)" opacity="0.4"/>` + party(80, 560, 0.9, '#050303')),
  cena_dragao: () => scene(PAL.EMBER, `<rect width="${W}" height="${H}" fill="#1a0806"/>` + caveArch('#0a0302') + gold(440, 200) + `<circle cx="512" cy="300" r="320" fill="url(#glowRed)" opacity="0.35"/>` + dragonRising(512, 470, 0.95) + party(360, 566, 1.0, '#050202') + crown(560, 530, 0.5)),
  fim_sono: () => scene(PAL.NIGHT, stars(80, 260) + moon(160, 100, 26) + mountain(560, 520, 900, 420, '#1c1a22', false, '#c8c8d8') + `<circle cx="560" cy="300" r="80" fill="url(#glowFire)" opacity="0.15"/>` + ridge(520, 10, '#101014') + castle(860, 520, 0.5, '#2a2830', true) + village(40, 540, 6, true) + party(440, 566, 0.9, '#050507')),
  fim_dragao: () => scene(PAL.DAWN, mountain(512, 470, 900, 380, '#5a4a4a', true) + `<rect y="440" width="${W}" height="136" fill="#3a2a24"/>` + dragonSleeping(512, 470, 0.8, '#4a1a10') + gold(460, 120) + `<path d="M600 300 l0 -120" stroke="#ccc" stroke-width="6"/><path d="M600 180 l46 12 l-46 14 Z" fill="#151515"/>` + party(340, 470, 1.3, '#1a1414')),
  fim_pacto_fogo: () => scene(PAL.DAWN, mountain(512, 470, 900, 360, '#6a5a60', true, '#f0e8e0') + `<g transform="translate(700 150) scale(0.35)">${dragonRising(0, 0, 1, '#b03a1a')}</g>` + `<circle cx="700" cy="140" r="120" fill="url(#glowFire)" opacity="0.4"/>` + ridge(470, 10, '#3a4a3a') + castle(200, 470, 0.4, '#5a5660') + party(420, 560, 1.2, '#1a1414')),
  fim_chamas: () => scene(PAL.EMBER, mountain(780, 330, 420, 260, '#2a1210', true) + `<g transform="translate(560 200) scale(0.4)">${dragonRising(0, 0, 1)}</g>` + ridge(380, 10, '#1a0a08') + village(60, 470, 12, false) + Array.from({ length: 14 }, () => { const x = R(40, 1000), y = R(380, 500); return `<path d="M${x - 20} ${y} Q${x} ${y - 80} ${x + 20} ${y} Z" fill="#ff7a2a" opacity="0.85"/><circle cx="${x}" cy="${y - 20}" r="60" fill="url(#glowFire)" opacity="0.5"/>`; }).join('') + smoke(300, 300, 8, '#3a2020')),
  fim_sombrio: () => scene(['#0a0a10', '#1a2a1a', '#2a4a2a'], stars(30, 200) + castle(512, 470, 1.0, '#1a1a20', false) + `<g transform="translate(512 220) scale(0.4)">${dragonRising(0, 0, 1, '#3a2a20')}</g>` + `<circle cx="505" cy="122" r="6" fill="#7aff8a"/><circle cx="520" cy="122" r="6" fill="#7aff8a"/><circle cx="512" cy="160" r="160" fill="url(#glowGreen)" opacity="0.2"/>` + ridge(480, 8, '#0a0a0c') + fog(470, 10, '#a0e0a0', 0.2)),
};

// ---------- retratos humanos ----------
function portrait(o) {
  const S = 384;
  const skin = o.skin, hair = o.hair, cloth = o.cloth;
  let hairBack = '', hairFront = '', extra = '', top = '';
  switch (o.style) {
    case 'long': hairBack = `<path d="M118 170 Q112 300 140 330 L244 330 Q272 300 266 170 Z" fill="${hair}"/>`; hairFront = `<path d="M128 165 Q140 100 192 98 Q248 100 258 168 Q230 130 192 132 Q150 132 128 165 Z" fill="${hair}"/>`; break;
    case 'short': hairFront = `<path d="M132 168 Q134 100 192 96 Q252 100 254 168 Q244 132 192 126 Q142 130 132 168 Z" fill="${hair}"/>`; break;
    case 'braid': hairFront = `<path d="M130 166 Q138 100 192 98 Q248 100 256 166 Q236 128 192 128 Q148 128 130 166 Z" fill="${hair}"/>`; hairBack = `<path d="M250 170 Q290 230 262 320" stroke="${hair}" stroke-width="22" fill="none" stroke-linecap="round"/><path d="M134 170 Q94 230 122 320" stroke="${hair}" stroke-width="22" fill="none" stroke-linecap="round"/>`; break;
    case 'bun': hairFront = `<path d="M132 168 Q136 104 192 100 Q248 104 252 168 Q236 130 192 128 Q148 130 132 168 Z" fill="${hair}"/><circle cx="192" cy="92" r="26" fill="${hair}"/>`; break;
    case 'bald': break;
    case 'hood': hairBack = `<path d="M108 330 Q100 150 192 84 Q284 150 276 330 Z" fill="${o.hoodColor || cloth}"/>`; hairFront = `<path d="M118 175 Q130 92 192 86 Q254 92 266 175 Q240 118 192 116 Q144 118 118 175 Z" fill="${o.hoodColor || cloth}"/>`; break;
  }
  if (o.wizardHat) top = `<path d="M110 130 L274 130 L240 112 L192 0 L150 112 Z" fill="${o.wizardHat}"/><ellipse cx="192" cy="128" rx="96" ry="14" fill="${o.wizardHat}"/>`;
  if (o.helmet) top = `<path d="M126 150 Q130 82 192 78 Q254 82 258 150 Z" fill="${o.helmet}"/><rect x="120" y="140" width="144" height="14" fill="${o.helmet}"/><rect x="186" y="140" width="12" height="60" fill="${o.helmet}"/>`;
  if (o.circlet) extra += `<path d="M132 138 Q192 120 252 138" stroke="#c8a040" stroke-width="6" fill="none"/><circle cx="192" cy="128" r="6" fill="#b02a2a"/>`;
  if (o.beard) extra += `<path d="M150 210 Q192 ${o.longBeard ? 360 : 290} 234 210 Q226 250 192 258 Q158 250 150 210 Z" fill="${o.beard}"/>`;
  if (o.glasses) extra += `<circle cx="170" cy="178" r="15" fill="none" stroke="#c8c8d8" stroke-width="3"/><circle cx="214" cy="178" r="15" fill="none" stroke="#c8c8d8" stroke-width="3"/><line x1="185" y1="178" x2="199" y2="178" stroke="#c8c8d8" stroke-width="3"/>`;
  if (o.scar) extra += `<path d="M200 150 l22 60" stroke="#a05a5a" stroke-width="4"/>`;
  if (o.mask) extra += `<path d="M138 166 Q192 150 246 166 L240 192 Q192 180 144 192 Z" fill="${o.mask}"/><ellipse cx="170" cy="178" rx="8" ry="5" fill="#ddd"/><ellipse cx="214" cy="178" rx="8" ry="5" fill="#ddd"/>`;
  if (o.emberEyes) extra += `<circle cx="170" cy="178" r="12" fill="url(#glowFire)"/><circle cx="214" cy="178" r="12" fill="url(#glowFire)"/>`;
  if (o.raven) extra += `<path d="M272 270 q20 -40 50 -30 l12 -8 l-4 14 q10 30 -30 40 Z" fill="#0a0a0e"/><circle cx="318" cy="244" r="3" fill="#ddd"/>`;
  if (o.feathers) extra += Array.from({ length: 9 }, (_, i) => `<path d="M${90 + i * 26} ${S} L${100 + i * 26} 290 L${112 + i * 26} ${S} Z" fill="#0c0c12"/>`).join('');
  if (o.apron) extra += `<path d="M140 ${S} L150 300 L234 300 L244 ${S} Z" fill="${o.apron}"/>`;
  if (o.flour) extra += Array.from({ length: 14 }, () => `<circle cx="${R(130, 260)}" cy="${R(120, 360)}" r="${R(2, 5)}" fill="#f4f0e8" opacity="0.7"/>`).join('');
  if (o.tabard) extra += `<path d="M150 ${S} L156 296 L228 296 L234 ${S} Z" fill="${o.tabard}"/><path d="M178 330 q14 -10 28 0 q-6 4 -10 10" stroke="#cfd3d8" stroke-width="3" fill="none"/>`;
  if (o.symbol) extra += `<circle cx="192" cy="330" r="14" fill="#e8c860"/><path d="M192 316 l0 28 M178 330 l28 0" stroke="#fff3c0" stroke-width="3"/>`;
  if (o.candleStaff) extra += `<line x1="300" y1="${S}" x2="300" y2="210" stroke="#d8d0b8" stroke-width="8"/><circle cx="300" cy="200" r="34" fill="url(#glowGreen)" opacity="0.8"/><ellipse cx="300" cy="200" rx="5" ry="10" fill="#7aff8a"/>`;
  const pale = o.pale ? 'opacity="0.95"' : '';
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${S}" height="${S}" viewBox="0 0 ${S} ${S}">${defs(`<radialGradient id="bg"><stop offset="0" stop-color="${o.bg1}"/><stop offset="1" stop-color="${o.bg2}"/></radialGradient>`)}
  <g filter="url(#grain)"><rect width="${S}" height="${S}" fill="url(#bg)"/><g ${pale}>${hairBack}
  <path d="M70 ${S} Q80 300 192 280 Q304 300 314 ${S} Z" fill="${cloth}"/>
  ${o.armor ? `<path d="M80 ${S} Q90 304 192 290 Q294 304 304 ${S} Z" fill="${o.armor}"/>` + Array.from({ length: 6 }, (_, i) => `<path d="M${100 + i * 34} ${S} l0 -60" stroke="#00000033" stroke-width="3"/>`).join('') : ''}
  <rect x="172" y="230" width="40" height="60" fill="${skin}"/>
  <ellipse cx="192" cy="180" rx="60" ry="72" fill="${skin}"/>
  ${o.dwarf ? `<ellipse cx="192" cy="196" rx="66" ry="64" fill="${skin}"/>` : ''}
  <ellipse cx="170" cy="178" rx="6" ry="${o.closed ? 1.5 : 5}" fill="#1a1a1a"/><ellipse cx="214" cy="178" rx="6" ry="${o.closed ? 1.5 : 5}" fill="#1a1a1a"/>
  <path d="M158 160 l22 ${o.angry ? 4 : -4} M204 ${o.angry ? 164 : 156} l22 ${o.angry ? -4 : 4}" stroke="${o.brow || hair}" stroke-width="5" stroke-linecap="round"/>
  <path d="M192 186 l-6 22 l10 0" stroke="#00000055" stroke-width="3" fill="none"/>
  <path d="M176 226 Q192 ${o.smile ? 240 : 230} 208 226" stroke="#6a3030" stroke-width="4" fill="none" stroke-linecap="round"/>
  ${hairFront}${top}${extra}</g></g></svg>`;
}
const P = (o) => Object.assign({ bg1: '#4a3a2a', bg2: '#1a120c', skin: '#e0b48a', hair: '#3a2418', cloth: '#4a3a2a', style: 'short' }, o);

// ---------- criaturas ----------
function creature(kind, o = {}) {
  const S = 384, bg1 = o.bg1 || '#3a2a1a', bg2 = o.bg2 || '#0e0a08';
  let body = '';
  const eyes = (x1, x2, y, c, r = 7) => `<circle cx="${x1}" cy="${y}" r="${r * 3}" fill="url(#glowFire)" opacity="0.25"/><circle cx="${x1}" cy="${y}" r="${r}" fill="${c}"/><circle cx="${x2}" cy="${y}" r="${r}" fill="${c}"/>`;
  switch (kind) {
    case 'goblin': {
      const sk = o.skin || '#6a8a3a';
      body = `<path d="M90 ${S} Q100 300 192 290 Q284 300 294 ${S} Z" fill="${o.cloth || '#5a4a30'}"/>` + (o.hood ? `<path d="M100 330 Q96 150 192 100 Q288 150 284 330 Z" fill="${o.hood}"/>` : '') +
        `<path d="M140 170 L30 110 L130 210 Z M244 170 L354 110 L254 210 Z" fill="${sk}"/><ellipse cx="192" cy="190" rx="70" ry="76" fill="${sk}"/>` + eyes(162, 222, 176, '#ffd84a', 9) + `<circle cx="162" cy="176" r="3" fill="#111"/><circle cx="222" cy="176" r="3" fill="#111"/>` +
        `<path d="M184 186 Q190 250 210 232 Q200 214 196 186 Z" fill="${o.nose || '#5a7a2a'}"/><path d="M150 236 Q192 262 234 236" stroke="#2a1a10" stroke-width="5" fill="none"/><path d="M162 240 l6 10 l6 -8 M210 240 l6 8 l6 -10" fill="#eee"/>` +
        (o.pot ? `<path d="M118 130 Q120 74 192 70 Q264 74 266 130 Z" fill="#6a6a70"/><rect x="108" y="124" width="168" height="16" fill="#5a5a60"/><path d="M266 120 l40 -10" stroke="#5a5a60" stroke-width="10"/>` : '') +
        (o.bow ? `<path d="M300 100 Q360 220 300 340" stroke="#6a4a28" stroke-width="8" fill="none"/><line x1="300" y1="100" x2="300" y2="340" stroke="#ddd" stroke-width="2"/>` : '');
      break;
    }
    case 'orc': {
      const sk = o.skin || '#5a6a46';
      body = `<path d="M60 ${S} Q70 290 192 276 Q314 290 324 ${S} Z" fill="${o.cloth || '#4a3420'}"/>` + Array.from({ length: 7 }, (_, i) => `<circle cx="${100 + i * 30}" cy="${330}" r="5" fill="#9a9aa0"/>`).join('') +
        (o.braids ? Array.from({ length: 6 }, (_, i) => `<path d="M${130 + i * 24} 140 Q${120 + i * 26} 250 ${126 + i * 25} 300" stroke="#1a1410" stroke-width="12" fill="none"/><circle cx="${126 + i * 25}" cy="300" r="7" fill="#9a9aa0"/>`).join('') : '') +
        `<ellipse cx="192" cy="186" rx="76" ry="80" fill="${sk}"/><path d="M120 150 Q192 130 264 150" stroke="#2a3a20" stroke-width="12" fill="none"/>` + eyes(162, 222, 172, '#ff4a2a', 6) +
        `<path d="M176 190 l-6 20 l24 0 l-6 -20" fill="#3a4a2a"/><path d="M146 236 Q192 250 238 236" stroke="#1a1a10" stroke-width="5" fill="none"/>` +
        `<path d="M156 240 l-4 -34 l12 30 Z" fill="#eee"/>` + (o.broken ? `<path d="M228 240 l2 -14 l8 2 Z" fill="#eee"/>` : `<path d="M228 240 l4 -34 l-12 30 Z" fill="#eee"/>`) + (o.scar ? `<path d="M210 130 l24 70" stroke="#2a1a10" stroke-width="5"/>` : '');
      break;
    }
    case 'skull': {
      body = (o.hood ? `<path d="M90 ${S} Q86 140 192 80 Q298 140 294 ${S} Z" fill="${o.hood}"/>` : `<path d="M80 ${S} Q90 300 192 290 Q294 300 304 ${S} Z" fill="#5a4a3a"/>` + Array.from({ length: 4 }, (_, i) => `<path d="M130 ${310 + i * 18} q62 -12 124 0" stroke="#d8d0b8" stroke-width="8" fill="none"/>`).join('')) +
        `<ellipse cx="192" cy="170" rx="70" ry="76" fill="#d8d0b8"/><rect x="152" y="226" width="80" height="40" rx="10" fill="#d8d0b8"/>` + `<ellipse cx="164" cy="172" rx="20" ry="24" fill="#120e0a"/><ellipse cx="220" cy="172" rx="20" ry="24" fill="#120e0a"/>` +
        `<circle cx="164" cy="174" r="8" fill="#7aff8a"/><circle cx="220" cy="174" r="8" fill="#7aff8a"/><circle cx="164" cy="174" r="30" fill="url(#glowGreen)" opacity="0.5"/><circle cx="220" cy="174" r="30" fill="url(#glowGreen)" opacity="0.5"/>` +
        `<path d="M184 200 l8 18 l8 -18 Z" fill="#120e0a"/>` + Array.from({ length: 6 }, (_, i) => `<line x1="${160 + i * 13}" y1="232" x2="${160 + i * 13}" y2="262" stroke="#6a6250" stroke-width="3"/>`).join('') + `<path d="M150 120 l20 30 l-8 18" stroke="#8a826a" stroke-width="3" fill="none"/>` +
        (o.bow ? `<path d="M300 90 Q360 210 300 330" stroke="#d8d0b8" stroke-width="8" fill="none"/>` : '');
      break;
    }
    case 'ghoul': {
      body = `<path d="M70 ${S} Q80 300 192 286 Q304 300 314 ${S} Z" fill="#2a2a26"/><ellipse cx="192" cy="186" rx="64" ry="80" fill="#8a8a7a"/><path d="M140 150 Q192 120 244 150" stroke="#5a5a4a" stroke-width="6" fill="none"/>` +
        `<ellipse cx="166" cy="176" rx="14" ry="10" fill="#1a1a14"/><ellipse cx="218" cy="176" rx="14" ry="10" fill="#1a1a14"/><circle cx="166" cy="176" r="4" fill="#ffe04a"/><circle cx="218" cy="176" r="4" fill="#ffe04a"/>` +
        `<path d="M150 236 Q192 270 234 236 Q192 250 150 236 Z" fill="#1a0a0a"/>` + Array.from({ length: 8 }, (_, i) => `<path d="M${156 + i * 10} 238 l5 12 l5 -12" fill="#e8e0c8"/>`).join('') +
        `<path d="M60 300 l-20 -60 M80 300 l-6 -70 M100 304 l10 -66" stroke="#8a8a7a" stroke-width="8" stroke-linecap="round"/>`;
      break;
    }
    case 'wolf': {
      const fur = o.fur || '#6a6a6a';
      body = `<path d="M90 ${S} Q120 260 192 250 Q264 260 294 ${S} Z" fill="${fur}"/><path d="M110 200 L90 60 L170 140 Z M274 200 L294 60 L214 140 Z" fill="${fur}"/><path d="M118 180 L104 90 L156 146 Z M266 180 L280 90 L228 146 Z" fill="#3a2a2a"/>` +
        `<ellipse cx="192" cy="190" rx="90" ry="80" fill="${fur}"/><path d="M150 210 Q192 330 234 210 Z" fill="${o.muzzle || '#8a8a8a'}"/><ellipse cx="192" cy="278" rx="18" ry="12" fill="#111"/>` + eyes(156, 228, 180, '#ffd84a', 8) +
        `<circle cx="156" cy="180" r="3" fill="#111"/><circle cx="228" cy="180" r="3" fill="#111"/><path d="M170 300 l6 16 l6 -14 M202 300 l6 14 l6 -16" fill="#eee"/>` + (o.scar ? `<path d="M120 150 l60 80 M130 140 l60 80" stroke="#3a2a2a" stroke-width="4"/>` : '');
      break;
    }
    case 'spider': {
      body = Array.from({ length: 8 }, (_, i) => { const d = i < 4 ? -1 : 1, k = i % 4; return `<path d="M192 220 q${d * (90 + k * 20)} ${-110 + k * 50} ${d * (170 + k * 6)} ${-40 + k * 70}" stroke="#111014" stroke-width="12" fill="none" stroke-linecap="round"/>`; }).join('') +
        `<ellipse cx="192" cy="320" rx="100" ry="90" fill="${o.small ? '#3a2a20' : '#141016'}"/><path d="M150 300 l40 20 l40 -20" stroke="#8a2020" stroke-width="6" fill="none"/><ellipse cx="192" cy="200" rx="64" ry="56" fill="${o.small ? '#4a3020' : '#1c1620'}"/>` +
        [[168, 186, 10], [216, 186, 10], [150, 204, 6], [234, 204, 6], [180, 168, 5], [204, 168, 5], [140, 186, 4], [244, 186, 4]].map(([x, y, r]) => `<circle cx="${x}" cy="${y}" r="${r}" fill="#ff3a3a"/>`).join('') + `<circle cx="192" cy="190" r="70" fill="url(#glowRed)" opacity="0.2"/>` +
        `<path d="M176 240 q-6 20 6 30 M208 240 q6 20 -6 30" stroke="#2a2028" stroke-width="10" fill="none"/>`;
      break;
    }
    case 'troll': {
      const sk = o.skin || '#5a7044';
      body = `<path d="M30 ${S} Q50 270 192 260 Q334 270 354 ${S} Z" fill="${sk}"/><ellipse cx="192" cy="180" rx="100" ry="96" fill="${sk}"/>` + Array.from({ length: 12 }, () => `<circle cx="${R(110, 280)}" cy="${R(100, 260)}" r="${R(4, 9)}" fill="#4a5a34"/>`).join('') +
        `<ellipse cx="192" cy="200" rx="30" ry="44" fill="#4a6034"/>` + eyes(150, 234, 150, '#ffcf4a', 6) + `<path d="M120 250 Q192 300 264 250" stroke="#1a1a10" stroke-width="8" fill="none"/><path d="M140 256 l-6 -40 l18 34 Z M244 256 l6 -40 l-18 34 Z" fill="#e8e0c0"/>` +
        `<path d="M104 140 Q140 110 170 130 M214 130 Q244 110 280 140" stroke="#2a3a1a" stroke-width="10" fill="none"/>` + (o.young ? `<circle cx="192" cy="86" r="12" fill="#8a6a2a"/>` : `<path d="M150 70 Q192 40 234 70" stroke="#3a2a1a" stroke-width="14" fill="none"/>`);
      break;
    }
    case 'armor': {
      body = `<path d="M60 ${S} Q70 290 192 276 Q314 290 324 ${S} Z" fill="#7a808a"/><path d="M100 ${S} l0 -70 M284 ${S} l0 -70" stroke="#5a606a" stroke-width="6"/>` +
        `<path d="M110 240 Q104 90 192 70 Q280 90 274 240 Q192 270 110 240 Z" fill="#8a909a"/><path d="M192 70 l0 190" stroke="#6a707a" stroke-width="6"/><rect x="124" y="160" width="136" height="16" fill="#0a0c10"/>` +
        `<rect x="124" y="164" width="136" height="8" fill="#6ab0ff"/><circle cx="192" cy="168" r="90" fill="url(#glowBlue)" opacity="0.35"/>` + Array.from({ length: 10 }, (_, i) => `<circle cx="${124 + i * 15}" cy="${226}" r="3" fill="#3a404a"/>`).join('') + `<path d="M160 110 l8 -14 l8 14 l8 -14 l8 14" stroke="#6ab0ff" stroke-width="3" fill="none"/>`;
      break;
    }
    case 'dragon': {
      body = `<path d="M40 ${S} Q60 280 192 270 Q324 280 344 ${S} Z" fill="#7a2416"/>` + Array.from({ length: 10 }, (_, i) => `<path d="M${70 + i * 26} ${S} l13 -30 l13 30" fill="#5a1a10"/>`).join('') +
        `<path d="M120 110 L60 10 L150 90 Z M264 110 L324 10 L234 90 Z" fill="#2a0e08"/><path d="M100 160 L30 130 L110 190 Z M284 160 L354 130 L274 190 Z" fill="#5a1a10"/>` +
        `<path d="M110 120 Q192 70 274 120 L262 250 Q192 300 122 250 Z" fill="#8a2a18"/><path d="M140 220 Q192 330 244 220 L232 290 Q192 320 152 290 Z" fill="#7a2416"/>` +
        `<ellipse cx="156" cy="170" rx="18" ry="10" fill="#ffd24a"/><ellipse cx="228" cy="170" rx="18" ry="10" fill="#ffd24a"/><ellipse cx="156" cy="170" rx="4" ry="10" fill="#1a0604"/><ellipse cx="228" cy="170" rx="4" ry="10" fill="#1a0604"/>` +
        `<circle cx="156" cy="170" r="40" fill="url(#glowFire)" opacity="0.4"/><circle cx="228" cy="170" r="40" fill="url(#glowFire)" opacity="0.4"/>` +
        `<ellipse cx="176" cy="290" rx="6" ry="4" fill="#1a0604"/><ellipse cx="208" cy="290" rx="6" ry="4" fill="#1a0604"/>` + Array.from({ length: 8 }, (_, i) => `<path d="M${150 + i * 12} 300 l6 14 l6 -14" fill="#f0e0c0"/>`).join('') +
        `<path d="M130 140 Q192 116 254 140" stroke="#5a1a10" stroke-width="8" fill="none"/>` + (o.sleepy ? `<path d="M138 160 L176 168 M208 168 L246 160" stroke="#7a2416" stroke-width="10"/>` : '');
      break;
    }
  }
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${S}" height="${S}" viewBox="0 0 ${S} ${S}">${defs(`<radialGradient id="bg"><stop offset="0" stop-color="${bg1}"/><stop offset="1" stop-color="${bg2}"/></radialGradient>`)}
  <g filter="url(#grain)"><rect width="${S}" height="${S}" fill="url(#bg)"/>${body}</g></svg>`;
}

const portraits = {
  retrato_m01: () => portrait(P({ skin: '#e0b090', hair: '#6a3a1a', cloth: '#5a5a66', armor: '#8a909a', style: 'braid', bg1: '#5a6a7a', smile: true })),
  retrato_m02: () => portrait(P({ skin: '#d8a070', hair: '#b07030', cloth: '#2e4a2a', style: 'hood', hoodColor: '#2e5a2a', bg1: '#3a5a3a' })),
  retrato_m03: () => portrait(P({ skin: '#c89070', hair: '#1a1a1a', cloth: '#2a2a2e', style: 'short', mask: '#141418', bg1: '#3a3a4a', smile: true })),
  retrato_m04: () => portrait(P({ skin: '#e8c0a0', hair: '#e8e8e8', cloth: '#2a2a6a', style: 'bald', beard: '#eeeeee', longBeard: true, wizardHat: '#2a2a6a', bg1: '#3a3a7a' })),
  retrato_m05: () => portrait(P({ skin: '#8a5a3a', hair: '#1a0a0a', cloth: '#6a1a1a', style: 'long', emberEyes: true, bg1: '#7a2a1a' })),
  retrato_m06: () => portrait(P({ skin: '#7a4a2a', hair: '#1a1210', cloth: '#c8a040', style: 'bald', symbol: true, bg1: '#8a6a2a', closed: true })),
  retrato_m07: () => portrait(P({ skin: '#e8b090', hair: '#c04a1a', cloth: '#5a4a3a', style: 'braid', beard: '#c04a1a', dwarf: true, helmet: '#7a7a80', bg1: '#6a4a2a' })),
  retrato_m08: () => portrait(P({ skin: '#d0a080', hair: '#3a2a1a', cloth: '#5a3a2a', style: 'long', scar: true, beard: '#3a2a1a', bg1: '#5a3a2a', angry: true })),
  npc_berta: () => portrait(P({ skin: '#f0c0a0', hair: '#8a4a2a', cloth: '#7a4a3a', style: 'bun', apron: '#e8e0c8', bg1: '#7a5a3a', smile: true })),
  npc_bento: () => portrait(P({ skin: '#e0b090', hair: '#e0e0e0', cloth: '#4a4a3a', style: 'bald', beard: '#e8e8e8', longBeard: true, bg1: '#4a4a3a' })),
  npc_hugo: () => portrait(P({ skin: '#e8b890', hair: '#5a3a1a', cloth: '#8a7a5a', style: 'short', beard: '#5a3a1a', flour: true, bg1: '#6a5a3a' })),
  npc_isolda: () => portrait(P({ skin: '#f0d0b8', hair: '#1a1210', cloth: '#1a1a20', style: 'braid', circlet: true, bg1: '#3a3a4a' })),
  npc_rodrigo: () => portrait(P({ skin: '#ecd0b8', hair: '#1a1a1a', cloth: '#141418', style: 'short', beard: '#1a1a1a', bg1: '#3a2a3a', brow: '#000', angry: true })),
  npc_brunilda: () => portrait(P({ skin: '#e0b898', hair: '#a8a8a8', cloth: '#5a5a62', armor: '#8a909a', style: 'short', scar: true, tabard: '#151518', bg1: '#4a4a52' })),
  npc_aldemar: () => portrait(P({ skin: '#f0d0b0', hair: '#f0f0f0', cloth: '#2a2a5a', style: 'bald', beard: '#f4f4f4', longBeard: true, glasses: true, wizardHat: '#3a2a5a', raven: true, bg1: '#2a2a4a' })),
  npc_morvan: () => portrait(P({ skin: '#e8e0d8', hair: '#0a0a0a', cloth: '#0c0c12', style: 'long', feathers: true, candleStaff: true, bg1: '#1a2a1a', bg2: '#050805', pale: true, brow: '#000', angry: true })),
  npc_gorgolho: () => creature('goblin', { pot: true, cloth: '#d8d0b8', bg1: '#3a4a2a' }),
  npc_ugra: () => creature('orc', { braids: true, broken: true, skin: '#5a6a50', bg1: '#5a3a2a' }),
  npc_vharzul: () => creature('dragon', { bg1: '#8a2a10', bg2: '#1a0604' }),
  inimigo_goblin: () => creature('goblin', { bg1: '#3a4a2a' }),
  inimigo_goblin_arqueiro: () => creature('goblin', { hood: '#3a2a1a', bow: true, skin: '#5a7a34', bg1: '#2a3a20' }),
  inimigo_orc: () => creature('orc', { scar: true, bg1: '#4a3a2a' }),
  inimigo_esqueleto: () => creature('skull', { bg1: '#2a3a2a' }),
  inimigo_esqueleto_arqueiro: () => creature('skull', { hood: '#2a2a24', bow: true, bg1: '#1a2a1a' }),
  inimigo_carnical: () => creature('ghoul', { bg1: '#3a3a2a' }),
  inimigo_lobo: () => creature('wolf', { bg1: '#2a3040' }),
  inimigo_lobo_alfa: () => creature('wolf', { fur: '#4a4a50', muzzle: '#6a6a70', scar: true, bg1: '#3a2030' }),
  inimigo_aranha: () => creature('spider', { bg1: '#2a1a2a' }),
  inimigo_aranha_filhote: () => creature('spider', { small: true, bg1: '#3a2a1a' }),
  inimigo_troll: () => creature('troll', { bg1: '#2a3a2a' }),
  inimigo_armadura: () => creature('armor', { bg1: '#1a2a4a' }),
  inimigo_guarda_castelo: () => portrait(P({ skin: '#e0b898', hair: '#5a4030', cloth: '#3a3a42', armor: '#8a909a', style: 'short', helmet: '#8a909a', tabard: '#151518', bg1: '#4a4a5a' })),
  inimigo_valentao: () => portrait(P({ skin: '#d89a70', hair: '#7a3a1a', cloth: '#8a3a2a', style: 'bald', beard: '#7a3a1a', bg1: '#5a3a2a', angry: true })),
};

// ---------- mapa do Vale de Corvalto ----------
function mapa() {
  const S = 1024;
  let s = `<svg xmlns="http://www.w3.org/2000/svg" width="${S}" height="${S}" viewBox="0 0 ${S} ${S}">${defs(`<radialGradient id="parch"><stop offset="0" stop-color="#efe2c2"/><stop offset="1" stop-color="#c9b385"/></radialGradient>`)}
  <rect width="${S}" height="${S}" fill="url(#parch)"/>`;
  // montanhas ao norte e o Monte Fendido
  for (let i = 0; i < 26; i++) { const x = R(380, 1000), y = R(30, 200); const w = R(30, 60); s += `<path d="M${x - w} ${y + w * 0.8} L${x} ${y - w * 0.4} L${x + w} ${y + w * 0.8}" fill="#d8c8a0" stroke="#7a6440" stroke-width="3"/>`; }
  s += `<path d="M640 230 L740 40 L840 230 Z" fill="#c8a888" stroke="#5a3a24" stroke-width="5"/><path d="M736 46 L748 120 L732 180" stroke="#7a2a1a" stroke-width="6" fill="none"/>` + `<path d="M740 40 q10 -20 0 -34 q-14 -10 -6 -30" stroke="#9a5a4a" stroke-width="4" fill="none"/>`;
  // florestas
  for (let i = 0; i < 90; i++) { const x = R(560, 960), y = R(420, 760); s += `<path d="M${x} ${y} l9 -20 l9 20 Z" fill="#7a8a5a" stroke="#4a5a34" stroke-width="2"/>`; }
  for (let i = 0; i < 40; i++) { const x = R(320, 620), y = R(560, 720); s += `<circle cx="${x}" cy="${y}" r="9" fill="#8a9a6a" stroke="#4a5a34" stroke-width="2"/>`; }
  // rio e riacho
  s += `<path d="M560 0 Q520 120 580 240 Q620 300 560 360 Q470 470 300 560 Q200 620 120 760 Q80 860 60 1024" stroke="#7d98a2" stroke-width="16" fill="none"/>`;
  s += `<path d="M560 240 Q600 250 640 240" stroke="#7d98a2" stroke-width="8" fill="none"/>`;
  // colinas
  for (let i = 0; i < 14; i++) { const x = R(480, 640), y = R(440, 540); s += `<path d="M${x - 20} ${y} Q${x} ${y - 22} ${x + 20} ${y}" stroke="#7a6440" stroke-width="3" fill="none"/>`; }
  for (let i = 0; i < 10; i++) { const x = R(60, 220), y = R(240, 360); s += `<path d="M${x - 20} ${y} Q${x} ${y - 22} ${x + 20} ${y}" stroke="#7a6440" stroke-width="3" fill="none"/>`; }
  s += `<g transform="translate(110 110)"><circle r="46" fill="none" stroke="#6a5434" stroke-width="3"/><path d="M0 -42 L8 0 L0 42 L-8 0 Z" fill="#6a5434"/><text y="-52" text-anchor="middle" font-family="serif" font-size="22" fill="#6a5434">N</text></g>`;
  s += `<text x="512" y="985" text-anchor="middle" font-family="serif" font-style="italic" font-size="38" fill="#5a4630">Vale de Corvalto</text>`;
  s += `<rect width="${S}" height="${S}" fill="none" stroke="#4a3a24" stroke-width="18"/></svg>`;
  return s;
}

(async () => {
  const only = process.argv[3] ? new Set(process.argv[3].split(',')) : null;
  const browser = await chromium.launch();
  const page = await browser.newPage();
  async function render(name, svg, w, h, q = 82) {
    if (only && !only.has(name)) return;
    // Preserva as pinturas originais e os retratos jogáveis, inclusive em exportações para outra pasta.
    if (protegida(name)) return;
    await page.setViewportSize({ width: w, height: h });
    await page.setContent(`<html><body style="margin:0">${svg}</body></html>`);
    await page.screenshot({ path: path.join(OUT, name + '.jpg'), type: 'jpeg', quality: q, clip: { x: 0, y: 0, width: w, height: h } });
  }
  let n = 0;
  for (const [name, f] of Object.entries(scenes)) { seed = name.length * 131 + 3; await render(name, f(), W, H); n++; }
  for (const [name, f] of Object.entries(portraits)) { seed = name.length * 17 + 5; await render(name, f(), 384, 384, 85); n++; }
  seed = 77; await render('mapa_coroa', mapa(), 1024, 1024, 85); n++;
  await browser.close();
  console.log('Arte medieval gerada em', OUT, ':', n, 'imagens');
})();
