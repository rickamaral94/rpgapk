// Gera toda a arte original do jogo (cenas, retratos, mapa) como SVG procedural
// e renderiza para JPEG com o Chromium do Playwright.
// Uso: node tools/art/generate-art.js app/src/main/assets/img
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

const OUT = process.argv[2] || 'app/src/main/assets/img';
fs.mkdirSync(OUT, { recursive: true });

// ---------- utilitários ----------
let seed = 7;
const rnd = () => { seed = (seed * 16807) % 2147483647; return (seed - 1) / 2147483646; };
const R = (a, b) => a + rnd() * (b - a);
const W = 1024, H = 576;

const defs = (extra = '') => `<defs>
  <filter id="blur8"><feGaussianBlur stdDeviation="8"/></filter>
  <filter id="blur20"><feGaussianBlur stdDeviation="20"/></filter>
  <filter id="blur3"><feGaussianBlur stdDeviation="3"/></filter>
  <filter id="grain"><feTurbulence type="fractalNoise" baseFrequency="0.9" numOctaves="2" result="n"/><feColorMatrix type="saturate" values="0"/><feComponentTransfer><feFuncA type="table" tableValues="0 0.07"/></feComponentTransfer><feBlend in="SourceGraphic" mode="multiply"/></filter>
  ${extra}</defs>`;

const grad = (id, stops, vertical = true) => `<linearGradient id="${id}" x1="0" y1="0" x2="${vertical ? 0 : 1}" y2="${vertical ? 1 : 0}">${stops.map((c, i) => `<stop offset="${i / (stops.length - 1)}" stop-color="${c}"/>`).join('')}</linearGradient>`;
const rgrad = (id, inner, outer) => `<radialGradient id="${id}"><stop offset="0" stop-color="${inner}"/><stop offset="1" stop-color="${outer}" stop-opacity="0"/></radialGradient>`;

function sky(c) { return `<rect width="${W}" height="${H}" fill="url(#sky)"/>` }
function stars(n, maxY) { let s = ''; for (let i = 0; i < n; i++) s += `<circle cx="${R(0, W)}" cy="${R(0, maxY)}" r="${R(0.5, 1.8)}" fill="#fff" opacity="${R(0.3, 0.9)}"/>`; return s; }
function moon(x, y, r, c = '#f3ecd2') { return `<circle cx="${x}" cy="${y}" r="${r * 3}" fill="url(#glowMoon)"/><circle cx="${x}" cy="${y}" r="${r}" fill="${c}"/>`; }
function sea(y, c1, c2) {
  let s = `<rect x="0" y="${y}" width="${W}" height="${H - y}" fill="url(#seaG)"/>`;
  for (let i = 0; i < 40; i++) { const yy = R(y + 5, H); const x = R(-50, W); const w = R(20, 90) * (yy - y + 40) / 200; s += `<path d="M${x} ${yy} q${w / 2} -4 ${w} 0" stroke="${c2}" stroke-width="${1 + (yy - y) / 120}" fill="none" opacity="0.5"/>`; }
  return s;
}
function ridge(y, amp, color, step = 60, opacity = 1) {
  let d = `M0 ${H} L0 ${y}`; for (let x = 0; x <= W + step; x += step) d += ` L${x} ${y + R(-amp, amp)}`; d += ` L${W} ${H} Z`;
  return `<path d="${d}" fill="${color}" opacity="${opacity}"/>`;
}
function cliff(x1, x2, top, color, jag = 18) {
  let d = `M${x1} ${H} L${x1} ${top + R(0, 30)}`; for (let x = x1; x <= x2; x += 40) d += ` L${x} ${top + R(-jag, jag)}`; d += ` L${x2} ${top + 60} L${x2 + 40} ${H} Z`;
  return `<path d="${d}" fill="${color}"/>`;
}
function lighthouse(x, base, h, lit, opts = {}) {
  const w1 = h * 0.16, w2 = h * 0.1, top = base - h;
  const beam = lit ? `<path d="M${x} ${top - h * 0.1} L${x - 700} ${top - 160} L${x - 700} ${top + 60} Z" fill="url(#beam)" opacity="0.55"/><path d="M${x} ${top - h * 0.1} L${x + 600} ${top - 120} L${x + 600} ${top + 40} Z" fill="url(#beam2)" opacity="0.35"/><circle cx="${x}" cy="${top - h * 0.1}" r="${h * 0.35}" fill="url(#glowLamp)"/>` : '';
  const stripes = [0.25, 0.5, 0.75].map(f => { const yy = base - h * f; const ww = w1 - (w1 - w2) * f; return `<rect x="${x - ww}" y="${yy - h * 0.06}" width="${ww * 2}" height="${h * 0.07}" fill="${opts.stripe || '#7a2e2e'}" opacity="0.85"/>`; }).join('');
  return `${beam}<path d="M${x - w1} ${base} L${x - w2} ${top} L${x + w2} ${top} L${x + w1} ${base} Z" fill="${opts.body || '#e8e3d6'}"/>${stripes}
  <rect x="${x - w2 * 1.3}" y="${top - h * 0.05}" width="${w2 * 2.6}" height="${h * 0.05}" fill="#2a2a2e"/>
  <rect x="${x - w2 * 0.9}" y="${top - h * 0.17}" width="${w2 * 1.8}" height="${h * 0.12}" fill="${lit ? '#ffe9a6' : '#1b2430'}" stroke="#2a2a2e" stroke-width="3"/>
  <path d="M${x - w2 * 1.1} ${top - h * 0.17} L${x} ${top - h * 0.27} L${x + w2 * 1.1} ${top - h * 0.17} Z" fill="#2a2a2e"/>`;
}
function house(x, y, w, h, wall, roof, lit) {
  let s = `<rect x="${x}" y="${y}" width="${w}" height="${h}" fill="${wall}"/><path d="M${x - 6} ${y} L${x + w / 2} ${y - h * 0.6} L${x + w + 6} ${y} Z" fill="${roof}"/>`;
  const win = lit ? '#ffcf70' : '#26313d';
  s += `<rect x="${x + w * 0.2}" y="${y + h * 0.3}" width="${w * 0.2}" height="${h * 0.25}" fill="${win}"/><rect x="${x + w * 0.6}" y="${y + h * 0.3}" width="${w * 0.2}" height="${h * 0.25}" fill="${win}"/>`;
  if (lit) s += `<circle cx="${x + w * 0.3}" cy="${y + h * 0.42}" r="${w * 0.4}" fill="url(#glowWin)"/>`;
  return s;
}
function village(y, n, lit, wall = '#d9d2c3', roof = '#5a3c32') { let s = ''; let x = R(500, 560); for (let i = 0; i < n; i++) { const w = R(40, 70); const h = R(35, 55); s += house(x, y - h + R(-10, 10), w, h, wall, roof, lit && rnd() > 0.3); x += w + R(5, 25); } return s; }
function fog(y, n, color = '#dfe7ec', op = 0.35) { let s = ''; for (let i = 0; i < n; i++) s += `<ellipse cx="${R(-100, W + 100)}" cy="${y + R(-40, 40)}" rx="${R(120, 300)}" ry="${R(20, 50)}" fill="${color}" opacity="${R(op * 0.5, op)}" filter="url(#blur20)"/>`; return s; }
function figure(x, y, s, color = '#14161c', opts = {}) {
  const head = opts.hood ? `<path d="M${x - 9 * s} ${y - 52 * s} Q${x} ${y - 75 * s} ${x + 9 * s} ${y - 52 * s} L${x + 7 * s} ${y - 40 * s} L${x - 7 * s} ${y - 40 * s} Z" fill="${color}"/>` : `<circle cx="${x}" cy="${y - 50 * s}" r="${8 * s}" fill="${color}"/>`;
  return `${head}<path d="M${x - 14 * s} ${y} L${x - 11 * s} ${y - 40 * s} Q${x} ${y - 46 * s} ${x + 11 * s} ${y - 40 * s} L${x + 14 * s} ${y} Z" fill="${color}"/>` + (opts.lantern ? `<circle cx="${x + 16 * s}" cy="${y - 22 * s}" r="${4 * s}" fill="#ffd36b"/><circle cx="${x + 16 * s}" cy="${y - 22 * s}" r="${30 * s}" fill="url(#glowLamp)"/>` : '') + (opts.spear ? `<line x1="${x + 12 * s}" y1="${y}" x2="${x + 18 * s}" y2="${y - 80 * s}" stroke="${color}" stroke-width="${2.5 * s}"/>` : '');
}
function ghost(x, y, s, op = 0.55) { return `<g opacity="${op}" filter="url(#blur3)"><path d="M${x - 14 * s} ${y} Q${x - 18 * s} ${y - 40 * s} ${x - 8 * s} ${y - 48 * s} Q${x} ${y - 62 * s} ${x + 8 * s} ${y - 48 * s} Q${x + 18 * s} ${y - 40 * s} ${x + 14 * s} ${y} Q${x + 7 * s} ${y - 8 * s} ${x} ${y} Q${x - 7 * s} ${y - 8 * s} ${x - 14 * s} ${y} Z" fill="#cfe8ea"/><circle cx="${x - 4 * s}" cy="${y - 46 * s}" r="${2 * s}" fill="#0d2a33"/><circle cx="${x + 4 * s}" cy="${y - 46 * s}" r="${2 * s}" fill="#0d2a33"/></g>`; }
function boat(x, y, s, color = '#3a2a22', broken = false) { return `<path d="M${x - 60 * s} ${y} Q${x} ${y + 25 * s} ${x + 60 * s} ${y} L${x + 50 * s} ${y + 12 * s} Q${x} ${y + 30 * s} ${x - 50 * s} ${y + 12 * s} Z" fill="${color}" transform="rotate(${broken ? 14 : 0} ${x} ${y})"/>` + `<line x1="${x}" y1="${y}" x2="${x + (broken ? 25 : 0) * s}" y2="${y - 70 * s}" stroke="${color}" stroke-width="${4 * s}"/>`; }
function interior(wall1, wall2, floor) { return `<rect width="${W}" height="${H}" fill="url(#wallG)"/><rect y="${H * 0.72}" width="${W}" height="${H * 0.28}" fill="${floor}"/>` + Array.from({ length: 12 }, (_, i) => `<line x1="${i * 90}" y1="${H * 0.72}" x2="${i * 90 - 60}" y2="${H}" stroke="#00000033" stroke-width="2"/>`).join('') + Array.from({ length: 7 }, (_, i) => `<line x1="${i * 160 + 40}" y1="0" x2="${i * 160 + 40}" y2="${H * 0.72}" stroke="#00000022" stroke-width="10"/>`).join(''); }
function lantern(x, y, s = 1) { return `<circle cx="${x}" cy="${y}" r="${70 * s}" fill="url(#glowLamp)"/><rect x="${x - 7 * s}" y="${y - 10 * s}" width="${14 * s}" height="${20 * s}" fill="#ffd36b" stroke="#3a2a1a" stroke-width="2"/><line x1="${x}" y1="${y - 10 * s}" x2="${x}" y2="0" stroke="#2a1d14" stroke-width="2"/>`; }
function table(x, y, w) { return `<rect x="${x}" y="${y}" width="${w}" height="12" fill="#5b3a26"/><rect x="${x + 8}" y="${y + 12}" width="8" height="50" fill="#432a1b"/><rect x="${x + w - 16}" y="${y + 12}" width="8" height="50" fill="#432a1b"/>`; }
function window_(x, y, w, h, inside = '#22344a', moonlit = true) { return `<rect x="${x}" y="${y}" width="${w}" height="${h}" fill="${inside}" stroke="#3b2a20" stroke-width="8"/><line x1="${x + w / 2}" y1="${y}" x2="${x + w / 2}" y2="${y + h}" stroke="#3b2a20" stroke-width="5"/><line x1="${x}" y1="${y + h / 2}" x2="${x + w}" y2="${y + h / 2}" stroke="#3b2a20" stroke-width="5"/>` + (moonlit ? `<circle cx="${x + w * 0.7}" cy="${y + h * 0.3}" r="${w * 0.12}" fill="#e8e2c8"/>` : ''); }
function caveArch(color = '#0b0f14') { return `<path d="M0 0 L${W} 0 L${W} ${H} L${W * 0.85} ${H} Q${W * 0.8} ${H * 0.2} ${W * 0.5} ${H * 0.12} Q${W * 0.2} ${H * 0.2} ${W * 0.15} ${H} L0 ${H} Z" fill="${color}"/>`; }
function nacreWall(x, y, w, h) { return `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="30" fill="url(#nacre)"/>` + Array.from({ length: 14 }, () => `<path d="M${x + R(0, w)} ${y + R(0, h)} q${R(-40, 40)} ${R(-40, 40)} ${R(-60, 60)} ${R(-30, 30)}" stroke="#ffffff" stroke-opacity="0.35" stroke-width="2" fill="none"/>`).join(''); }
function stone(x, y, r, cracked) { return `<circle cx="${x}" cy="${y}" r="${r * 4}" fill="url(#glowStone)"/><path d="M${x} ${y - r} L${x + r * 0.8} ${y} L${x} ${y + r} L${x - r * 0.8} ${y} Z" fill="#ffe08a" stroke="#fff7d1" stroke-width="2"/>` + (cracked ? `<path d="M${x - r * 0.2} ${y - r * 0.8} L${x + r * 0.1} ${y - r * 0.2} L${x - r * 0.15} ${y + r * 0.3} L${x + r * 0.1} ${y + r * 0.8}" stroke="#7a4a10" stroke-width="2" fill="none"/>` : ''); }
function saltMounds(y) { let s = ''; for (let i = 0; i < 9; i++) { const x = R(0, W); const w = R(80, 180); const h = R(40, 110); s += `<path d="M${x - w / 2} ${y} Q${x} ${y - h * 2} ${x + w / 2} ${y} Z" fill="#f2f0ea" stroke="#c9c4b6" stroke-width="2"/>`; } return s; }
function shells(n, y1, y2) { let s = ''; for (let i = 0; i < n; i++) s += `<ellipse cx="${R(0, W)}" cy="${R(y1, y2)}" rx="${R(3, 9)}" ry="${R(2, 6)}" fill="${['#f4e6d8', '#e9c9b5', '#d9e6ea', '#f2d6e0'][i % 4]}" opacity="0.8"/>`; return s; }
function books(x, y, w, h) { let s = `<rect x="${x}" y="${y}" width="${w}" height="${h}" fill="#3a2618"/>`; for (let r = 0; r < 4; r++) { let bx = x + 6; const by = y + r * (h / 4) + 6; while (bx < x + w - 14) { const bw = R(8, 16); s += `<rect x="${bx}" y="${by + R(0, 8)}" width="${bw}" height="${h / 4 - 14}" fill="${['#7a2e2e', '#2e4a7a', '#4a6a3a', '#8a6a2a', '#5a3a5a'][Math.floor(R(0, 5))]}"/>`; bx += bw + 2; } s += `<rect x="${x}" y="${by + h / 4 - 8}" width="${w}" height="5" fill="#24170f"/>`; } return s; }

function scene(skyStops, seaStops, body) {
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${W}" height="${H}" viewBox="0 0 ${W} ${H}">${defs(grad('sky', skyStops) + grad('seaG', seaStops) + grad('wallG', ['#4a3628', '#2b1f17']) +
    rgrad('glowMoon', '#fff7d6', '#fff7d6') + rgrad('glowLamp', '#ffd36b', '#ffd36b') + rgrad('glowWin', '#ffcf70', '#ffcf70') + rgrad('glowStone', '#fff1b0', '#ffd36b') +
    `<linearGradient id="beam" x1="1" y1="0" x2="0" y2="0"><stop offset="0" stop-color="#fff3c0"/><stop offset="1" stop-color="#fff3c0" stop-opacity="0"/></linearGradient>` +
    `<linearGradient id="beam2" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#fff3c0"/><stop offset="1" stop-color="#fff3c0" stop-opacity="0"/></linearGradient>` +
    `<linearGradient id="nacre" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#e7f3f5"/><stop offset="0.3" stop-color="#d9c9ef"/><stop offset="0.6" stop-color="#c4ecdf"/><stop offset="1" stop-color="#f5dfe9"/></linearGradient>`)}
    <g filter="url(#grain)"><rect width="${W}" height="${H}" fill="url(#sky)"/>${body}</g></svg>`;
}

const NIGHT = ['#0b1426', '#1d2f4d', '#3b4f6b'], NIGHT_SEA = ['#14243a', '#060b14'];
const DUSK = ['#2a2440', '#7a4a5a', '#d9845a'], DUSK_SEA = ['#3a3550', '#0f1424'];
const DAWN = ['#7d8aa6', '#c9b7b0', '#efd9b8'], DAWN_SEA = ['#6c7d90', '#2a3442'];
const GREY = ['#5d6a78', '#8b97a3', '#b8c0c6'], GREY_SEA = ['#4b5866', '#1f2933'];

const scenes = {
  cena_vila: () => scene(DUSK, DUSK_SEA, stars(30, 150) + sea(330, '#2a3350', '#8a8fb0') + lighthouse(150, 300, 190, false) + ridge(305, 6, '#2a2630') + cliff(460, 1024, 330, '#2d2a2e') + village(345, 8, true) + fog(360, 8, '#e9dfe6', 0.3) + figure(700, 470, 1.1, '#1a1418', { lantern: true })),
  cena_taverna: () => scene(NIGHT, NIGHT_SEA, interior() + window_(80, 90, 140, 150) + books(820, 80, 160, 0) + lantern(330, 120) + lantern(690, 110) + table(250, 390, 220) + table(600, 400, 200) +
    `<rect x="720" y="300" width="300" height="110" fill="#4a2c1c"/><rect x="720" y="290" width="300" height="14" fill="#6a4028"/>` + [270, 330, 420, 640, 700].map((x, i) => figure(x, 470, 1.4, ['#2a1a14', '#3a2418', '#241820', '#1c2028', '#30221a'][i])).join('') + figure(930, 300, 1.5, '#5a3426') + figure(140, 480, 1.4, '#3a3a40', { hood: true })),
  cena_casa: () => scene(NIGHT, NIGHT_SEA, interior() + window_(640, 80, 170, 190) + `<rect x="120" y="300" width="260" height="20" fill="#5b3a26"/>` + Array.from({ length: 9 }, (_, i) => `<rect x="${140 + i * 25}" y="${270 + R(0, 15)}" width="8" height="${30 - R(0, 15)}" fill="#efe6c8"/><circle cx="${144 + i * 25}" cy="${266 + R(0, 10)}" r="3" fill="#ffcf70"/>`).join('') + `<circle cx="250" cy="280" r="130" fill="url(#glowLamp)" opacity="0.6"/>` + `<rect x="160" y="305" width="60" height="40" fill="#e9dfc6" transform="rotate(-8 190 325)"/>` + Array.from({ length: 6 }, (_, i) => `<circle cx="${660 + i * 25}" cy="${70}" r="6" fill="#f4e6d8"/>`).join('') + figure(560, 480, 1.25, '#2a3040')),
  cena_docas: () => scene(GREY, GREY_SEA, sea(300, '#3a4856', '#a8b4c0') + boat(330, 340, 1.6, '#3a2a22', true) + `<rect x="560" y="360" width="470" height="18" fill="#4a3628"/>` + Array.from({ length: 8 }, (_, i) => `<rect x="${580 + i * 60}" y="370" width="10" height="200" fill="#3a2a1e"/>`).join('') + `<rect x="760" y="320" width="60" height="40" fill="#6a4a30"/><rect x="830" y="330" width="40" height="30" fill="#5a3a26"/>` + figure(900, 360, 1.1, '#1d2026') + fog(310, 14, '#dde6ea', 0.5) + ghost(150, 330, 1.1, 0.35) + ghost(220, 340, 0.9, 0.3)),
  cena_passadico: () => scene(NIGHT, NIGHT_SEA, stars(80, 250) + moon(820, 90, 26) + sea(300, '#14243a', '#5a7090') + lighthouse(190, 290, 170, false) + ridge(292, 8, '#141a22') + Array.from({ length: 14 }, (_, i) => `<ellipse cx="${900 - i * 52}" cy="${540 - i * 17}" rx="${40 - i * 1.8}" ry="${11 - i * 0.4}" fill="#3a4450" stroke="#5a6470"/>`).join('') + fog(380, 12, '#c8d6e0', 0.35) + [figure(230, 300, 0.35, '#0a0d12', { lantern: true }), figure(260, 300, 0.35, '#0a0d12', { lantern: true })].join('')),
  cena_farol: () => scene(NIGHT, NIGHT_SEA, `<rect width="${W}" height="${H}" fill="#1a1d24"/>` + `<path d="M300 576 L380 0 L644 0 L724 576 Z" fill="#2c2f38"/>` + Array.from({ length: 10 }, (_, i) => `<path d="M${330 + i * 12} ${560 - i * 50} l300 0" stroke="#3c404a" stroke-width="10"/>`).join('') + `<rect x="440" y="300" width="140" height="276" fill="#0d0f14"/><rect x="440" y="300" width="70" height="276" fill="#3a3f48" transform="skewY(-8)"/>` + lantern(300, 300, 1.2) + lantern(760, 330, 1.2) + figure(300, 520, 1.5, '#3a2a1e') + figure(760, 530, 1.5, '#3a2a1e') + figure(640, 540, 1.6, '#2e2418') + `<rect x="180" y="470" width="90" height="60" fill="#5a3a24"/><rect x="170" y="460" width="110" height="14" fill="#6a4428"/>`),
  cena_farol_topo: () => scene(NIGHT, NIGHT_SEA, `<rect width="${W}" height="${H}" fill="#101826"/>` + Array.from({ length: 6 }, (_, i) => `<rect x="${i * 175 + 10}" y="40" width="160" height="330" fill="#1f2c40" stroke="#3a3f48" stroke-width="10"/>`).join('') + fog(220, 10, '#cfdbe4', 0.4) + `<rect y="370" width="${W}" height="206" fill="#2a2a30"/>` + `<path d="M412 380 L612 380 L580 300 L444 300 Z" fill="#8a6a3a" stroke="#c9a060" stroke-width="4"/><ellipse cx="512" cy="300" rx="70" ry="16" fill="#5a4020" stroke="#c9a060" stroke-width="4"/>` + `<ellipse cx="512" cy="200" rx="150" ry="110" fill="none" stroke="#9ab" stroke-width="6" opacity="0.6"/>`),
  cena_conselho: () => scene(DAWN, DAWN_SEA, interior() + window_(380, 70, 260, 200, '#b8c4cc', false) + table(250, 380, 520) + `<rect x="480" y="360" width="20" height="20" fill="#e9e1d1"/>` + figure(330, 380, 1.3, '#2a3a2a') + figure(700, 380, 1.3, '#2a2a2a') + figure(512, 360, 1.35, '#3a5a3a')),
  cena_encruzilhada: () => scene(GREY, GREY_SEA, sea(290, '#4b5866', '#9aa6b2') + ridge(300, 15, '#5a6a5a') + ridge(360, 20, '#4a5a48') + `<path d="M512 576 L470 420 L300 330 M470 420 L620 360 L860 330 M470 420 L480 330" stroke="#b8a888" stroke-width="16" fill="none" stroke-linecap="round"/>` + `<rect x="505" y="360" width="8" height="70" fill="#3a2a1e"/><path d="M513 370 l60 -8 l10 10 l-10 10 l-60 0 Z" fill="#6a4a30"/><path d="M505 395 l-60 -6 l-10 10 l10 10 l60 0 Z" fill="#6a4a30"/>` + lighthouse(110, 300, 90, false) + saltMounds(345).replace(/f2f0ea/g, 'e9e6dd')),
  cena_salinas: () => scene(GREY, GREY_SEA, `<rect y="260" width="${W}" height="316" fill="#c9d3d8"/>` + Array.from({ length: 6 }, (_, i) => `<rect x="${i * 180 - 20}" y="${430 + (i % 2) * 40}" width="160" height="50" fill="#b7c8d2" stroke="#8fa2ae" stroke-width="3"/>`).join('') + saltMounds(420) + `<rect x="720" y="250" width="240" height="140" fill="#6a5440"/><path d="M710 250 L840 190 L970 250 Z" fill="#4a3a2c"/><rect x="820" y="320" width="40" height="70" fill="#2a2018"/><path d="M820 340 l40 0 M820 360 l40 0" stroke="#999" stroke-width="3"/>` + `<path d="M280 300 L420 300 L400 260 L300 260 Z" fill="#e8e2d4"/>` + figure(350, 330, 1.2, '#5a5a66') + figure(560, 400, 1.1, '#e8e6e0') + figure(620, 400, 1.1, '#e8e6e0', { spear: true })),
  cena_armazem: () => scene(NIGHT, NIGHT_SEA, interior() + Array.from({ length: 30 }, (_, i) => `<rect x="${(i % 10) * 105 + R(-10, 10)}" y="${560 - Math.floor(i / 10) * 70 - 60 + R(-5, 5)}" width="90" height="60" rx="18" fill="#d9d2c0" stroke="#a89c80" stroke-width="3"/>`).join('') + `<rect x="430" y="150" width="160" height="220" fill="#2a1d14" stroke="#5a4a3a" stroke-width="8"/><rect x="500" y="250" width="22" height="28" fill="#9a8a5a"/>` + lantern(360, 260, 1) + figure(330, 400, 1.2, '#3a2a1e') + figure(400, 410, 1.2, '#3a2a1e')),
  cena_gruta_conchas: () => scene(DUSK, DUSK_SEA, `<rect width="${W}" height="${H}" fill="#2a2433"/>` + sea(380, '#3a3550', '#8a8fb0') + `<ellipse cx="512" cy="240" rx="300" ry="200" fill="#d98a5a" opacity="0.5" filter="url(#blur20)"/>` + caveArch('#1e1a24') + shells(260, 430, 576) + `<circle cx="380" cy="470" r="60" fill="url(#glowLamp)"/><path d="M360 500 l20 -40 l20 40 Z" fill="#ff9a40"/>` + figure(470, 500, 1.4, '#2a2030') + figure(560, 500, 1.5, '#3a2830', { spear: true }) + figure(300, 510, 1.2, '#2a2030')),
  cena_arquivo: () => scene(NIGHT, NIGHT_SEA, `<rect width="${W}" height="${H}" fill="#1c140f"/>` + books(40, 40, 260, 480) + books(724, 40, 260, 480) + books(340, 60, 140, 300) + books(544, 60, 140, 300) + table(330, 420, 360) + `<rect x="420" y="400" width="140" height="22" fill="#e9dfc6"/>` + lantern(512, 360, 1.3) + figure(620, 480, 1.3, '#2e3a5a', { hood: true })),
  cena_bruma: () => scene(NIGHT, NIGHT_SEA, sea(330, '#14243a', '#5a7090') + cliff(0, 1024, 340, '#1d2028', 10) + village(350, 10, true, '#a8a296', '#3a2a24') + fog(380, 20, '#dfeaee', 0.55) + Array.from({ length: 9 }, (_, i) => ghost(80 + i * 105 + R(-20, 20), 470 + R(-30, 40), R(0.9, 1.4), 0.6)).join('') + `<g transform="translate(512 420) scale(1.8)">${ghost(0, 0, 1, 0.8)}<path d="M-12 -62 l4 -12 l4 8 l4 -10 l4 10 l4 -8 l4 12" stroke="#1a1a2a" stroke-width="3" fill="none"/></g>`),
  cena_gruta_eco: () => scene(NIGHT, NIGHT_SEA, `<rect width="${W}" height="${H}" fill="#0c141c"/>` + `<ellipse cx="512" cy="330" rx="380" ry="230" fill="#1e3a44" opacity="0.7" filter="url(#blur20)"/>` + caveArch('#060a0e') + `<rect x="150" y="430" width="724" height="146" fill="#10303a" opacity="0.8"/>` + Array.from({ length: 12 }, (_, i) => `<path d="M${100 + i * 75} 0 l12 ${R(60, 160)} l12 ${-R(60, 160)}" fill="#0a1014"/>`).join('') + `<circle cx="512" cy="300" r="60" fill="url(#glowStone)" opacity="0.5"/>` + figure(420, 470, 1.1, '#0a0e12', { lantern: true }) + figure(470, 470, 1.1, '#0a0e12')),
  cena_porta_canto: () => scene(NIGHT, NIGHT_SEA, `<rect width="${W}" height="${H}" fill="#0a1218"/>` + nacreWall(280, 60, 464, 400) + stone(512, 260, 34, false) + `<rect x="280" y="60" width="464" height="400" rx="30" fill="#0a1218" opacity="0.35"/>` + `<rect y="460" width="${W}" height="116" fill="#0f2a33"/>` + figure(420, 540, 1.3, '#05080a') + figure(600, 540, 1.3, '#05080a')),
  cena_confronto: () => scene(NIGHT, NIGHT_SEA, `<rect width="${W}" height="${H}" fill="#0b1218"/>` + caveArch('#05080b') + `<rect y="440" width="${W}" height="136" fill="#10303a"/>` + stone(512, 330, 26, true) + figure(512, 480, 1.4, '#0a0e12') + figure(180, 470, 1.4, '#5a5a66', { lantern: true }) + figure(250, 480, 1.3, '#3a2a1e') + figure(840, 470, 1.4, '#2a2030', { spear: true }) + figure(900, 480, 1.3, '#2a2030')),
  cena_decisao: () => scene(NIGHT, NIGHT_SEA, stars(60, 200) + moon(860, 80, 22) + `<rect width="${W}" height="${H}" fill="#0b1426" opacity="0.4"/>` + fog(470, 18, '#dfe7ec', 0.6) + `<path d="M412 470 L612 470 L580 380 L444 380 Z" fill="#8a6a3a" stroke="#c9a060" stroke-width="4"/>` + stone(512, 340, 36, false) + Array.from({ length: 6 }, (_, i) => `<rect x="${i * 175 + 10}" y="40" width="160" height="300" fill="none" stroke="#3a3f48" stroke-width="10"/>`).join('') + figure(360, 520, 1.4, '#0a0e12') + figure(670, 520, 1.4, '#0a0e12')),
  fim_luz: () => scene(NIGHT, NIGHT_SEA, stars(60, 200) + sea(330, '#14243a', '#8aa0c0') + lighthouse(300, 330, 230, true) + ridge(332, 6, '#101820') + cliff(560, 1024, 360, '#1a1e26') + village(370, 7, true) + boat(780, 420, 0.8, '#2a2018') + ghost(120, 480, 0.8, 0.25)),
  fim_passagem: () => scene(['#1a2440', '#4a5a8a', '#c9b8e0'], NIGHT_SEA, sea(360, '#2a3a5a', '#c9d8ff') + lighthouse(220, 350, 170, false, { stripe: '#5a4a2a' }) + `<circle cx="220" cy="170" r="40" fill="url(#glowLamp)" opacity="0.6"/>` + Array.from({ length: 24 }, () => ghost(R(380, 1000), R(120, 360), R(0.5, 1), R(0.25, 0.6))).join('') + fog(380, 10, '#e9e4ff', 0.4) + figure(800, 520, 1.2, '#1a1a28') + figure(850, 520, 1.1, '#1a1a28')),
  fim_vendida: () => scene(GREY, GREY_SEA, sea(330, '#4b5866', '#9aa6b2') + lighthouse(250, 330, 160, false, { stripe: '#4a4a4a' }) + `<circle cx="250" cy="185" r="18" fill="#ffd36b" opacity="0.6"/>` + boat(700, 360, 1.4, '#e8e6e0') + `<rect x="680" y="320" width="40" height="24" fill="#3a3a3a"/><circle cx="700" cy="332" r="8" fill="#ffe08a"/>` + fog(400, 18, '#dde6ea', 0.6)),
  fim_pacto: () => scene(DAWN, DAWN_SEA, sea(330, '#6c7d90', '#e8eef5') + lighthouse(512, 340, 240, true, { stripe: '#3a6a7a' }) + ridge(342, 6, '#3a4250') + Array.from({ length: 10 }, () => ghost(R(650, 1000), R(80, 250), R(0.4, 0.8), 0.3)).join('') + figure(380, 520, 1.3, '#2a3a2a') + figure(440, 520, 1.3, '#3a2830', { spear: true }) + figure(600, 520, 1.3, '#2a2a3a') + figure(660, 520, 1.2, '#3a2830')),
  fim_bruma: () => scene(GREY, GREY_SEA, sea(330, '#3a4856', '#a8b4c0') + lighthouse(220, 330, 170, false) + cliff(500, 1024, 350, '#2d2a2e') + village(365, 7, false) + fog(300, 26, '#e6ecef', 0.75) + fog(420, 20, '#e6ecef', 0.8)),
};

// ---------- retratos ----------
function portrait(o) {
  const S = 384, cx = 192;
  const skin = o.skin, hair = o.hair, cloth = o.cloth;
  let hairBack = '', hairFront = '', extra = '';
  switch (o.style) {
    case 'long': hairBack = `<path d="M118 170 Q112 300 140 330 L244 330 Q272 300 266 170 Z" fill="${hair}"/>`; hairFront = `<path d="M128 165 Q140 100 192 98 Q248 100 258 168 Q230 130 192 132 Q150 132 128 165 Z" fill="${hair}"/>`; break;
    case 'short': hairFront = `<path d="M132 168 Q134 100 192 96 Q252 100 254 168 Q244 132 192 126 Q142 130 132 168 Z" fill="${hair}"/>`; break;
    case 'braid': hairFront = `<path d="M130 166 Q138 100 192 98 Q248 100 256 166 Q236 128 192 128 Q148 128 130 166 Z" fill="${hair}"/>`; hairBack = `<path d="M250 170 Q290 230 262 320" stroke="${hair}" stroke-width="22" fill="none" stroke-linecap="round"/>`; break;
    case 'bun': hairFront = `<path d="M132 168 Q136 104 192 100 Q248 104 252 168 Q236 130 192 128 Q148 130 132 168 Z" fill="${hair}"/><circle cx="192" cy="92" r="26" fill="${hair}"/>`; break;
    case 'curly': hairFront = Array.from({ length: 16 }, (_, i) => { const a = Math.PI * (1 + i / 15); return `<circle cx="${192 + Math.cos(a) * 66}" cy="${165 + Math.sin(a) * 70}" r="22" fill="${hair}"/>`; }).join(''); break;
    case 'bald': break;
    case 'hood': hairBack = `<path d="M108 330 Q100 150 192 84 Q284 150 276 330 Z" fill="${cloth}"/>`; break;
    case 'veil': hairBack = `<path d="M112 330 Q104 140 192 90 Q280 140 272 330 Z" fill="#3a6a9a"/>`; hairFront = `<path d="M126 160 Q140 100 192 96 Q244 100 258 160 Q230 118 192 118 Q154 118 126 160 Z" fill="#4a7aaa"/>`; break;
    case 'locks': hairBack = Array.from({ length: 9 }, (_, i) => `<path d="M${140 + i * 13} 150 Q${130 + i * 15} 260 ${135 + i * 14} 320" stroke="${hair}" stroke-width="10" fill="none" stroke-linecap="round"/>`).join(''); hairFront = `<path d="M130 166 Q138 100 192 98 Q248 100 256 166 Q236 126 192 126 Q148 126 130 166 Z" fill="${hair}"/>`; break;
  }
  if (o.beard) extra += `<path d="M150 210 Q192 290 234 210 Q226 250 192 258 Q158 250 150 210 Z" fill="${o.beard}"/>`;
  if (o.glasses) extra += `<circle cx="170" cy="178" r="15" fill="none" stroke="#2a2a2a" stroke-width="4"/><circle cx="214" cy="178" r="15" fill="none" stroke="#2a2a2a" stroke-width="4"/><line x1="185" y1="178" x2="199" y2="178" stroke="#2a2a2a" stroke-width="4"/>`;
  if (o.scar) extra += `<path d="M200 214 l18 26" stroke="#a05a5a" stroke-width="4"/>`;
  if (o.scarf) extra += `<path d="M130 120 Q192 80 254 120 L250 140 Q192 108 134 140 Z" fill="${o.scarf}"/>`;
  if (o.crown) extra += `<path d="M140 110 l10 -30 l12 22 l14 -34 l16 30 l16 -30 l14 34 l12 -22 l10 30 Z" fill="#20202a"/>`;
  if (o.tattoo) extra += `<path d="M120 300 q12 -10 24 0 t24 0" stroke="#1d4a5a" stroke-width="4" fill="none"/>`;
  if (o.shells) extra += Array.from({ length: 5 }, (_, i) => `<circle cx="${150 + i * 21}" cy="${300}" r="6" fill="#f4e6d8"/>`).join('');
  const ghostly = o.ghost ? 'opacity="0.85"' : '';
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${S}" height="${S}" viewBox="0 0 ${S} ${S}">${defs(`<radialGradient id="bg"><stop offset="0" stop-color="${o.bg1}"/><stop offset="1" stop-color="${o.bg2}"/></radialGradient>`)}
  <g filter="url(#grain)"><rect width="${S}" height="${S}" fill="url(#bg)"/><g ${ghostly}>${hairBack}
  <path d="M70 ${S} Q80 300 192 280 Q304 300 314 ${S} Z" fill="${cloth}"/>
  <rect x="172" y="230" width="40" height="60" fill="${skin}"/>
  <ellipse cx="192" cy="180" rx="60" ry="72" fill="${skin}"/>
  <ellipse cx="170" cy="178" rx="6" ry="${o.closed ? 1.5 : 5}" fill="#1a1a1a"/><ellipse cx="214" cy="178" rx="6" ry="${o.closed ? 1.5 : 5}" fill="#1a1a1a"/>
  <path d="M158 160 l22 -4 M204 156 l22 4" stroke="${o.brow || hair}" stroke-width="5" stroke-linecap="round"/>
  <path d="M192 186 l-6 22 l10 0" stroke="#00000055" stroke-width="3" fill="none"/>
  <path d="M176 226 Q192 ${o.smile ? 238 : 230} 208 226" stroke="#6a3030" stroke-width="4" fill="none" stroke-linecap="round"/>
  ${hairFront}${extra}</g></g></svg>`;
}

const P = (o) => Object.assign({ bg1: '#3a4a6a', bg2: '#141a26', skin: '#e0b48a', hair: '#3a2418', cloth: '#4a5a6a', style: 'short' }, o);
const portraits = {
  retrato_01: P({ skin: '#c98e62', hair: '#2a1a12', cloth: '#7a2e2e', style: 'long', scarf: '#b03030', bg1: '#6a4a3a' }),
  retrato_02: P({ skin: '#f0c8a0', hair: '#5a4030', cloth: '#3a4a3a', style: 'short', glasses: true, bg1: '#4a5a4a' }),
  retrato_03: P({ skin: '#d8a070', hair: '#8a5a2a', cloth: '#5a6a7a', style: 'braid', bg1: '#5a6a7a', smile: true }),
  retrato_04: P({ skin: '#b07850', hair: '#1a1a1a', cloth: '#2a3028', style: 'hood', bg1: '#2a3a2a' }),
  retrato_05: P({ skin: '#8a5a3a', hair: '#1a1a1a', cloth: '#e8e2d0', style: 'veil', bg1: '#3a5a7a', closed: true }),
  retrato_06: P({ skin: '#e0b090', hair: '#d8d8d8', cloth: '#2a3a5a', style: 'bald', beard: '#d0d0d0', bg1: '#2a3a5a' }),
  retrato_07: P({ skin: '#7a4a2a', hair: '#1a1210', cloth: '#a06a2a', style: 'curly', bg1: '#7a5a2a', smile: true }),
  retrato_08: P({ skin: '#e8c0a0', hair: '#9a9a9a', cloth: '#4a3a2a', style: 'short', scar: true, bg1: '#5a4a3a' }),
  npc_benedita: P({ skin: '#d8a880', hair: '#6a5a4a', cloth: '#3a6a4a', style: 'bun', scarf: '#2e5a3e', bg1: '#4a6a5a' }),
  npc_joca: P({ skin: '#f0b890', hair: '#b0603a', cloth: '#6a4a3a', style: 'bald', beard: '#b0603a', bg1: '#7a5a3a', smile: true }),
  npc_rosa: P({ skin: '#e0b898', hair: '#a0a0a0', cloth: '#5a5a62', style: 'short', scar: true, bg1: '#4a4a52' }),
  npc_tome: P({ skin: '#d8a078', hair: '#4a3020', cloth: '#7a6a3a', style: 'curly', bg1: '#6a6a3a' }),
  npc_nilo: P({ skin: '#c08860', hair: '#2a1a12', cloth: '#4a5a6a', style: 'short', bg1: '#4a5a6a' }),
  npc_quina: P({ skin: '#ecd0b8', hair: '#2a2a2a', cloth: '#8a8a92', style: 'short', bg1: '#6a6a72', brow: '#111' }),
  npc_salua: P({ skin: '#7a5034', hair: '#ececec', cloth: '#2a4a5a', style: 'locks', shells: true, bg1: '#2a5a6a', closed: true }),
  npc_taren: P({ skin: '#8a5a38', hair: '#121212', cloth: '#1d3a4a', style: 'locks', tattoo: true, bg1: '#1d4a5a' }),
  npc_anselmo: P({ skin: '#f0d0b0', hair: '#dddddd', cloth: '#2e4a7a', style: 'hood', glasses: true, bg1: '#2e3a5a' }),
  npc_ilda: P({ skin: '#e8c0a0', hair: '#f0f0f0', cloth: '#3a3a5a', style: 'bun', bg1: '#5a5a7a', smile: true }),
  inimigo_estivador: P({ skin: '#c89070', hair: '#3a2a1a', cloth: '#6a5a4a', style: 'bald', beard: '#3a2a1a', bg1: '#5a3a2a' }),
  inimigo_mercenario: P({ skin: '#d0a080', hair: '#3a2a1a', cloth: '#6a5434', style: 'short', scar: true, bg1: '#4a3a24' }),
  inimigo_besteiro: P({ skin: '#b88060', hair: '#2a2a2a', cloth: '#6a5434', style: 'hood', bg1: '#4a3a24' }),
  inimigo_guarda: P({ skin: '#e0b898', hair: '#5a4030', cloth: '#e8e6e0', style: 'short', bg1: '#8a8a92' }),
  inimigo_afogado: P({ skin: '#bcd8dc', hair: '#2a5a4a', cloth: '#5a7a80', style: 'locks', bg1: '#1a3a44', ghost: true, closed: true }),
  inimigo_capitao: P({ skin: '#a8c8d0', hair: '#1a3a3a', cloth: '#2a3a4a', style: 'short', crown: true, beard: '#2a4a4a', bg1: '#0a2a34', ghost: true }),
  inimigo_recife: P({ skin: '#8a5a38', hair: '#121212', cloth: '#1d3a4a', style: 'curly', tattoo: true, bg1: '#1d4a5a' }),
};

// ---------- mapa (pergaminho; os locais são desenhados pelo app conforme descobertos) ----------
function mapBase() {
  const S = 1024;
  let coast = 'M0 0 L0 1024 ';
  const pts = [[0, 1024], [120, 1000], [260, 930], [330, 900], [400, 920], [460, 870], [500, 760], [560, 700], [620, 640], [560, 560], [520, 480], [470, 420], [430, 380], [400, 320], [430, 250], [520, 200], [580, 140], [620, 60], [640, 0]];
  let land = `M${S} 0 L640 0 ` + pts.slice().reverse().map(p => `L${p[0]} ${p[1]}`).join(' ') + ` L0 1024 L${S} 1024 Z`;
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${S}" height="${S}" viewBox="0 0 ${S} ${S}">${defs(`<radialGradient id="parch"><stop offset="0" stop-color="#efe2c2"/><stop offset="1" stop-color="#cdb98c"/></radialGradient>`)}
  <rect width="${S}" height="${S}" fill="#a9c0c6"/>
  ${Array.from({ length: 60 }, () => { const x = R(0, 500), y = R(0, 1024); return `<path d="M${x} ${y} q10 -5 20 0 t20 0" stroke="#7d98a2" stroke-width="2" fill="none"/>`; }).join('')}
  <path d="${land}" fill="url(#parch)" stroke="#6a5434" stroke-width="5"/>
  <ellipse cx="210" cy="300" rx="55" ry="40" fill="url(#parch)" stroke="#6a5434" stroke-width="4"/>
  ${Array.from({ length: 40 }, () => { const x = R(640, 1000), y = R(80, 1000); return `<path d="M${x} ${y} l8 -14 l8 14" stroke="#8a7450" stroke-width="2" fill="none"/>`; }).join('')}
  <g transform="translate(900 110)"><circle r="46" fill="none" stroke="#6a5434" stroke-width="3"/><path d="M0 -42 L8 0 L0 42 L-8 0 Z" fill="#6a5434"/><text y="-52" text-anchor="middle" font-family="serif" font-size="22" fill="#6a5434">N</text></g>
  <text x="120" y="620" font-family="serif" font-style="italic" font-size="34" fill="#4a6470" transform="rotate(-70 120 620)">Mar Cinzento</text>
  <rect width="${S}" height="${S}" fill="none" stroke="#4a3a24" stroke-width="18"/>
  <rect width="${S}" height="${S}" filter="url(#grain)" fill="#000" opacity="0.04"/></svg>`;
}

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage();
  async function render(name, svg, w, h, q = 82) {
    if (/^retrato_t?0[1-8]$/.test(name) && fs.existsSync(path.join(OUT, name + ".jpg"))) return;
    if (fs.existsSync(path.join(__dirname, "../../arte/brisaleira", name + ".png"))) return;
    await page.setViewportSize({ width: w, height: h });
    await page.setContent(`<html><body style="margin:0">${svg}</body></html>`);
    await page.screenshot({ path: path.join(OUT, name + '.jpg'), type: 'jpeg', quality: q, clip: { x: 0, y: 0, width: w, height: h } });
  }
  for (const [n, f] of Object.entries(scenes)) { seed = n.length * 101 + 7; await render(n, f(), W, H); }
  for (const [n, o] of Object.entries(portraits)) { seed = 11; await render(n, portrait(o), 384, 384, 85); }
  seed = 99; await render('mapa_base', mapBase(), 1024, 1024, 85);
  await browser.close();
  console.log('Arte gerada em', OUT, ':', fs.readdirSync(OUT).length, 'arquivos');
})();
