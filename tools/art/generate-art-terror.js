// Arte original da aventura de terror "O Que Sonha Sob o Sal" (litoral brasileiro, 1926):
// cenas, criaturas, retratos e mapa em SVG procedural, renderizados para JPEG com o Chromium do Playwright.
// Estética: fotografia velha e úmida — paleta dessaturada verde-acinzentada, grão de filme, riscos, vinheta pesada,
// lâmpadas amareladas e uma luz verde que vem de baixo. A entidade quase nunca aparece inteira.
// Uso: node tools/art/generate-art-terror.js app/src/main/assets/img [nome1,nome2,...]
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

const OUT = process.argv[2] || 'app/src/main/assets/img';
const { protegida } = require('./protegidas');
fs.mkdirSync(OUT, { recursive: true });

let seed = 13;
const rnd = () => { seed = (seed * 16807) % 2147483647; return (seed - 1) / 2147483646; };
const R = (a, b) => a + rnd() * (b - a);
const RI = (a, b) => Math.floor(R(a, b + 1));
const pick = (arr) => arr[Math.floor(rnd() * arr.length)];
const W = 1024, H = 576;

const grad = (id, stops, vertical = true) => `<linearGradient id="${id}" x1="0" y1="0" x2="${vertical ? 0 : 1}" y2="${vertical ? 1 : 0}">${stops.map((c, i) => `<stop offset="${i / (stops.length - 1)}" stop-color="${c}"/>`).join('')}</linearGradient>`;
const rgrad = (id, inner, outer, op = 0) => `<radialGradient id="${id}"><stop offset="0" stop-color="${inner}"/><stop offset="1" stop-color="${outer}" stop-opacity="${op}"/></radialGradient>`;
const defs = (extra = '', w = W, h = H) => `<defs>
  <filter id="blur2"><feGaussianBlur stdDeviation="2"/></filter>
  <filter id="blur6"><feGaussianBlur stdDeviation="6"/></filter>
  <filter id="blur14"><feGaussianBlur stdDeviation="14"/></filter>
  <filter id="blur30"><feGaussianBlur stdDeviation="30"/></filter>
  <filter id="grain" x="0" y="0" width="100%" height="100%"><feTurbulence type="fractalNoise" baseFrequency="0.95" numOctaves="2" seed="${RI(1, 99)}" result="n"/><feColorMatrix type="saturate" values="0"/><feComponentTransfer><feFuncA type="table" tableValues="0 0.16"/></feComponentTransfer><feBlend in="SourceGraphic" mode="multiply"/></filter>
  <filter id="noir" x="0" y="0" width="100%" height="100%"><feColorMatrix type="matrix" values="0.42 0.42 0.12 0 0.01  0.36 0.50 0.12 0 0.015  0.30 0.40 0.26 0 0.02  0 0 0 1 0"/><feComponentTransfer><feFuncR type="table" tableValues="0 0.04 0.2 0.5 0.82 1"/><feFuncG type="table" tableValues="0 0.04 0.2 0.5 0.82 1"/><feFuncB type="table" tableValues="0 0.04 0.2 0.5 0.82 1"/></feComponentTransfer></filter>
  <filter id="warp"><feTurbulence type="turbulence" baseFrequency="0.012 0.04" numOctaves="2" seed="7" result="t"/><feDisplacementMap in="SourceGraphic" in2="t" scale="18"/></filter>
  <filter id="ripple"><feTurbulence type="turbulence" baseFrequency="0.004 0.06" numOctaves="1" seed="3" result="t"/><feDisplacementMap in="SourceGraphic" in2="t" scale="26"/></filter>
  <filter id="noirSoft" x="0" y="0" width="100%" height="100%"><feColorMatrix type="matrix" values="0.42 0.42 0.12 0 0.03  0.36 0.50 0.12 0 0.035  0.30 0.40 0.26 0 0.03  0 0 0 1 0"/><feComponentTransfer><feFuncR type="table" tableValues="0.04 0.16 0.36 0.6 0.84 1"/><feFuncG type="table" tableValues="0.04 0.16 0.36 0.6 0.84 1"/><feFuncB type="table" tableValues="0.04 0.16 0.36 0.6 0.84 1"/></feComponentTransfer></filter>
  <radialGradient id="vignette" cx="0.5" cy="0.5" r="0.75"><stop offset="0.45" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity="0.88"/></radialGradient>
  ${rgrad('glowLamp', '#ffe3a0', '#d8a040')}${rgrad('glowSick', '#b8ffcf', '#2aff8a')}${rgrad('glowDeep', '#7affc0', '#0a6a4a')}${rgrad('glowMoon', '#f0f4f0', '#c8d8d0')}${rgrad('glowRed', '#ff6a4a', '#8a0a0a')}${rgrad('glowCandle', '#fff0c0', '#ff9a3a')}
  ${extra}</defs>`;

// ---------- pós-processamento comum: grão, riscos de filme, poeira e vinheta ----------
function filmDamage(w = W, h = H, n = 7) {
  let s = '';
  for (let i = 0; i < n; i++) { const x = R(0, w); s += `<line x1="${x}" y1="0" x2="${x + R(-6, 6)}" y2="${h}" stroke="${pick(['#fff', '#000'])}" stroke-width="${R(0.4, 1.4)}" opacity="${R(0.05, 0.18)}"/>`; }
  for (let i = 0; i < 40; i++) s += `<circle cx="${R(0, w)}" cy="${R(0, h)}" r="${R(0.4, 2)}" fill="${pick(['#fff', '#000'])}" opacity="${R(0.08, 0.3)}"/>`;
  for (let i = 0; i < 3; i++) { const x = R(0, w), y = R(0, h); s += `<path d="M${x} ${y} q${R(-30, 30)} ${R(10, 40)} ${R(-20, 20)} ${R(40, 90)}" stroke="#fff" stroke-width="0.8" fill="none" opacity="0.12"/>`; }
  return s;
}
function scene(sky, body, o = {}) {
  const tint = o.tint || '#1d3a34';
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${W}" height="${H}" viewBox="0 0 ${W} ${H}">${defs(grad('sky', sky) + grad('wallG', o.wall || ['#4a4a40', '#26261f']))}
  <g filter="url(#grain)"><g filter="${o.color ? '' : 'url(#noir)'}"><rect width="${W}" height="${H}" fill="url(#sky)"/>${body}</g>
  <rect width="${W}" height="${H}" fill="${tint}" opacity="${o.tintOp ?? 0.22}" style="mix-blend-mode:color"/>${o.after || ''}
  <rect width="${W}" height="${H}" fill="url(#vignette)"/>${filmDamage()}</g></svg>`;
}

// ---------- elementos ----------
const SK = {
  NIGHT: ['#05090b', '#0e1a1c', '#1f3030'], FOG: ['#1a2422', '#3a4642', '#5c6660'], DUSK: ['#1a1a22', '#3a3438', '#7a6a5a'],
  GREEN: ['#020806', '#06201a', '#0c3a2e'], INSIDE: ['#0c0c0a', '#1a1a16', '#2a2a22'], DAWN: ['#2a3034', '#6a7070', '#b0aa98'], STORM: ['#0a0c10', '#1a1e22', '#2e3436'],
};
function stars(n, maxY, op = 0.6) { return Array.from({ length: n }, () => `<circle cx="${R(0, W)}" cy="${R(0, maxY)}" r="${R(0.4, 1.3)}" fill="#dfe" opacity="${R(0.15, op)}"/>`).join(''); }
function moon(x, y, r, op = 1) { return `<circle cx="${x}" cy="${y}" r="${r * 4}" fill="url(#glowMoon)" opacity="${0.35 * op}"/><circle cx="${x}" cy="${y}" r="${r}" fill="#dfe6df" opacity="${op}"/><circle cx="${x + r * 0.3}" cy="${y - r * 0.2}" r="${r * 0.25}" fill="#b8c4bc" opacity="${0.6 * op}"/>`; }
function fog(y, n, color = '#b8c8c0', op = 0.35, spread = 60) { let s = ''; for (let i = 0; i < n; i++) s += `<ellipse cx="${R(-150, W + 150)}" cy="${y + R(-spread, spread)}" rx="${R(160, 380)}" ry="${R(24, 70)}" fill="${color}" opacity="${R(op * 0.4, op)}" filter="url(#blur30)"/>`; return s; }
function sea(y, color = '#0c1a1a', lines = 40, lineColor = '#5a7a74') {
  let s = `<rect y="${y}" width="${W}" height="${H - y}" fill="${color}"/>`;
  for (let i = 0; i < lines; i++) { const yy = R(y + 4, H), x = R(0, W), w = R(10, 40) * (0.5 + (yy - y) / (H - y)); s += `<path d="M${x} ${yy} q${w / 2} -2 ${w} 0" stroke="${lineColor}" stroke-width="${1 + (yy - y) / 160}" fill="none" opacity="${R(0.2, 0.6)}"/>`; }
  return s;
}
function hills(y, amp, color, step = 50) { let d = `M0 ${H} L0 ${y}`; for (let x = 0; x <= W + step; x += step) d += ` L${x} ${y + R(-amp, amp)}`; return `<path d="${d} L${W} ${H} Z" fill="${color}"/>`; }
function palm(x, y, s, color = '#0a1210') {
  let p = `<path d="M${x} ${y} Q${x + 14 * s} ${y - 90 * s} ${x + 4 * s} ${y - 170 * s}" stroke="${color}" stroke-width="${7 * s}" fill="none"/>`;
  for (let i = 0; i < 7; i++) { const a = -Math.PI + i * Math.PI / 6 + R(-0.2, 0.2); const ex = x + 4 * s + Math.cos(a) * 80 * s, ey = y - 170 * s + Math.sin(a) * 30 * s + 40 * s; p += `<path d="M${x + 4 * s} ${y - 170 * s} Q${(x + 4 * s + ex) / 2} ${y - 200 * s} ${ex} ${ey}" stroke="${color}" stroke-width="${5 * s}" fill="none"/>`; }
  return p;
}
function house(x, y, w, h, o = {}) {
  const wall = o.wall || pick(['#c8c4b4', '#b8b4a4', '#a8aa98', '#c0b8a0']); const trim = o.trim || pick(['#3a5a6a', '#6a5a2a', '#4a6a5a']);
  let s = `<rect x="${x}" y="${y}" width="${w}" height="${h}" fill="${wall}"/><rect x="${x}" y="${y + h - 8}" width="${w}" height="8" fill="${trim}" opacity="0.8"/>`;
  s += `<path d="M${x - 8} ${y + 2} L${x + w / 2} ${y - h * 0.42} L${x + w + 8} ${y + 2} Z" fill="${o.roof || '#5a3a2a'}"/>`;
  const nWin = Math.max(1, Math.floor(w / 34));
  for (let i = 0; i < nWin; i++) {
    const wx = x + 8 + i * ((w - 16) / nWin) + 3, ww = Math.min(16, (w - 16) / nWin - 6);
    const lit = o.lit && rnd() > 0.55;
    s += `<rect x="${wx}" y="${y + h * 0.25}" width="${ww}" height="${h * 0.42}" fill="${lit ? '#e8c878' : '#141a18'}" stroke="${trim}" stroke-width="2"/>`;
    if (lit) s += `<circle cx="${wx + ww / 2}" cy="${y + h * 0.45}" r="${w * 0.4}" fill="url(#glowLamp)" opacity="0.25"/>`;
    if (o.face && lit && rnd() > 0.4) s += `<ellipse cx="${wx + ww / 2}" cy="${y + h * 0.4}" rx="${ww * 0.28}" ry="${ww * 0.38}" fill="#1a1a14"/>`;
  }
  if (o.stain) s += `<path d="M${x} ${y + h * 0.55} Q${x + w / 2} ${y + h * 0.48} ${x + w} ${y + h * 0.58} L${x + w} ${y + h} L${x} ${y + h} Z" fill="#1a2a26" opacity="0.45"/>`;
  return s;
}
function street(x0, y, n, o = {}) { let s = '', x = x0; for (let i = 0; i < n; i++) { const w = R(54, 92), h = R(44, 66); s += house(x, y - h, w, h, o); x += w + R(2, 10); } return s; }
// igreja colonial de duas torres (estilo barroco do litoral)
function church(x, y, s, o = {}) {
  const c = o.color || '#c8c2b0', d = o.dark || '#8a8678';
  let g = `<rect x="${x - 70 * s}" y="${y - 150 * s}" width="${140 * s}" height="${150 * s}" fill="${c}"/>`;
  g += `<path d="M${x - 70 * s} ${y - 150 * s} Q${x - 40 * s} ${y - 190 * s} ${x} ${y - 200 * s} Q${x + 40 * s} ${y - 190 * s} ${x + 70 * s} ${y - 150 * s} Z" fill="${c}" stroke="${d}" stroke-width="${3 * s}"/>`;
  g += `<line x1="${x}" y1="${y - 200 * s}" x2="${x}" y2="${y - 232 * s}" stroke="${d}" stroke-width="${4 * s}"/><line x1="${x - 10 * s}" y1="${y - 222 * s}" x2="${x + 10 * s}" y2="${y - 222 * s}" stroke="${d}" stroke-width="${4 * s}"/>`;
  for (const tx of [-110, 70]) {
    g += `<rect x="${x + tx * s}" y="${y - 230 * s}" width="${40 * s}" height="${230 * s}" fill="${c}"/><path d="M${x + (tx - 4) * s} ${y - 230 * s} Q${x + (tx + 20) * s} ${y - 290 * s} ${x + (tx + 44) * s} ${y - 230 * s} Z" fill="${o.domes || '#4a5a54'}"/>`;
    g += `<path d="M${x + (tx + 8) * s} ${y - 200 * s} L${x + (tx + 8) * s} ${y - 172 * s} Q${x + (tx + 20) * s} ${y - 186 * s} ${x + (tx + 32) * s} ${y - 172 * s} L${x + (tx + 32) * s} ${y - 200 * s} Z" fill="${o.bellLight ? '#b8ffcf' : '#141a18'}"/>`;
    if (o.bellLight) g += `<circle cx="${x + (tx + 20) * s}" cy="${y - 186 * s}" r="${40 * s}" fill="url(#glowSick)" opacity="0.5"/>`;
  }
  g += `<path d="M${x - 22 * s} ${y} L${x - 22 * s} ${y - 70 * s} Q${x} ${y - 96 * s} ${x + 22 * s} ${y - 70 * s} L${x + 22 * s} ${y} Z" fill="#141210"/>`;
  g += `<circle cx="${x}" cy="${y - 120 * s}" r="${14 * s}" fill="#141a18" stroke="${d}" stroke-width="${3 * s}"/>`;
  if (o.stain) g += `<path d="M${x - 110 * s} ${y - 60 * s} Q${x} ${y - 80 * s} ${x + 110 * s} ${y - 50 * s} L${x + 110 * s} ${y} L${x - 110 * s} ${y} Z" fill="#1a2a24" opacity="0.5"/>`;
  return g;
}
function asylum(x, y, s, o = {}) {
  const c = o.color || '#9a988a', d = '#4a4a42';
  let g = `<rect x="${x - 260 * s}" y="${y - 120 * s}" width="${520 * s}" height="${120 * s}" fill="${c}"/><rect x="${x - 70 * s}" y="${y - 190 * s}" width="${140 * s}" height="${190 * s}" fill="${c}"/>`;
  g += `<path d="M${x - 80 * s} ${y - 190 * s} L${x} ${y - 236 * s} L${x + 80 * s} ${y - 190 * s} Z" fill="${d}"/><rect x="${x - 270 * s}" y="${y - 128 * s}" width="${540 * s}" height="${10 * s}" fill="${d}"/>`;
  g += `<rect x="${x - 10 * s}" y="${y - 262 * s}" width="${20 * s}" height="${30 * s}" fill="${d}"/><circle cx="${x}" cy="${y - 160 * s}" r="${16 * s}" fill="#e8e0c0"/><path d="M${x} ${y - 160 * s} l0 -11 M${x} ${y - 160 * s} l7 4" stroke="#222" stroke-width="${2 * s}"/>`;
  for (let row = 0; row < 2; row++) for (let i = 0; i < 14; i++) {
    const wx = x - 245 * s + i * 36 * s; if (Math.abs(wx - x) < 75 * s) continue;
    const lit = o.lit && rnd() > 0.7; const wy = y - (100 - row * 52) * s;
    g += `<rect x="${wx}" y="${wy}" width="${18 * s}" height="${30 * s}" fill="${lit ? '#d8c878' : '#121614'}"/>` + [0.25, 0.5, 0.75].map(f => `<line x1="${wx + 18 * s * f}" y1="${wy}" x2="${wx + 18 * s * f}" y2="${wy + 30 * s}" stroke="#2a2a26" stroke-width="${1.5 * s}"/>`).join('');
    if (lit) g += `<circle cx="${wx + 9 * s}" cy="${wy + 15 * s}" r="${30 * s}" fill="url(#glowLamp)" opacity="0.3"/>`;
    if (lit && o.faces && rnd() > 0.5) g += `<ellipse cx="${wx + 9 * s}" cy="${wy + 14 * s}" rx="${5 * s}" ry="${7 * s}" fill="#1a1a14"/>`;
  }
  g += `<path d="M${x - 24 * s} ${y} L${x - 24 * s} ${y - 54 * s} Q${x} ${y - 74 * s} ${x + 24 * s} ${y - 54 * s} L${x + 24 * s} ${y} Z" fill="#0e100e"/>`;
  return g;
}
function boat(x, y, s, o = {}) {
  let b = `<path d="M${x - 60 * s} ${y - 14 * s} Q${x} ${y + 14 * s} ${x + 70 * s} ${y - 18 * s} L${x + 56 * s} ${y + 4 * s} Q${x} ${y + 20 * s} ${x - 50 * s} ${y + 4 * s} Z" fill="${o.color || '#2a2420'}"/>`;
  if (o.mast) b += `<line x1="${x}" y1="${y - 10 * s}" x2="${x + 4 * s}" y2="${y - 110 * s}" stroke="#1a1612" stroke-width="${3 * s}"/>`;
  if (o.lamp) b += `<circle cx="${x + 54 * s}" cy="${y - 26 * s}" r="${4 * s}" fill="#ffe3a0"/><circle cx="${x + 54 * s}" cy="${y - 26 * s}" r="${60 * s}" fill="url(#glowLamp)" opacity="0.4"/>`;
  return b;
}
function lamp(x, y, s = 1, color = 'glowLamp', op = 0.55) { return `<line x1="${x}" y1="0" x2="${x}" y2="${y - 8 * s}" stroke="#1a1a16" stroke-width="${2 * s}"/><circle cx="${x}" cy="${y}" r="${110 * s}" fill="url(#${color})" opacity="${op}"/><path d="M${x - 12 * s} ${y - 8 * s} L${x + 12 * s} ${y - 8 * s} L${x + 6 * s} ${y - 14 * s} L${x - 6 * s} ${y - 14 * s} Z" fill="#2a2a24"/><circle cx="${x}" cy="${y}" r="${6 * s}" fill="#fff4d0"/>`; }
function candle(x, y, s = 1) { return `<circle cx="${x}" cy="${y - 10 * s}" r="${40 * s}" fill="url(#glowCandle)" opacity="0.6"/><rect x="${x - 3 * s}" y="${y - 6 * s}" width="${6 * s}" height="${18 * s}" fill="#e8e0c8"/><ellipse cx="${x}" cy="${y - 10 * s}" rx="${3 * s}" ry="${6 * s}" fill="#ffe8a0"/>`; }

// silhuetas humanas: chapéu, sobretudo, freira, criança, médico, sonâmbulo de camisola, afogado
function person(x, y, s, kind = 'hat', color = '#0a0c0c', o = {}) {
  let g = '';
  const head = (hx, hy, r) => `<circle cx="${hx}" cy="${hy}" r="${r}" fill="${color}"/>`;
  switch (kind) {
    case 'hat':
      g = `<path d="M${x - 15 * s} ${y} L${x - 13 * s} ${y - 46 * s} Q${x} ${y - 54 * s} ${x + 13 * s} ${y - 46 * s} L${x + 15 * s} ${y} Z" fill="${color}"/>` + head(x, y - 58 * s, 8 * s) +
        `<ellipse cx="${x}" cy="${y - 63 * s}" rx="${14 * s}" ry="${3 * s}" fill="${color}"/><path d="M${x - 8 * s} ${y - 63 * s} L${x - 7 * s} ${y - 73 * s} L${x + 7 * s} ${y - 73 * s} L${x + 8 * s} ${y - 63 * s} Z" fill="${color}"/>`;
      if (o.light) g += `<circle cx="${x + 20 * s}" cy="${y - 34 * s}" r="${3 * s}" fill="#fff8d8"/><path d="M${x + 20 * s} ${y - 34 * s} L${x + 300 * s} ${y - 60 * s} L${x + 300 * s} ${y + 10 * s} Z" fill="#fff4c8" opacity="0.13"/>`;
      break;
    case 'coat':
      g = `<path d="M${x - 18 * s} ${y} L${x - 13 * s} ${y - 46 * s} Q${x} ${y - 54 * s} ${x + 13 * s} ${y - 46 * s} L${x + 18 * s} ${y} Z" fill="${color}"/>` + head(x, y - 58 * s, 8 * s) + `<path d="M${x - 9 * s} ${y - 62 * s} Q${x} ${y - 74 * s} ${x + 9 * s} ${y - 62 * s} Z" fill="${color}"/>`;
      break;
    case 'nun':
      g = `<path d="M${x - 17 * s} ${y} Q${x - 16 * s} ${y - 50 * s} ${x} ${y - 70 * s} Q${x + 16 * s} ${y - 50 * s} ${x + 17 * s} ${y} Z" fill="${o.white ? '#d8dcd4' : color}"/><ellipse cx="${x}" cy="${y - 56 * s}" rx="${5.5 * s}" ry="${7 * s}" fill="${o.white ? '#b8c0b8' : '#8a8a80'}"/>`;
      break;
    case 'child':
      g = `<path d="M${x - 10 * s} ${y} L${x - 8 * s} ${y - 30 * s} Q${x} ${y - 34 * s} ${x + 8 * s} ${y - 30 * s} L${x + 10 * s} ${y} Z" fill="${color}"/>` + head(x, y - 38 * s, 6.5 * s);
      break;
    case 'doctor':
      g = `<path d="M${x - 17 * s} ${y} L${x - 13 * s} ${y - 48 * s} Q${x} ${y - 55 * s} ${x + 13 * s} ${y - 48 * s} L${x + 17 * s} ${y} Z" fill="${o.coat || '#c8ccc4'}"/>` + head(x, y - 60 * s, 8 * s) + `<circle cx="${x - 3 * s}" cy="${y - 61 * s}" r="${2.4 * s}" fill="none" stroke="#ddd" stroke-width="${0.8 * s}"/><circle cx="${x + 3 * s}" cy="${y - 61 * s}" r="${2.4 * s}" fill="none" stroke="#ddd" stroke-width="${0.8 * s}"/>`;
      if (o.arms) g += `<path d="M${x - 13 * s} ${y - 44 * s} L${x - 34 * s} ${y - 76 * s} M${x + 13 * s} ${y - 44 * s} L${x + 34 * s} ${y - 76 * s}" stroke="${o.coat || '#c8ccc4'}" stroke-width="${6 * s}" stroke-linecap="round"/>`;
      break;
    case 'sleeper': {
      const gown = o.gown || '#c8ccc0';
      g = `<path d="M${x - 14 * s} ${y} Q${x - 12 * s} ${y - 30 * s} ${x - 11 * s} ${y - 44 * s} Q${x} ${y - 50 * s} ${x + 11 * s} ${y - 44 * s} Q${x + 12 * s} ${y - 30 * s} ${x + 14 * s} ${y} Z" fill="${gown}"/>` + `<circle cx="${x}" cy="${y - 55 * s}" r="${7.5 * s}" fill="${o.skin || '#a8a89a'}"/>` +
        `<path d="M${x - 10 * s} ${y - 42 * s} L${x - 6 * s} ${y - 40 * s} L${x + 26 * s} ${y - 46 * s} M${x + 10 * s} ${y - 42 * s} L${x + 30 * s} ${y - 40 * s}" stroke="${gown}" stroke-width="${5 * s}" stroke-linecap="round"/>` +
        `<circle cx="${x - 2.5 * s}" cy="${y - 56 * s}" r="${1.4 * s}" fill="#111"/><circle cx="${x + 2.5 * s}" cy="${y - 56 * s}" r="${1.4 * s}" fill="#111"/>`;
      if (o.candle) g += candle(x + 4 * s, y - 34 * s, 0.6 * s);
      break;
    }
    case 'drowned':
      g = `<path d="M${x - 15 * s} ${y} L${x - 13 * s} ${y - 44 * s} Q${x} ${y - 50 * s} ${x + 13 * s} ${y - 44 * s} L${x + 15 * s} ${y} Z" fill="#2a3a36"/><circle cx="${x}" cy="${y - 55 * s}" r="${8 * s}" fill="#5a6e68"/>` +
        `<path d="M${x - 8 * s} ${y - 58 * s} Q${x - 12 * s} ${y - 30 * s} ${x - 10 * s} ${y - 20 * s} M${x + 8 * s} ${y - 58 * s} Q${x + 12 * s} ${y - 30 * s} ${x + 10 * s} ${y - 22 * s}" stroke="#0e1614" stroke-width="${3 * s}" fill="none"/>` +
        `<circle cx="${x - 3 * s}" cy="${y - 56 * s}" r="${1.8 * s}" fill="#e8f0e8"/><circle cx="${x + 3 * s}" cy="${y - 56 * s}" r="${1.8 * s}" fill="#e8f0e8"/>`;
      break;
  }
  return g;
}
function investigators(x, y, s, color = '#060808', light = true) {
  return person(x, y, s, 'hat', color, { light }) + person(x + 40 * s, y + 3, s, 'coat', color) + person(x + 78 * s, y - 2, s, 'hat', color) + person(x + 116 * s, y + 4, s, 'coat', color);
}
function hands(x0, y0, w, h, n, color = '#c8c4b0', op = 0.5) {
  let s = '';
  for (let i = 0; i < n; i++) {
    const x = x0 + R(0, w), y = y0 + R(0, h), sc = R(0.6, 1.3), rot = R(-30, 30) + 180;
    s += `<g transform="translate(${x} ${y}) rotate(${rot}) scale(${sc})" opacity="${R(op * 0.5, op)}"><path d="M-10 0 L-10 -14 M-5 0 L-5 -20 M0 0 L0 -22 M5 0 L5 -19 M10 2 L16 -8" stroke="${color}" stroke-width="4" stroke-linecap="round"/><rect x="-12" y="-2" width="24" height="18" rx="6" fill="${color}"/></g>`;
  }
  return s;
}
function facesInWater(x0, y0, w, h, n, op = 0.45) {
  let s = '';
  for (let i = 0; i < n; i++) { const x = x0 + R(0, w), y = y0 + R(0, h), r = R(10, 22); s += `<g opacity="${R(op * 0.4, op)}"><ellipse cx="${x}" cy="${y}" rx="${r}" ry="${r * 1.25}" fill="#9aaca4"/><path d="M${x - r * 0.45} ${y - r * 0.15} q${r * 0.2} ${r * 0.1} ${r * 0.35} 0 M${x + r * 0.1} ${y - r * 0.15} q${r * 0.2} ${r * 0.1} ${r * 0.35} 0" stroke="#1a2420" stroke-width="2" fill="none"/><path d="M${x - r * 0.25} ${y + r * 0.45} q${r * 0.25} ${r * 0.08} ${r * 0.5} 0" stroke="#1a2420" stroke-width="2" fill="none"/></g>`; }
  return s;
}
// letras que se mexem como enguias
function glyphs(x0, y0, w, h, n, color = '#9affc8', op = 0.7) {
  let s = '';
  for (let i = 0; i < n; i++) { const x = x0 + R(0, w), y = y0 + R(0, h), k = R(6, 14); s += `<path d="M${x} ${y} q${k} ${-k} ${k * 2} 0 t${k * 2} 0 q${-k * 0.5} ${k} ${-k * 1.5} ${k * 0.6}" stroke="${color}" stroke-width="${R(1.5, 3)}" fill="none" opacity="${R(op * 0.4, op)}"/>`; }
  return s;
}
function bed(x, y, s = 1, o = {}) {
  let b = `<rect x="${x}" y="${y}" width="${120 * s}" height="${14 * s}" fill="${o.sheet || '#b8bcb0'}"/><path d="M${x} ${y + 14 * s} L${x} ${y + 40 * s} M${x + 120 * s} ${y + 14 * s} L${x + 120 * s} ${y + 40 * s}" stroke="#2a2a26" stroke-width="${3 * s}"/>` +
    `<path d="M${x - 2 * s} ${y - 30 * s} L${x - 2 * s} ${y + 40 * s} M${x - 2 * s} ${y - 30 * s} Q${x + 10 * s} ${y - 40 * s} ${x + 22 * s} ${y - 30 * s} L${x + 22 * s} ${y}" stroke="#2a2a26" stroke-width="${3 * s}" fill="none"/>`;
  if (o.body) b += `<path d="M${x + 24 * s} ${y + 2 * s} Q${x + 70 * s} ${y - 14 * s} ${x + 116 * s} ${y + 2 * s} Z" fill="${o.sheet || '#c8ccc0'}"/><circle cx="${x + 18 * s}" cy="${y - 4 * s}" r="${8 * s}" fill="#9a9a8a"/>`;
  if (o.straps) b += [0.35, 0.6, 0.85].map(f => `<rect x="${x + 120 * s * f}" y="${y - 6 * s}" width="${5 * s}" height="${22 * s}" fill="#4a3a2a"/>`).join('');
  return b;
}
function tub(x, y, s = 1, o = {}) {
  let t = `<path d="M${x - 70 * s} ${y - 40 * s} L${x + 70 * s} ${y - 40 * s} Q${x + 74 * s} ${y + 10 * s} ${x + 50 * s} ${y + 14 * s} L${x - 50 * s} ${y + 14 * s} Q${x - 74 * s} ${y + 10 * s} ${x - 70 * s} ${y - 40 * s} Z" fill="#d8dad0"/><ellipse cx="${x}" cy="${y - 40 * s}" rx="${70 * s}" ry="${10 * s}" fill="${o.water || '#1a2a26'}"/>` +
    `<path d="M${x - 50 * s} ${y + 14 * s} l-6 ${12 * s} M${x + 50 * s} ${y + 14 * s} l6 ${12 * s}" stroke="#8a8a80" stroke-width="${5 * s}"/>`;
  if (o.lid) t += `<rect x="${x - 72 * s}" y="${y - 48 * s}" width="${144 * s}" height="${8 * s}" fill="#5a5048"/><circle cx="${x - 30 * s}" cy="${y - 56 * s}" r="${9 * s}" fill="#9a9a8a"/><path d="M${x - 72 * s} ${y - 48 * s} l${144 * s} 0" stroke="#3a3028" stroke-width="2"/>`;
  if (o.hand) t += `<path d="M${x + 40 * s} ${y - 42 * s} q${6 * s} ${-26 * s} ${18 * s} ${-30 * s} l${4 * s} ${-12 * s} M${x + 50 * s} ${y - 66 * s} l${-4 * s} ${-14 * s} M${x + 54 * s} ${y - 68 * s} l${2 * s} ${-14 * s}" stroke="#7a8a84" stroke-width="${4 * s}" stroke-linecap="round" fill="none"/>`;
  return t;
}
function tiles(y1, y2, color = '#c8ccc4', line = '#8a8e88') { let s = `<rect y="${y1}" width="${W}" height="${y2 - y1}" fill="${color}"/>`; for (let y = y1; y < y2; y += 22) s += `<line x1="0" y1="${y}" x2="${W}" y2="${y}" stroke="${line}" stroke-width="1"/>`; for (let x = 0; x < W; x += 22) s += `<line x1="${x}" y1="${y1}" x2="${x}" y2="${y2}" stroke="${line}" stroke-width="1"/>`; return s; }
function corridor(color = '#6a6a5e', floor = '#3a3a32', lampColor = 'glowLamp') {
  let s = `<rect width="${W}" height="${H}" fill="${color}"/><path d="M0 0 L380 200 L644 200 L${W} 0 Z" fill="#4a4a42"/><path d="M0 ${H} L380 376 L644 376 L${W} ${H} Z" fill="${floor}"/><rect x="380" y="200" width="264" height="176" fill="#0a0c0a"/>`;
  for (let i = 0; i < 4; i++) { const t = i / 4; const xl = 380 * t, xr = W - 380 * t; s += `<rect x="${xl + 20 * (1 - t)}" y="${80 + 120 * t}" width="${40 * (1 - t * 0.8)}" height="${280 - 180 * t}" fill="#1a1c18"/><rect x="${xr - 20 * (1 - t) - 40 * (1 - t * 0.8)}" y="${80 + 120 * t}" width="${40 * (1 - t * 0.8)}" height="${280 - 180 * t}" fill="#1a1c18"/>`; }
  for (let i = 0; i < 3; i++) { const t = 0.15 + i * 0.25; s += `<circle cx="512" cy="${30 + 170 * t}" r="${120 * (1 - t)}" fill="url(#${lampColor})" opacity="${0.5 - i * 0.1}"/><circle cx="512" cy="${30 + 170 * t}" r="${5 * (1 - t)}" fill="#fff4d0"/>`; }
  return s;
}
function bronzeDoor(x, y, w, h, open = 0.1, o = {}) {
  let d = `<rect x="${x - w / 2}" y="${y - h}" width="${w}" height="${h}" fill="#2a3a28"/><rect x="${x - w / 2}" y="${y - h}" width="${w}" height="${h}" fill="none" stroke="#5a6a3a" stroke-width="10"/>`;
  d += glyphs(x - w / 2 + 20, y - h + 20, w - 40, h - 40, o.glyphs || 60, '#8aa060', 0.55);
  const gap = w * open;
  d += `<rect x="${x - gap / 2}" y="${y - h + 6}" width="${gap}" height="${h - 6}" fill="#c8ffe0"/><rect x="${x - gap * 2}" y="${y - h}" width="${gap * 4}" height="${h}" fill="url(#glowSick)" opacity="0.5" filter="url(#blur14)"/>`;
  d += `<ellipse cx="${x}" cy="${y}" rx="${w * 0.9}" ry="${h * 0.12}" fill="url(#glowDeep)" opacity="0.6"/>`;
  if (o.eye) d += `<ellipse cx="${x}" cy="${y - h * 0.55}" rx="${gap * 0.42}" ry="${h * 0.08}" fill="#0a1a10"/><ellipse cx="${x}" cy="${y - h * 0.55}" rx="${gap * 0.12}" ry="${h * 0.07}" fill="#000"/>`;
  return d;
}
function waterLine(y, color = '#0e2420', op = 0.8) { return `<rect y="${y}" width="${W}" height="${H - y}" fill="${color}" opacity="${op}"/>` + Array.from({ length: 30 }, () => `<path d="M${R(0, W)} ${R(y + 2, H)} q14 -3 28 0" stroke="#6aa090" stroke-width="1.5" fill="none" opacity="${R(0.15, 0.45)}"/>`).join(''); }
function reflection(svgBody, yAxis, op = 0.25) { return `<g transform="translate(0 ${2 * yAxis}) scale(1 -1)" opacity="${op}" filter="url(#ripple)">${svgBody}</g>`; }
function bell(x, y, s, o = {}) { return `<path d="M${x - 40 * s} ${y} Q${x - 38 * s} ${y - 60 * s} ${x} ${y - 70 * s} Q${x + 38 * s} ${y - 60 * s} ${x + 40 * s} ${y} Q${x + 52 * s} ${y + 6 * s} ${x + 48 * s} ${y + 12 * s} L${x - 48 * s} ${y + 12 * s} Q${x - 52 * s} ${y + 6 * s} ${x - 40 * s} ${y} Z" fill="${o.color || '#4a6a4a'}" transform="rotate(${o.rot || 0} ${x} ${y})"/>`; }
function graves(y, n, o = {}) {
  let s = '';
  for (let i = 0; i < n; i++) {
    const x = R(20, W - 20), yy = y + R(-20, 60), sc = 0.6 + (yy - y) / 120;
    s += rnd() > 0.5 ? `<path d="M${x - 3 * sc} ${yy} L${x - 3 * sc} ${yy - 46 * sc} L${x - 14 * sc} ${yy - 46 * sc} L${x - 14 * sc} ${yy - 52 * sc} L${x - 3 * sc} ${yy - 52 * sc} L${x - 3 * sc} ${yy - 62 * sc} L${x + 3 * sc} ${yy - 62 * sc} L${x + 3 * sc} ${yy - 52 * sc} L${x + 14 * sc} ${yy - 52 * sc} L${x + 14 * sc} ${yy - 46 * sc} L${x + 3 * sc} ${yy - 46 * sc} L${x + 3 * sc} ${yy} Z" fill="#8a8a80" transform="rotate(${R(-12, 12)} ${x} ${yy})"/>`
      : `<path d="M${x - 14 * sc} ${yy} L${x - 14 * sc} ${yy - 30 * sc} Q${x} ${yy - 44 * sc} ${x + 14 * sc} ${yy - 30 * sc} L${x + 14 * sc} ${yy} Z" fill="#7a7a70" transform="rotate(${R(-10, 10)} ${x} ${yy})"/>`;
  }
  if (o.open) s += `<path d="M${o.open - 60} ${y + 60} L${o.open + 60} ${y + 60} L${o.open + 40} ${y + 100} L${o.open - 40} ${y + 100} Z" fill="#050806"/><path d="M${o.open - 40} ${y + 98} q40 -12 80 0" stroke="#4a8a7a" stroke-width="3" fill="none"/>`;
  return s;
}
function tentacleShadow(x, y, s, color = '#020504', op = 0.85) {
  let t = '';
  for (let i = 0; i < 7; i++) { const a = -Math.PI * (0.15 + i * 0.11); const len = R(180, 320) * s; const ex = x + Math.cos(a) * len, ey = y + Math.sin(a) * len * 0.6; t += `<path d="M${x + R(-40, 40) * s} ${y} Q${(x + ex) / 2 + R(-60, 60) * s} ${(y + ey) / 2 + R(-80, 20) * s} ${ex} ${ey}" stroke="${color}" stroke-width="${R(14, 30) * s}" stroke-linecap="round" fill="none" opacity="${op}"/>`; }
  return t;
}

// ---------- cenas ----------
const scenes = {
  cena_chegada: () => scene(SK.DUSK, hills(300, 16, '#2a3430') + `<rect x="80" y="300" width="${W - 80}" height="8" fill="#1a1a18"/>` + Array.from({ length: 22 }, (_, i) => `<rect x="${90 + i * 44}" y="306" width="30" height="5" fill="#2a2a24"/>`).join('') +
    `<rect x="620" y="210" width="300" height="96" fill="#7a7468"/><path d="M600 214 L770 170 L940 214 Z" fill="#3a3430"/><rect x="660" y="240" width="40" height="50" fill="#141614"/><rect x="760" y="230" width="80" height="22" fill="#d8d4c4"/><text x="800" y="246" text-anchor="middle" font-family="serif" font-size="13" fill="#1a1a16">S. ANNA DO BREU</text>` +
    lamp(560, 200, 0.7) + fog(330, 14, '#c8d4cc', 0.5) + sea(380, '#1a2624', 30, '#6a7c78') + street(60, 380, 6, { wall: '#7a7a6e', lit: false }) + palm(120, 400, 1.0) + palm(960, 420, 1.2) +
    investigators(380, 520, 1.6, '#050606') + `<rect x="300" y="500" width="40" height="26" fill="#2a2016"/><rect x="560" y="504" width="34" height="22" fill="#3a2a1a"/>` + fog(520, 6, '#b8c4bc', 0.3)),
  cena_pensao: () => scene(SK.INSIDE, `<rect width="${W}" height="${H}" fill="url(#wallG)"/>` + Array.from({ length: 24 }, (_, i) => `<line x1="${i * 46}" y1="0" x2="${i * 46}" y2="${H * 0.7}" stroke="#00000022" stroke-width="18"/>`).join('') + `<rect y="${H * 0.7}" width="${W}" height="${H * 0.3}" fill="#2a2016"/>` +
    lamp(512, 140, 1.1) + `<rect x="300" y="350" width="424" height="14" fill="#4a3020"/><rect x="320" y="364" width="10" height="70" fill="#3a2418"/><rect x="694" y="364" width="10" height="70" fill="#3a2418"/>` +
    [380, 470, 560, 650].map(x => `<ellipse cx="${x}" cy="346" rx="26" ry="7" fill="#c8c4b8"/><ellipse cx="${x}" cy="344" rx="18" ry="4" fill="#5a4a30"/>`).join('') +
    `<rect x="80" y="120" width="140" height="190" fill="#3a2a1a"/>` + Array.from({ length: 12 }, (_, i) => `<line x1="${96 + (i % 6) * 22}" y1="${150 + Math.floor(i / 6) * 70}" x2="${96 + (i % 6) * 22}" y2="${180 + Math.floor(i / 6) * 70}" stroke="#a89a6a" stroke-width="3"/><circle cx="${96 + (i % 6) * 22}" cy="${186 + Math.floor(i / 6) * 70}" r="4" fill="#c8b880"/>`).join('') +
    `<rect x="820" y="100" width="110" height="140" fill="#1a1814" stroke="#5a4a30" stroke-width="6"/><ellipse cx="875" cy="160" rx="22" ry="30" fill="#4a4a40"/>` +
    person(240, 470, 2.6, 'nun', '#1a1614') + `<ellipse cx="240" cy="324" rx="12" ry="15" fill="#7a6a5a"/>` + person(700, 480, 2.4, 'hat', '#0a0a08') + person(800, 486, 2.4, 'coat', '#0a0a08')),
  cena_largo: () => scene(SK.FOG, church(512, 330, 1.0, { stain: true }) + street(0, 360, 4, { lit: true, stain: true }) + street(700, 360, 4, { lit: true, stain: true }) +
    `<rect y="360" width="${W}" height="216" fill="#4a4a42"/>` + Array.from({ length: 80 }, () => `<ellipse cx="${R(0, W)}" cy="${R(370, 576)}" rx="${R(8, 16)}" ry="${R(3, 6)}" fill="#3a3a32"/>`).join('') +
    `<path d="M380 470 L512 430 L644 470 L644 476 L380 476 Z" fill="#6a6a5e"/><rect x="420" y="400" width="184" height="10" fill="#5a5a50"/>` + [430, 594].map(x => `<rect x="${x}" y="410" width="8" height="64" fill="#3a3a32"/>`).join('') +
    `<path d="M400 430 Q512 380 624 430" stroke="#5a5a50" stroke-width="10" fill="none"/>` + `<text x="512" y="456" text-anchor="middle" font-family="cursive" font-size="20" fill="#2a1a12" opacity="0.8">voltem</text>` +
    person(160, 520, 1.6, 'nun', '#0e0c0c') + person(840, 520, 1.5, 'sleeper', '#0e0c0c', { gown: '#8a8c84' }) + fog(400, 10, '#c0ccc4', 0.45) + investigators(560, 560, 1.3, '#050606')),
  cena_igreja: () => scene(SK.INSIDE, `<rect width="${W}" height="${H}" fill="#2a2620"/>` + Array.from({ length: 5 }, (_, i) => `<rect x="${60 + i * 220}" y="0" width="40" height="${H}" fill="#3a342a"/>`).join('') +
    `<path d="M330 380 L330 120 Q512 30 694 120 L694 380 Z" fill="#4a3a20"/><path d="M360 380 L360 140 Q512 60 664 140 L664 380 Z" fill="#6a5222"/>` + Array.from({ length: 16 }, (_, i) => `<path d="M${380 + (i % 8) * 36} ${150 + Math.floor(i / 8) * 90} q10 -20 20 0 q-10 20 -20 0" stroke="#b89a4a" stroke-width="3" fill="none"/>`).join('') +
    `<rect x="470" y="210" width="84" height="120" fill="#2a2a24"/><ellipse cx="512" cy="240" rx="14" ry="18" fill="#9a9a8a"/><path d="M490 330 L512 260 L534 330 Z" fill="#5a6a74"/>` +
    `<path d="M480 260 q-10 40 -4 70 M544 260 q10 40 4 70" stroke="#2a4a3a" stroke-width="5" fill="none"/>` + [400, 620].map(x => candle(x, 380, 1.4)).join('') +
    Array.from({ length: 5 }, (_, r) => `<rect x="${120}" y="${420 + r * 30}" width="300" height="12" fill="#2a1e14"/><rect x="${604}" y="${420 + r * 30}" width="300" height="12" fill="#2a1e14"/>`).join('') +
    `<rect y="400" width="${W}" height="176" fill="#1a2a26" opacity="0.35"/>` + person(512, 540, 2.0, 'coat', '#050606') + person(300, 470, 1.4, 'nun', '#0c0a0a')),
  cena_cemiterio: () => scene(SK.NIGHT, moon(800, 90, 22, 0.8) + stars(40, 200, 0.4) + hills(260, 30, '#141c1a') + sea(300, '#081010', 18, '#3a5a54') + hills(380, 20, '#1a221e') +
    graves(380, 36, { open: 420 }) + `<path d="M0 340 L${W} 340" stroke="#2a2a26" stroke-width="3"/>` + Array.from({ length: 30 }, (_, i) => `<line x1="${i * 36}" y1="326" x2="${i * 36}" y2="344" stroke="#2a2a26" stroke-width="2"/>`).join('') +
    `<path d="M140 420 Q150 300 120 200 M120 200 Q80 170 60 150 M120 200 Q160 160 190 150" stroke="#0a0e0c" stroke-width="10" fill="none"/>` + person(640, 520, 1.6, 'hat', '#050606', { light: true }) + person(700, 524, 1.5, 'coat', '#050606') + fog(470, 10, '#b0c8c0', 0.35)),
  cena_cais: () => scene(SK.FOG, sea(330, '#142220', 60, '#5a7470') + `<path d="M0 360 L500 360 L500 380 L0 380 Z" fill="#3a2e24"/>` + Array.from({ length: 12 }, (_, i) => `<rect x="${i * 44}" y="360" width="8" height="${120 + R(0, 40)}" fill="#2a2018"/>`).join('') +
    boat(300, 420, 1.6, { mast: true }) + boat(700, 470, 1.4, { color: '#3a2a20', lamp: true }) + boat(900, 380, 0.7, { mast: true }) +
    Array.from({ length: 9 }, (_, i) => person(560 + i * 50 + R(-10, 10), 440 + R(-10, 20), R(0.8, 1.0), 'sleeper', '#0e0c0c', { gown: '#8a8c84' }).replace(/<g/g, '<g')).join('') + `<rect x="540" y="430" width="480" height="146" fill="#142220" opacity="0.75"/>` +
    person(180, 360, 1.8, 'coat', '#0a0806') + `<circle cx="196" cy="254" r="3" fill="#ff9a4a"/>` + fog(320, 12, '#c0ccc4', 0.45)),
  cena_quarto_noite: () => scene(SK.INSIDE, `<rect width="${W}" height="${H}" fill="#22221c"/><rect y="420" width="${W}" height="156" fill="#1a140e"/>` + `<rect x="620" y="80" width="200" height="240" fill="#0e1a1c"/>` + moon(720, 150, 16, 0.7) + `<line x1="720" y1="80" x2="720" y2="320" stroke="#2a2418" stroke-width="8"/><line x1="620" y1="200" x2="820" y2="200" stroke="#2a2418" stroke-width="8"/>` +
    `<path d="M620 320 L560 576 L900 576 L820 320 Z" fill="#cfd8d0" opacity="0.08"/>` + bed(120, 400, 2.0, { body: true }) + `<rect x="880" y="160" width="110" height="300" fill="#2a1e14"/><rect x="880" y="160" width="55" height="300" fill="#1e140e" transform="skewY(-4)"/><path d="M934 300 l0 40" stroke="#ccc" stroke-width="2"/>` +
    `<rect x="936" y="160" width="6" height="300" fill="#000"/><ellipse cx="939" cy="250" rx="2.5" ry="4" fill="#e8f0e0"/>` + `<rect x="420" y="160" width="10" height="260" fill="#3a2e20"/>` + `<path d="M0 380 L${W} 380" stroke="#000" stroke-width="2" opacity="0.3"/>` +
    `<path d="M520 500 q20 -10 40 0 q20 10 40 0" stroke="#4a6a64" stroke-width="3" fill="none" opacity="0.6"/>` + `<ellipse cx="560" cy="520" rx="70" ry="10" fill="#0e1e1a" opacity="0.7"/>`),
  cena_quarto_fundos: () => scene(SK.INSIDE, `<rect width="${W}" height="${H}" fill="#1e1e18"/>` + Array.from({ length: 30 }, () => `<path d="M${R(0, W)} 0 q${R(-10, 10)} ${R(60, 200)} ${R(-6, 6)} ${R(150, 400)}" stroke="#2a3a34" stroke-width="${R(2, 8)}" fill="none" opacity="0.5"/>`).join('') +
    `<rect y="440" width="${W}" height="136" fill="#121a18"/>` + waterLine(470, '#0e2420', 0.8) + bed(600, 380, 2.2, { sheet: '#6a7068' }) + lamp(300, 130, 0.8, 'glowLamp', 0.35) +
    `<g transform="translate(330 470)">${person(0, 0, 3.6, 'drowned')}</g>` + `<path d="M320 470 q10 30 -4 60 M350 470 q4 30 10 60" stroke="#6aa090" stroke-width="2" fill="none" opacity="0.5"/>` + Array.from({ length: 10 }, () => `<circle cx="${R(280, 380)}" cy="${R(320, 470)}" r="${R(1, 3)}" fill="#8ac0b0" opacity="0.6"/>`).join('')),
  cena_sonho: () => scene(SK.GREEN, `<rect width="${W}" height="${H}" fill="#03100c"/>` + Array.from({ length: 30 }, () => `<line x1="${R(0, W)}" y1="0" x2="${R(0, W)}" y2="${H}" stroke="#3aff9a" stroke-width="${R(1, 3)}" opacity="${R(0.02, 0.08)}"/>`).join('') +
    `<g filter="url(#warp)">${street(0, 470, 12, { wall: '#3a5a50', roof: '#1a2a24', lit: false })}${church(780, 470, 0.9, { color: '#3a5a50', domes: '#1a2a24', bellLight: true })}</g>` +
    Array.from({ length: 40 }, () => `<circle cx="${R(0, W)}" cy="${R(0, H)}" r="${R(1, 4)}" fill="#9affd0" opacity="${R(0.1, 0.5)}"/>`).join('') + bronzeDoor(512, 380, 120, 220, 0.12) + facesInWater(0, 60, W, 160, 14, 0.25) +
    person(380, 540, 1.6, 'hat', '#000') + person(640, 540, 1.6, 'coat', '#000') + `<rect width="${W}" height="${H}" fill="#0a3a2a" opacity="0.2"/>`, { tint: '#0a4a32', tintOp: 0.35 }),
  cena_madrugada: () => scene(SK.NIGHT, stars(30, 160, 0.3) + church(512, 320, 0.9, { bellLight: true }) + street(0, 340, 5, { lit: false }) + street(680, 340, 5, { lit: false }) + `<rect y="340" width="${W}" height="236" fill="#2a2e2a"/>` +
    Array.from({ length: 26 }, (_, i) => { const t = i / 26; const x = 120 + t * 780 + R(-30, 30), y = 400 + Math.sin(t * 6) * 20 + R(0, 120); return person(x, y, R(0.9, 1.4), 'sleeper', '#0a0a08', { candle: rnd() > 0.5, gown: '#9a9c94' }); }).join('') +
    fog(420, 10, '#b8c8c0', 0.3) + `<rect x="40" y="200" width="90" height="120" fill="#0e1210"/><rect x="50" y="210" width="70" height="100" fill="#d8c878" opacity="0.6"/>` + person(85, 312, 1.5, 'hat', '#050505')),
  cena_praia: () => scene(SK.DAWN, `<rect y="250" width="${W}" height="80" fill="#6a706a"/>` + sea(300, '#2a3634', 50, '#8a9a94') + `<rect x="400" y="240" width="260" height="40" fill="#3a3e3a"/>` + asylum(530, 268, 0.35, { color: '#4a4c46' }) +
    Array.from({ length: 22 }, () => { const x = R(30, 1000), y = R(360, 460); return `<g>${person(x, y, R(0.9, 1.3), 'sleeper', '#0a0a08', { gown: '#a8aaa2' })}<rect x="${x - 30}" y="${y - R(20, 40)}" width="60" height="60" fill="#2a3634" opacity="0.85"/></g>`; }).join('') +
    `<path d="M0 480 Q512 440 ${W} 500 L${W} ${H} L0 ${H} Z" fill="#8a8470"/>` + investigators(420, 560, 1.4, '#0a0a08', false) + fog(300, 10, '#d0d8d0', 0.4)),
  cena_sonambulos: () => scene(SK.NIGHT, street(0, 380, 12, { lit: false, stain: true }) + `<rect y="380" width="${W}" height="196" fill="#24261f"/>` + lamp(780, 220, 0.8) +
    Array.from({ length: 9 }, (_, i) => person(140 + i * 90 + R(-20, 20), 470 + R(-20, 60), R(1.3, 1.9), 'sleeper', '#0a0a08', { gown: '#a8aca0' })).join('') + investigators(60, 560, 1.4, '#020303') + fog(460, 8, '#b8c4bc', 0.35)),
  cena_travessia: () => scene(SK.STORM, `<rect width="${W}" height="${H}" fill="#06090a"/>` + sea(200, '#040a0a', 70, '#2a4440') + asylum(820, 210, 0.22, { color: '#2a2c28', lit: true }) +
    `<path d="M0 360 Q300 300 512 360 Q700 420 ${W} 350" stroke="#2a4a44" stroke-width="2" fill="none" opacity="0.4"/>` + `<g filter="url(#ripple)"><path d="M60 576 Q140 420 512 400 Q884 420 964 576 Z" fill="#0e2620" opacity="0.9"/>` + Array.from({ length: 9 }, (_, i) => `<ellipse cx="${200 + i * 78}" cy="${470 + Math.sin(i) * 20}" rx="22" ry="9" fill="#3a6a5a" opacity="0.6"/><ellipse cx="${200 + i * 78}" cy="${470 + Math.sin(i) * 20}" rx="7" ry="7" fill="#081410"/>`).join('') + `</g>` + `<ellipse cx="512" cy="560" rx="200" ry="40" fill="url(#glowSick)" opacity="0.25"/>` +
    boat(470, 380, 3.0, { color: '#1a1612', lamp: true }) + person(420, 352, 1.4, 'coat', '#000') + person(470, 350, 1.3, 'hat', '#000') + person(540, 352, 1.3, 'hat', '#000') + `<circle cx="512" cy="520" r="40" fill="url(#glowSick)" opacity="0.25"/>`),
  cena_asilo: () => scene(SK.STORM, `<path d="M0 0 L${W} 0" stroke="#000"/>` + `<path d="M720 0 L700 70 L730 90 L690 190" stroke="#d8e8e0" stroke-width="2" fill="none" opacity="0.7"/>` + hills(390, 16, '#141816') + asylum(512, 390, 1.15, { lit: true, faces: true }) +
    `<rect y="390" width="${W}" height="186" fill="#1a1c18"/><path d="M450 576 L490 390 L534 390 L574 576 Z" fill="#3a3a32"/>` + Array.from({ length: 30 }, (_, i) => `<line x1="${i * 36}" y1="460" x2="${i * 36}" y2="576" stroke="#0a0a08" stroke-width="5"/>`).join('') + `<line x1="0" y1="470" x2="${W}" y2="470" stroke="#0a0a08" stroke-width="5"/>` +
    `<path d="M440 470 L440 400 Q512 360 584 400 L584 470" stroke="#0a0a08" stroke-width="8" fill="none"/>` + Array.from({ length: 60 }, () => `<line x1="${R(0, W)}" y1="${R(0, H)}" x2="${R(0, W) - 10}" y2="${R(0, H) + 30}" stroke="#b8c8c0" stroke-width="1" opacity="0.25"/>`).join('') + investigators(440, 570, 1.3, '#020303')),
  cena_patio: () => scene(SK.NIGHT, `<rect y="0" width="${W}" height="380" fill="#4a4a40"/>` + Array.from({ length: 9 }, (_, i) => `<path d="M${i * 120 - 10} 380 L${i * 120 - 10} 180 Q${i * 120 + 50} 120 ${i * 120 + 110} 180 L${i * 120 + 110} 380 Z" fill="#141612"/>`).join('') +
    Array.from({ length: 9 }, (_, i) => `<circle cx="${i * 120 + 50}" cy="170" r="50" fill="url(#glowLamp)" opacity="0.25"/><circle cx="${i * 120 + 50}" cy="170" r="3" fill="#fff4d0"/>`).join('') + `<rect y="380" width="${W}" height="196" fill="#3a3a32"/>` +
    `<ellipse cx="512" cy="470" rx="130" ry="36" fill="#5a5a50"/><ellipse cx="512" cy="464" rx="110" ry="26" fill="#0e1a18"/>` + reflection(person(512, 460, 1.6, 'nun', '#000', { white: true }), 464, 0.5) + person(820, 440, 1.6, 'nun', '#000', { white: true }) +
    person(200, 470, 1.3, 'sleeper', '#000', { gown: '#a8aca0' }) + person(250, 460, 1.2, 'sleeper', '#000', { gown: '#a8aca0' }) + investigators(560, 570, 1.3, '#020303')),
  cena_enfermaria: () => scene(SK.INSIDE, `<rect width="${W}" height="${H}" fill="#5a5c54"/><rect y="350" width="${W}" height="226" fill="#3a3a32"/>` + Array.from({ length: 5 }, (_, i) => `<rect x="${80 + i * 200}" y="60" width="60" height="140" fill="#1a2422"/>` + [0.25, 0.5, 0.75].map(f => `<line x1="${80 + i * 200 + 60 * f}" y1="60" x2="${80 + i * 200 + 60 * f}" y2="200" stroke="#2a2a26" stroke-width="3"/>`).join('')).join('') +
    Array.from({ length: 5 }, (_, i) => bed(40 + i * 140, 330 + i * 4, 0.9, { body: true })).join('') + Array.from({ length: 4 }, (_, i) => bed(80 + i * 260, 450, 1.6, { body: true })).join('') + lamp(300, 110, 0.7, 'glowLamp', 0.35) + lamp(720, 110, 0.7, 'glowLamp', 0.35) +
    person(920, 420, 2.0, 'child', '#2a2a24') + `<rect x="880" y="400" width="40" height="28" fill="#d8d4c4" transform="rotate(-10 900 414)"/><path d="M886 412 l24 -4 M888 418 l20 -2" stroke="#222" stroke-width="2"/>`),
  cena_arquivo_asilo: () => scene(SK.INSIDE, `<rect width="${W}" height="${H}" fill="#2a2a22"/><path d="M0 0 L512 -60 L${W} 0 L${W} 80 L512 20 L0 80 Z" fill="#1a1a14"/>` +
    Array.from({ length: 4 }, (_, k) => `<rect x="${40 + k * 250}" y="110" width="200" height="380" fill="#3a2e20"/>` + Array.from({ length: 6 }, (_, r) => Array.from({ length: 8 }, (_, i) => `<rect x="${48 + k * 250 + i * 24}" y="${120 + r * 62}" width="20" height="50" fill="${pick(['#c8c0a0', '#a89a7a', '#8a7a5a', '#d8d0b8'])}"/>`).join('')).join('')).join('') +
    lamp(512, 200, 0.9) + `<rect x="380" y="430" width="260" height="14" fill="#4a3424"/>` + Array.from({ length: 6 }, (_, i) => `<rect x="${400 + i * 36}" y="${400 + R(-6, 6)}" width="34" height="26" fill="#d8d0b8" transform="rotate(${R(-12, 12)} ${416 + i * 36} 412)"/><circle cx="${416 + i * 36}" cy="${410}" r="6" fill="#4a4436"/>`).join('') +
    person(860, 520, 2.0, 'hat', '#050505')),
  cena_diretor: () => scene(SK.INSIDE, `<rect width="${W}" height="${H}" fill="#3a2a1e"/>` + Array.from({ length: 10 }, (_, i) => `<rect x="${i * 110}" y="0" width="100" height="${H * 0.7}" fill="#4a3424" stroke="#2a1a10" stroke-width="4"/>`).join('') + `<rect y="${H * 0.7}" width="${W}" height="${H * 0.3}" fill="#2a1a10"/>` +
    `<rect x="120" y="70" width="180" height="140" fill="#1a1a14" stroke="#8a6a3a" stroke-width="6"/>` + Array.from({ length: 7 }, (_, i) => `<circle cx="${150 + (i % 4) * 40}" cy="${110 + Math.floor(i / 4) * 50}" r="11" fill="#8a8a7a"/>`).join('') + `<text x="210" y="200" text-anchor="middle" font-family="serif" font-size="12" fill="#c8b880">TURMA 1919</text>` +
    `<rect x="380" y="330" width="420" height="20" fill="#5a3a22"/><rect x="400" y="350" width="380" height="110" fill="#3a2414"/>` + lamp(590, 290, 0.6) + `<rect x="520" y="300" width="70" height="24" fill="#c8c0a0" transform="rotate(-4 555 312)"/>` +
    `<rect x="830" y="150" width="140" height="290" fill="#2a1a10"/>` + Array.from({ length: 5 }, (_, i) => `<rect x="${840 + (i % 2) * 64}" y="${170 + i * 50}" width="52" height="30" fill="#d0d8d4" opacity="0.8"/><ellipse cx="${866 + (i % 2) * 64}" cy="${185 + i * 50}" rx="16" ry="10" fill="#2a3a2a" opacity="0.6"/>`).join('') +
    `<path d="M600 340 l40 -6" stroke="#d8e0e0" stroke-width="3"/>`),
  cena_hidroterapia: () => scene(SK.INSIDE, tiles(0, 420, '#9a9e96', '#6a6e66') + `<rect y="420" width="${W}" height="156" fill="#4a4e48"/>` + fog(280, 16, '#e0e8e0', 0.45) + lamp(512, 90, 0.9, 'glowLamp', 0.4) +
    tub(220, 470, 1.4, { lid: true }) + tub(512, 480, 1.5, { hand: true }) + tub(810, 470, 1.4, { lid: true }) + `<ellipse cx="512" cy="540" rx="260" ry="20" fill="#1a2a26" opacity="0.6"/>` +
    `<circle cx="512" cy="540" r="60" fill="#0a1210"/><circle cx="512" cy="540" r="30" fill="url(#glowSick)" opacity="0.3"/>` + Array.from({ length: 12 }, (_, i) => `<line x1="${470 + i * 8}" y1="510" x2="${470 + i * 8}" y2="570" stroke="#2a2a26" stroke-width="2"/>`).join('')),
  cena_ala_leste: () => scene(SK.INSIDE, corridor('#4a4a40', '#2a2a24') + Array.from({ length: 140 }, () => `<text x="${R(0, W)}" y="${R(20, 560)}" font-family="cursive" font-size="${R(10, 22)}" fill="#1a1612" opacity="${R(0.3, 0.8)}" transform="rotate(${R(-20, 20)} ${R(0, W)} ${R(0, H)})">${pick(['acorde', 'lembre', 'o sino', 'eu fico', 'não abra', 'Celeste', '1919', 'quem sou', 'voltem', 'a porta'])}</text>`).join('') +
    bed(80, 470, 1.6, { straps: true, sheet: '#7a7c74' }) + hands(380, 210, 264, 160, 12, '#a8aca0', 0.5) + person(512, 360, 1.2, 'sleeper', '#000', { gown: '#c8ccc0' })),
  cena_capela: () => scene(SK.INSIDE, `<rect width="${W}" height="${H}" fill="#2a2a24"/>` + `<path d="M412 380 L412 120 Q512 60 612 120 L612 380 Z" fill="#3a3a30"/>` + `<rect x="460" y="300" width="104" height="80" fill="#c8c4b4"/><rect x="452" y="292" width="120" height="12" fill="#8a8678"/>` +
    `<path d="M512 150 L512 270 M482 180 L542 180" stroke="#8a8a7a" stroke-width="8"/>` + `<g transform="rotate(180 512 210)" opacity="0.7"><path d="M512 150 L512 270 M482 180 L542 180" stroke="#2a3a34" stroke-width="5"/></g>` +
    [380, 640].map(x => candle(x, 300, 1.3)).join('') + Array.from({ length: 4 }, (_, r) => `<rect x="${140}" y="${420 + r * 36}" width="260" height="12" fill="#1e1610"/><rect x="${624}" y="${420 + r * 36}" width="260" height="12" fill="#1e1610"/>`).join('') +
    `<path d="M470 380 L554 380 L560 400 L464 400 Z" fill="#000"/><circle cx="512" cy="392" r="50" fill="url(#glowSick)" opacity="0.4"/>` + hands(140, 400, 744, 170, 16, '#8a8e86', 0.35)),
  cena_contencao: () => scene(SK.INSIDE, `<rect width="${W}" height="${H}" fill="#8a8a80"/>` + Array.from({ length: 12 }, (_, i) => `<rect x="${i * 88}" y="0" width="86" height="${H}" fill="${i % 2 ? '#9a9a90' : '#8e8e84'}"/>`).join('') + Array.from({ length: 30 }, () => `<circle cx="${R(0, W)}" cy="${R(0, 420)}" r="${R(4, 9)}" fill="#6a6a60"/>`).join('') +
    `<rect y="430" width="${W}" height="146" fill="#5a5a50"/>` + `<rect x="430" y="60" width="160" height="40" fill="#1a1a16"/>` + [0.2, 0.4, 0.6, 0.8].map(f => `<line x1="${430 + 160 * f}" y1="60" x2="${430 + 160 * f}" y2="100" stroke="#5a5a50" stroke-width="4"/>`).join('') + `<path d="M430 100 L340 576 L700 576 L590 100 Z" fill="#fff8e0" opacity="0.1"/>` +
    `<g transform="translate(300 500)">${person(0, 0, 2.6, 'coat', '#c8c4b4')}<path d="M-30 -90 L30 -90 M-30 -76 L30 -76" stroke="#4a3a2a" stroke-width="6"/></g>` + `<g transform="translate(700 500)">${person(0, 0, 2.6, 'hat', '#c8c4b4')}<path d="M-30 -90 L30 -90 M-30 -76 L30 -76" stroke="#4a3a2a" stroke-width="6"/></g>` +
    `<ellipse cx="512" cy="470" rx="16" ry="20" fill="#111" opacity="0.4"/>` + `<rect x="940" y="200" width="70" height="230" fill="#3a3a34"/><rect x="960" y="260" width="30" height="8" fill="#000"/><ellipse cx="975" cy="264" rx="4" ry="3" fill="#e8f0e0"/>`),
  cena_sessao: () => scene(SK.GREEN, `<rect width="${W}" height="${H}" fill="#060c0a"/>` + `<path d="M412 400 L412 160 Q512 90 612 160 L612 400 Z" fill="#141a16"/>` + `<path d="M460 400 L564 400 L540 576 L484 576 Z" fill="#000"/>` + `<circle cx="512" cy="470" r="140" fill="url(#glowDeep)" opacity="0.5"/>` +
    Array.from({ length: 16 }, (_, i) => { const t = i / 16; const x = 80 + t * 380 + R(-10, 10), y = 560 - t * 120; return person(x, y, 1.6 - t * 0.6, 'sleeper', '#000', { candle: true, gown: '#b8bcb0' }); }).join('') +
    Array.from({ length: 8 }, (_, i) => { const t = i / 8; return person(940 - t * 360, 560 - t * 120, 1.5 - t * 0.5, 'sleeper', '#000', { candle: true, gown: '#b8bcb0' }); }).join('') + person(512, 390, 1.6, 'doctor', '#0a0a0a', { arms: true }), { tint: '#0a4a32', tintOp: 0.3 }),
  cena_corredor: () => scene(SK.INSIDE, corridor('#5a5a50', '#2a2a24', 'glowLamp') + person(512, 376, 1.4, 'doctor', '#0a0a0a', { coat: '#b8bcb4' }) + person(470, 380, 1.3, 'doctor', '#0a0a0a', { coat: '#b8bcb4' }) + person(560, 380, 1.3, 'doctor', '#0a0a0a', { coat: '#b8bcb4' }) +
    `<circle cx="505" cy="317" r="1.6" fill="#ff3a2a"/><circle cx="519" cy="317" r="1.6" fill="#ff3a2a"/>` + investigators(120, 560, 1.6, '#020303')),
  cena_descida: () => scene(SK.GREEN, `<rect width="${W}" height="${H}" fill="#040806"/>` + Array.from({ length: 9 }, (_, i) => { const r = 420 - i * 40; return `<ellipse cx="512" cy="${80 + i * 46}" rx="${r}" ry="${r * 0.16}" fill="none" stroke="#2a3a30" stroke-width="${22 - i * 1.6}"/>`; }).join('') +
    hands(80, 60, 860, 380, 40, '#6a7a70', 0.45) + `<ellipse cx="512" cy="500" rx="120" ry="20" fill="url(#glowDeep)" opacity="0.6"/>` + waterLine(450, '#06201a', 0.7) + Array.from({ length: 10 }, (_, i) => candle(380 + i * 26 + R(-6, 6), 470 + R(-6, 6), 0.4)).join('') + person(512, 400, 1.6, 'hat', '#000', { light: true }), { tint: '#0a4a32', tintOp: 0.3 }),
  cena_igreja_afogada: () => scene(SK.GREEN, `<rect width="${W}" height="${H}" fill="#03100c"/>` + Array.from({ length: 6 }, (_, i) => `<rect x="${40 + i * 180}" y="40" width="44" height="440" fill="#0e2a20"/>` + Array.from({ length: 8 }, () => `<circle cx="${62 + i * 180 + R(-20, 20)}" cy="${R(60, 460)}" r="${R(3, 8)}" fill="#4a6a5a"/>`).join('')).join('') +
    `<path d="M380 300 L380 120 Q512 60 644 120 L644 300 Z" fill="#3a3a1a" opacity="0.7"/>` + Array.from({ length: 30 }, () => `<circle cx="${R(390, 634)}" cy="${R(120, 300)}" r="${R(2, 6)}" fill="#6a7a5a"/>`).join('') +
    bell(260, 420, 1.6, { rot: -70, color: '#3a5a42' }) + `<ellipse cx="512" cy="470" rx="140" ry="30" fill="#000"/><ellipse cx="512" cy="470" rx="140" ry="30" fill="url(#glowSick)" opacity="0.5"/>` +
    Array.from({ length: 4 }, (_, r) => `<rect x="${140}" y="${390 + r * 34}" width="250" height="10" fill="#0a1a14"/><rect x="${640}" y="${390 + r * 34}" width="250" height="10" fill="#0a1a14"/>`).join('') +
    Array.from({ length: 10 }, (_, i) => person(160 + (i % 5) * 48 + (i > 4 ? 490 : 0), 400 + Math.floor((i % 5) / 3) * 34, 1.0, 'drowned')).join('') + waterLine(420, '#04241a', 0.75) + `<path d="M700 520 l30 -8 l4 14 l-30 8 Z" fill="#8a7a4a"/><circle cx="716" cy="518" r="30" fill="url(#glowLamp)" opacity="0.3"/>`, { tint: '#0a4a32', tintOp: 0.3 }),
  cena_1919: () => scene(['#c8ccc4', '#b8bcb4', '#a8aca4'], tiles(0, 576, '#d8dcd4', '#aab0a8') + `<rect width="${W}" height="${H}" fill="#fff" opacity="0.25" filter="url(#blur30)"/>` +
    Array.from({ length: 4 }, (_, i) => bed(60 + i * 240, 400, 1.5, { body: true, straps: true, sheet: '#e8ece4' })).join('') + person(560, 360, 2.4, 'doctor', '#2a2a26', { coat: '#f0f0ea' }) + person(460, 370, 2.2, 'nun', '#000', { white: true }) +
    lamp(512, 100, 1.2, 'glowLamp', 0.3) + `<text x="140" y="440" font-family="serif" font-size="14" fill="#4a4a44">SESSÃO 47</text>` + `<rect width="${W}" height="${H}" fill="#e8f0e8" opacity="0.15"/>`, { tint: '#5a6a5a', tintOp: 0.15, after: `<rect width="${W}" height="${H}" fill="#fff" opacity="0.08"/>` }),
  cena_porta: () => scene(SK.GREEN, `<rect width="${W}" height="${H}" fill="#020806"/>` + `<path d="M0 0 L${W} 0 L${W} 120 Q512 -20 0 120 Z" fill="#0a1a14"/>` + Array.from({ length: 14 }, (_, i) => `<path d="M${i * 80} 0 l20 ${R(40, 160)} l20 ${-R(40, 160)}" fill="#0a1e16"/>`).join('') +
    bronzeDoor(512, 420, 300, 360, 0.1, { glyphs: 90 }) + tentacleShadow(512, 420, 1.2, '#010302', 0.7) + `<ellipse cx="512" cy="470" rx="460" ry="80" fill="#04241a" opacity="0.8"/>` +
    Array.from({ length: 30 }, (_, i) => { const a = Math.PI * (0.1 + 0.8 * i / 30); const x = 512 + Math.cos(a) * 420, y = 470 + Math.sin(a) * 70; return `<ellipse cx="${x}" cy="${y}" rx="22" ry="6" fill="#c8ccc0" opacity="0.6"/>`; }).join('') +
    person(512, 470, 1.4, 'doctor', '#0a0a0a', { arms: true }) + bell(120, 530, 1.2, { rot: -80, color: '#3a5a42' }) + investigators(800, 566, 1.3, '#000'), { tint: '#0a4a32', tintOp: 0.3 }),
  cena_porta_aberta: () => scene(SK.GREEN, `<rect width="${W}" height="${H}" fill="#010403"/>` + bronzeDoor(512, 460, 340, 420, 0.22, { glyphs: 110, eye: true }) + `<circle cx="512" cy="230" r="300" fill="url(#glowSick)" opacity="0.18"/>` +
    waterLine(460, '#04241a', 0.85) + person(420, 500, 1.3, 'doctor', '#0a0a0a') + investigators(640, 566, 1.3, '#000'), { tint: '#0a4a32', tintOp: 0.3 }),
  fim_despertar: () => scene(SK.DAWN, `<circle cx="512" cy="300" r="260" fill="url(#glowMoon)" opacity="0.5"/>` + church(512, 330, 0.9) + street(0, 360, 4, { lit: true }) + street(700, 360, 4, { lit: true }) + sea(360, '#4a5a58', 40, '#b8c8c0') +
    Array.from({ length: 16 }, () => person(R(40, 1000), R(420, 520), R(1.0, 1.4), 'coat', '#1a1a16')).join('') + investigators(420, 560, 1.4, '#0a0a08', false) + fog(380, 6, '#f0f0e8', 0.3), { tint: '#6a7a6a', tintOp: 0.15 }),
  fim_vigilia: () => scene(SK.GREEN, `<rect width="${W}" height="${H}" fill="#010403"/>` + bronzeDoor(512, 470, 260, 360, 0.0, { glyphs: 70 }) + `<ellipse cx="512" cy="470" rx="80" ry="12" fill="url(#glowSick)" opacity="0.4"/>` +
    `<g opacity="0.55">${person(512, 330, 1.6, 'hat', '#9affc8')}</g>` + candle(380, 500, 1.2) + candle(644, 500, 1.2) + investigators(300, 566, 1.2, '#000', false), { tint: '#0a4a32', tintOp: 0.3 }),
  fim_mare: () => scene(SK.STORM, sea(260, '#050c0c', 80, '#2a4440') + church(700, 360, 0.7, { stain: true, bellLight: true }) + `<rect x="560" y="300" width="300" height="276" fill="#050c0c" opacity="0.85"/>` + street(820, 330, 3, { lit: false }) + `<rect x="800" y="300" width="300" height="276" fill="#050c0c" opacity="0.8"/>` +
    boat(260, 420, 2.2, { lamp: true }) + person(220, 394, 1.2, 'hat', '#000') + person(260, 392, 1.2, 'coat', '#000') + `<circle cx="720" cy="190" r="120" fill="url(#glowSick)" opacity="0.15"/>`),
  fim_sonho: () => scene(['#d8dcd4', '#c8ccc4', '#a8aca4'], tiles(0, 576, '#e0e4dc', '#b0b6ae') + Array.from({ length: 4 }, (_, i) => bed(60 + i * 240, 400, 1.5, { body: true, sheet: '#eef0ea' })).join('') + person(512, 380, 2.6, 'doctor', '#2a2a26', { coat: '#f4f4ee' }) +
    `<text x="512" y="80" text-anchor="middle" font-family="serif" font-size="30" fill="#4a4a44">Bom dia, Turma.</text>` + `<rect width="${W}" height="${H}" fill="#fff" opacity="0.2" filter="url(#blur30)"/>`, { tint: '#5a6a5a', tintOp: 0.15 }),
  fim_internados: () => scene(SK.INSIDE, corridor('#4a4a40', '#2a2a24') + Array.from({ length: 4 }, (_, i) => `<g transform="translate(${200 + i * 210} 540)">${person(0, 0, 2.0, 'sleeper', '#000', { gown: '#c8ccc0' })}</g>`).join('') +
    `<text x="512" y="70" text-anchor="middle" font-family="serif" font-size="22" fill="#1a1a14">ALA LESTE — TURMA DE 1926</text>` + person(512, 376, 1.4, 'doctor', '#0a0a0a')),
};

// ---------- retratos (fotografia de 1926: sépia, oval, moldura) ----------
function portrait(o) {
  const S = 384, skin = o.skin, hair = o.hair, cloth = o.cloth;
  let back = '', front = '', top = '', extra = '';
  switch (o.style) {
    case 'short': front = `<path d="M132 168 Q134 100 192 96 Q252 100 254 168 Q244 132 192 126 Q142 130 132 168 Z" fill="${hair}"/>`; break;
    case 'bob': back = `<path d="M120 160 Q118 250 140 262 L244 262 Q266 250 264 160 Z" fill="${hair}"/>`; front = `<path d="M126 170 Q130 98 192 96 Q254 98 258 170 Q250 120 200 124 Q160 120 126 170 Z" fill="${hair}"/>`; break;
    case 'bun': front = `<path d="M132 168 Q136 104 192 100 Q248 104 252 168 Q236 130 192 128 Q148 130 132 168 Z" fill="${hair}"/><circle cx="192" cy="92" r="24" fill="${hair}"/>`; break;
    case 'shaved': front = `<path d="M136 160 Q140 108 192 104 Q244 108 248 160 Q230 130 192 128 Q154 130 136 160 Z" fill="${hair}" opacity="0.5"/>`; break;
    case 'bald': break;
    case 'scarf': back = `<path d="M114 300 Q104 140 192 96 Q280 140 270 300 Z" fill="${o.scarf}"/>`; front = `<path d="M120 176 Q130 96 192 92 Q254 96 264 176 Q240 122 192 120 Q144 122 120 176 Z" fill="${o.scarf}"/>`; break;
    case 'veil': back = `<path d="M100 ${S} Q90 140 192 86 Q294 140 284 ${S} Z" fill="${o.veil}"/>`; front = `<path d="M124 186 Q128 100 192 96 Q256 100 260 186 Q244 132 192 128 Q140 132 124 186 Z" fill="${o.wimple || '#e8e8e0'}"/>`; break;
  }
  if (o.fedora) top = `<ellipse cx="192" cy="118" rx="98" ry="16" fill="${o.fedora}"/><path d="M134 118 Q136 60 192 56 Q248 60 250 118 Z" fill="${o.fedora}"/><path d="M136 104 L248 104" stroke="#000" stroke-width="8" opacity="0.5"/><path d="M170 62 q22 14 44 0" stroke="#000" stroke-width="4" fill="none" opacity="0.4"/>`;
  if (o.cap) top = `<path d="M126 132 Q128 80 192 78 Q262 80 266 128 L290 140 Q240 150 126 140 Z" fill="${o.cap}"/>`;
  if (o.cloche) top = `<path d="M118 160 Q120 76 192 72 Q264 76 266 160 Q240 140 192 138 Q144 140 118 160 Z" fill="${o.cloche}"/><path d="M124 140 Q192 126 260 140" stroke="#000" stroke-width="5" opacity="0.4" fill="none"/>`;
  if (o.priest) extra += `<rect x="178" y="272" width="28" height="10" fill="#f0f0e8"/>`;
  if (o.cross) extra += `<path d="M192 300 l0 40 M178 312 l28 0" stroke="#c8c0a0" stroke-width="5"/>`;
  if (o.glasses) extra += `<circle cx="170" cy="178" r="15" fill="none" stroke="${o.glasses}" stroke-width="3"/><circle cx="214" cy="178" r="15" fill="none" stroke="${o.glasses}" stroke-width="3"/><line x1="185" y1="178" x2="199" y2="178" stroke="${o.glasses}" stroke-width="3"/>`;
  if (o.pince) extra += `<circle cx="172" cy="178" r="12" fill="none" stroke="#c8c8c0" stroke-width="2"/><circle cx="212" cy="178" r="12" fill="none" stroke="#c8c8c0" stroke-width="2"/><path d="M184 176 q8 -6 16 0" stroke="#c8c8c0" stroke-width="2" fill="none"/><path d="M224 180 q20 30 8 80" stroke="#c8c0a0" stroke-width="1.5" fill="none"/>`;
  if (o.moustache) extra += `<path d="M168 208 Q192 ${o.walrus ? 224 : 200} 216 208 Q192 ${o.walrus ? 214 : 212} 168 208 Z" fill="${o.moustache}"/>`;
  if (o.beard) extra += `<path d="M150 210 Q192 290 234 210 Q226 250 192 258 Q158 250 150 210 Z" fill="${o.beard}"/>`;
  if (o.tie) extra += `<path d="M186 286 L198 286 L204 350 L192 362 L180 350 Z" fill="${o.tie}"/><path d="M150 290 L186 286 L180 320 Z M234 290 L198 286 L204 320 Z" fill="#e8e8e0"/>`;
  if (o.bowtie) extra += `<path d="M176 290 L192 296 L208 290 L208 304 L192 298 L176 304 Z" fill="${o.bowtie}"/>`;
  if (o.scar) extra += `<path d="M206 150 l20 64" stroke="#7a4a44" stroke-width="4"/>`;
  if (o.stethoscope) extra += `<path d="M150 300 Q150 360 192 360 Q234 360 234 300" stroke="#2a2a2a" stroke-width="5" fill="none"/><circle cx="192" cy="362" r="9" fill="#a8a8a8"/>`;
  if (o.pearls) extra += Array.from({ length: 11 }, (_, i) => `<circle cx="${150 + i * 8.4}" cy="${292 + Math.sin(i / 10 * Math.PI) * 18}" r="4" fill="#e8e4d8"/>`).join('');
  if (o.drawing) extra += `<rect x="232" y="296" width="90" height="70" fill="#e0dcc8" transform="rotate(-8 277 331)"/><path d="M262 342 L262 310 L292 310 L292 342" stroke="#111" stroke-width="3" fill="none" transform="rotate(-8 277 331)"/>`;
  if (o.redEyes) extra += `<circle cx="170" cy="178" r="3" fill="#d02a1a"/><circle cx="214" cy="178" r="3" fill="#d02a1a"/>`;
  if (o.wet) extra += Array.from({ length: 8 }, () => `<path d="M${R(140, 244)} ${R(140, 240)} l0 ${R(10, 30)}" stroke="#9ab0aa" stroke-width="2" opacity="0.6"/>`).join('');
  const eyeRy = o.closed ? 1.5 : 5;
  const face = o.pale ? '#cfcfc4' : skin;
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${S}" height="${S}" viewBox="0 0 ${S} ${S}">${defs(`<radialGradient id="bg"><stop offset="0" stop-color="${o.bg1 || '#a09886'}"/><stop offset="1" stop-color="${o.bg2 || '#1a1712'}"/></radialGradient><radialGradient id="oval" cx="0.5" cy="0.47" r="0.72"><stop offset="0.62" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#0c0a08" stop-opacity="0.95"/></radialGradient>`, S, S)}
  <g filter="url(#grain)"><g filter="url(#noirSoft)"><rect width="${S}" height="${S}" fill="url(#bg)"/>${back}
  <path d="M70 ${S} Q80 300 192 280 Q304 300 314 ${S} Z" fill="${cloth}"/>
  <rect x="172" y="230" width="40" height="60" fill="${face}"/><ellipse cx="192" cy="180" rx="60" ry="72" fill="${face}"/>
  <ellipse cx="170" cy="178" rx="6" ry="${eyeRy}" fill="#1a1a1a"/><ellipse cx="214" cy="178" rx="6" ry="${eyeRy}" fill="#1a1a1a"/>
  ${o.hollow ? `<ellipse cx="170" cy="180" rx="14" ry="10" fill="#3a3a30" opacity="0.35"/><ellipse cx="214" cy="180" rx="14" ry="10" fill="#3a3a30" opacity="0.35"/>` : ''}
  <path d="M158 160 l22 ${o.stern ? 4 : -3} M204 ${o.stern ? 164 : 157} l22 ${o.stern ? -4 : 3}" stroke="${o.brow || hair}" stroke-width="5" stroke-linecap="round"/>
  <path d="M192 186 l-6 22 l10 0" stroke="#00000055" stroke-width="3" fill="none"/>
  <path d="M176 228 Q192 ${o.smile ? 240 : 230} 208 228" stroke="#5a3030" stroke-width="4" fill="none" stroke-linecap="round"/>
  ${front}${top}${extra}</g>
  <rect width="${S}" height="${S}" fill="#4a3a20" opacity="0.18" style="mix-blend-mode:color"/>
  <rect width="${S}" height="${S}" fill="url(#oval)"/>${filmDamage(S, S, 4)}</g></svg>`;
}
const P = (o) => Object.assign({ skin: '#d8b08a', hair: '#2a1e16', cloth: '#2a2a26', style: 'short' }, o);

// ---------- criaturas ----------
function creature(kind, o = {}) {
  const S = 384; let body = '';
  switch (kind) {
    case 'sleeper':
      body = `<path d="M70 ${S} Q80 300 192 286 Q304 300 314 ${S} Z" fill="#c8ccc0"/><rect x="172" y="236" width="40" height="56" fill="#a8aa9c"/><ellipse cx="192" cy="180" rx="60" ry="72" fill="#b0b2a4"/>` +
        `<circle cx="170" cy="178" r="10" fill="#e8ece4"/><circle cx="214" cy="178" r="10" fill="#e8ece4"/><circle cx="170" cy="178" r="2" fill="#111"/><circle cx="214" cy="178" r="2" fill="#111"/>` +
        `<path d="M176 232 L208 232" stroke="#3a3a32" stroke-width="4"/><path d="M132 168 Q134 110 192 104 Q250 110 252 168 Q236 136 192 132 Q148 136 132 168 Z" fill="#4a4436"/>` + candle(120, 330, 1.8) + `<path d="M40 280 L120 320 M344 280 L270 316" stroke="#c8ccc0" stroke-width="22" stroke-linecap="round"/>`;
      break;
    case 'drowned':
      body = `<path d="M70 ${S} Q80 300 192 286 Q304 300 314 ${S} Z" fill="#2a3a34"/><rect x="172" y="236" width="40" height="56" fill="#5a6e66"/><ellipse cx="192" cy="182" rx="66" ry="78" fill="#6a7e76"/>` +
        `<ellipse cx="168" cy="178" rx="13" ry="10" fill="#e8f0e8"/><ellipse cx="216" cy="178" rx="13" ry="10" fill="#e8f0e8"/>` + `<path d="M168 240 Q192 226 216 240 Q192 256 168 240 Z" fill="#3a3a2a"/>` + Array.from({ length: 12 }, () => `<circle cx="${R(176, 208)}" cy="${R(236, 246)}" r="2" fill="#c8b890"/>`).join('') +
        Array.from({ length: 12 }, (_, i) => `<path d="M${130 + i * 11} 116 Q${120 + i * 12} 220 ${126 + i * 12} ${300 + R(-20, 20)}" stroke="#0e1614" stroke-width="5" fill="none"/>`).join('') + Array.from({ length: 6 }, () => `<circle cx="${R(140, 250)}" cy="${R(120, 260)}" r="${R(3, 6)}" fill="#4a5a44"/>`).join('') + o.extra;
      break;
    case 'tub':
      body = `<rect width="${S}" height="${S}" fill="#6a6e66"/>` + tiles(0, S, '#8a8e86', '#5a5e56').replace(new RegExp(`width="${W}"`, 'g'), `width="${S}"`) + `<path d="M20 260 L364 260 Q370 360 300 370 L84 370 Q14 360 20 260 Z" fill="#d0d2c8"/><ellipse cx="192" cy="260" rx="172" ry="26" fill="#0a1612"/>` +
        Array.from({ length: 5 }, (_, i) => `<path d="M${90 + i * 50} 262 q${R(-20, 20)} -80 ${R(-30, 30)} -${R(120, 200)} q${R(-20, 20)} -20 ${R(-10, 10)} -30" stroke="#5a6a64" stroke-width="${R(10, 16)}" stroke-linecap="round" fill="none"/>`).join('') +
        `<ellipse cx="192" cy="250" rx="40" ry="20" fill="#6a7a74"/><circle cx="178" cy="246" r="4" fill="#e8f0e8"/><circle cx="206" cy="246" r="4" fill="#e8f0e8"/>`;
      break;
    case 'herald':
      body = `<rect width="${S}" height="${S}" fill="#020806"/>` + facesInWater(30, 40, 320, 320, 40, 0.7).replace(/#9aaca4/g, '#5a7a6e') + `<path d="M120 ${S} Q90 160 192 60 Q294 160 264 ${S} Z" fill="#0a1a14" opacity="0.7"/>` +
        `<rect x="162" y="70" width="60" height="100" fill="#b8ffd8"/><rect x="152" y="60" width="80" height="120" fill="none" stroke="#4a6a3a" stroke-width="8"/><circle cx="192" cy="120" r="80" fill="url(#glowSick)" opacity="0.5"/>` + hands(40, 180, 300, 200, 16, '#8a9a90', 0.6);
      break;
  }
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${S}" height="${S}" viewBox="0 0 ${S} ${S}">${defs(`<radialGradient id="bg"><stop offset="0" stop-color="${o.bg1 || '#3a4a44'}"/><stop offset="1" stop-color="${o.bg2 || '#040606'}"/></radialGradient>`, S, S)}
  <g filter="url(#grain)"><g filter="url(#noirSoft)"><rect width="${S}" height="${S}" fill="url(#bg)"/>${body}</g><rect width="${S}" height="${S}" fill="${o.tint || '#0a4a32'}" opacity="0.25" style="mix-blend-mode:color"/>
  <radialGradient id="ov" cx="0.5" cy="0.5" r="0.6"><stop offset="0.6" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity="0.9"/></radialGradient><rect width="${S}" height="${S}" fill="url(#ov)"/>${filmDamage(S, S, 4)}</g></svg>`;
}

const portraits = {
  retrato_t01: () => portrait(P({ skin: '#c89a74', hair: '#1a1410', cloth: '#3a3a2a', fedora: '#2a2620', moustache: '#1a1410', scar: true, tie: '#2a2a22', stern: true })),
  retrato_t02: () => portrait(P({ skin: '#e0c0a0', hair: '#4a2a18', cloth: '#2a2622', style: 'bob', cloche: '#3a3028', tie: '#5a2a22', stern: true, bg1: '#6a6458' })),
  retrato_t03: () => portrait(P({ skin: '#a87a58', hair: '#1a1412', cloth: '#e8e8e0', style: 'bob', glasses: '#6a5a4a', stethoscope: true, bg1: '#6a6a60' })),
  retrato_t04: () => portrait(P({ skin: '#e0c4a8', hair: '#8a8a80', cloth: '#1e1e1a', style: 'short', glasses: '#c8b880', beard: '#8a8a80', bowtie: '#3a1a1a', hollow: true, bg1: '#4a4a3e' })),
  retrato_t05: () => portrait(P({ skin: '#8a5a3a', hair: '#141010', cloth: '#4a4030', cap: '#9a9080', smile: true, tie: '#6a5a3a', bg1: '#7a7060' })),
  retrato_t06: () => portrait(P({ skin: '#d8b090', hair: '#2a1e16', cloth: '#0e0e0c', style: 'short', priest: true, cross: true, closed: false, bg1: '#5a5a50' })),
  retrato_t07: () => portrait(P({ skin: '#7a4e30', hair: '#141010', cloth: '#4a4a3a', style: 'scarf', scarf: '#c8c0a8', smile: true, bg1: '#6a7068' })),
  retrato_t08: () => portrait(P({ skin: '#e8d0b8', hair: '#0e0c0a', cloth: '#0c0c0a', style: 'veil', veil: '#121210', wimple: '#121210', pearls: true, bg1: '#3a3a34' })),
  npc_iracema: () => portrait(P({ skin: '#8a5a3a', hair: '#d8d8d0', cloth: '#5a4a3a', style: 'bun', smile: true, hollow: true, bg1: '#6a5a44' })),
  npc_elias: () => portrait(P({ skin: '#d8c0a8', hair: '#e8e8e0', cloth: '#0e0e0c', style: 'bald', priest: true, glasses: '#8a8a80', hollow: true, closed: false, bg1: '#4a4a40' })),
  npc_arrais: () => portrait(P({ skin: '#6a4028', hair: '#c8c8c0', cloth: '#3a3428', cap: '#2a2a22', beard: '#c8c8c0', moustache: '#c8c8c0', scar: true, bg1: '#4a5a58', closed: false })),
  npc_ferraz: () => portrait(P({ skin: '#e8d4c0', hair: '#c8c8c0', cloth: '#e8e8e2', style: 'short', pince: true, moustache: '#b8b8b0', walrus: true, bowtie: '#1a1a1a', smile: true, bg1: '#7a7a70' })),
  npc_celeste: () => portrait(P({ skin: '#d8dcd4', hair: '#000', cloth: '#e8ece4', style: 'veil', veil: '#e0e4dc', wimple: '#f0f2ec', pale: true, wet: true, closed: true, bg1: '#5a6a64', bg2: '#0a1210' })),
  npc_lucio: () => portrait(P({ skin: '#a07858', hair: '#2a1e16', cloth: '#d0d0c8', style: 'shaved', hollow: true, drawing: true, bg1: '#6a6a62' })),
  npc_damiao: () => portrait(P({ skin: '#c8a888', hair: '#1a1410', cloth: '#d8d8d0', style: 'shaved', redEyes: true, stern: true, brow: '#000', bg1: '#5a3a34' })),
  inimigo_enfermeiro: () => portrait(P({ skin: '#c0a488', hair: '#2a2018', cloth: '#d0d0c8', style: 'short', redEyes: true, hollow: true, stern: true, bg1: '#4a3a34' })),
  inimigo_sonambulo: () => creature('sleeper', { bg1: '#4a4c44' }),
  inimigo_afogado_breu: () => creature('drowned', { bg1: '#2a4a40', extra: '' }),
  inimigo_banheira: () => creature('tub', { bg1: '#5a5e56' }),
  inimigo_arauto: () => creature('herald', { bg1: '#0a3a2a', bg2: '#000' }),
};

// ---------- mapa de Sant'Ana do Breu (carta náutica manchada) ----------
function mapa() {
  const S = 1024;
  let s = `<svg xmlns="http://www.w3.org/2000/svg" width="${S}" height="${S}" viewBox="0 0 ${S} ${S}">${defs(`<radialGradient id="parch" cx="0.5" cy="0.5" r="0.7"><stop offset="0" stop-color="#d8ceb0"/><stop offset="1" stop-color="#8a7a58"/></radialGradient>`, S, S)}
  <g filter="url(#grain)"><rect width="${S}" height="${S}" fill="url(#parch)"/>`;
  // mar a leste e ao sul, com linhas de sondagem (as posições seguem as coordenadas dos locais no motor)
  const coast = 'M640 0 Q600 220 600 380 Q590 520 530 590 Q440 680 300 720 Q150 760 0 790';
  s += `<path d="${coast} L0 ${S} L${S} ${S} L${S} 0 Z" fill="#9aa69a" opacity="0.55"/>`;
  for (let i = 1; i < 12; i++) s += `<path d="M${640 + i * 34} 0 Q${600 + i * 34} 220 ${600 + i * 34} ${380 + i * 10} Q${590 + i * 30} ${520 + i * 30} ${530 + i * 20} ${590 + i * 34} Q${440 + i * 16} ${680 + i * 30} ${300 + i * 8} ${720 + i * 30} Q${150} ${760 + i * 26} 0 ${790 + i * 26}" stroke="#5a6a60" stroke-width="1" fill="none" opacity="0.35"/>`;
  for (let i = 0; i < 70; i++) { const x = R(620, 1000), y = R(60, 1000); s += `<text x="${x}" y="${y}" font-family="serif" font-size="11" fill="#3a4a40" opacity="0.6">${RI(2, 40) + Math.floor((y - 300) / 30)}</text>`; }
  // vila no continente
  for (let i = 0; i < 50; i++) s += `<rect x="${R(210, 450)}" y="${R(280, 480)}" width="${R(8, 16)}" height="${R(6, 12)}" fill="#5a4a34" opacity="0.8"/>`;
  s += `<path d="M180 420 L500 400 M330 260 L330 520 M230 300 L460 470" stroke="#6a5a40" stroke-width="3" opacity="0.6"/>`;
  s += `<g transform="translate(410 270)"><rect x="-16" y="-18" width="32" height="24" fill="#3a2e20"/><path d="M-16 -18 L0 -30 L16 -18" fill="#3a2e20"/><path d="M0 -30 L0 -42 M-5 -36 L5 -36" stroke="#3a2e20" stroke-width="3"/></g>`;
  s += `<g transform="translate(246 452)"><rect x="-12" y="-10" width="24" height="16" fill="#2a2016"/></g>`;
  for (let i = 0; i < 24; i++) { const x = R(150, 260), y = R(120, 210); s += `<path d="M${x} ${y} l0 -12 M${x - 4} ${y - 8} l8 0" stroke="#3a2e20" stroke-width="2"/>`; }
  // cais e estrada de ferro até o ponto da jardineira
  s += `<path d="M480 560 L560 590" stroke="#4a3a24" stroke-width="6"/>` + Array.from({ length: 6 }, (_, i) => `<line x1="${486 + i * 13}" y1="${556 + i * 5}" x2="${484 + i * 13}" y2="${570 + i * 5}" stroke="#4a3a24" stroke-width="3"/>`).join('');
  s += `<path d="M40 60 Q60 200 164 300" stroke="#2a2a26" stroke-width="5" fill="none"/>` + Array.from({ length: 12 }, (_, i) => { const t = i / 11, x = 40 + 124 * t + 20 * Math.sin(t * 3), y = 60 + 240 * t; return `<line x1="${x - 6}" y1="${y}" x2="${x + 6}" y2="${y}" stroke="#2a2a26" stroke-width="2"/>`; }).join('');
  s += `<rect x="150" y="296" width="30" height="18" fill="#3a2e20"/>`;
  // a ilha e o asilo
  s += `<path d="M740 470 Q720 380 800 320 Q900 280 960 340 Q990 430 930 500 Q840 560 760 520 Z" fill="#b8a888" stroke="#4a3a24" stroke-width="4"/>`;
  s += `<rect x="780" y="450" width="80" height="36" fill="#4a3a28"/><rect x="805" y="432" width="30" height="18" fill="#4a3a28"/><rect x="900" y="330" width="44" height="30" fill="#3a2a1a"/>`;
  // travessia e os pontos do fundo
  s += `<path d="M560 590 Q655 640 760 520" stroke="#3a2e20" stroke-width="3" stroke-dasharray="10 8" fill="none"/>`;
  s += `<g transform="translate(800 758)"><circle r="20" fill="none" stroke="#2a4a3a" stroke-width="3"/><path d="M-8 4 L0 -10 L8 4 Z" fill="#2a4a3a"/><text y="40" text-anchor="middle" font-family="serif" font-style="italic" font-size="16" fill="#2a4a3a">matriz velha (1749)</text></g>`;
  s += `<g transform="translate(860 900)"><rect x="-12" y="-18" width="24" height="32" fill="none" stroke="#1a3a2a" stroke-width="3"/><line x1="0" y1="-18" x2="0" y2="14" stroke="#1a3a2a" stroke-width="2"/></g>`;
  s += `<g opacity="0.55">${glyphs(740, 700, 200, 240, 18, '#1a3a2a', 0.8)}</g>`;
  // praia e manchas de água
  s += `<path d="M300 700 Q390 690 470 640" stroke="#6a5a3a" stroke-width="12" fill="none" opacity="0.5"/>`;
  s += `<ellipse cx="620" cy="860" rx="160" ry="110" fill="#5a4a30" opacity="0.25" filter="url(#blur14)"/><ellipse cx="200" cy="900" rx="120" ry="60" fill="#5a4a30" opacity="0.2" filter="url(#blur14)"/>`;
  s += `<g transform="translate(120 120)"><circle r="46" fill="none" stroke="#3a2e20" stroke-width="3"/><path d="M0 -42 L8 0 L0 42 L-8 0 Z" fill="#3a2e20"/><text y="-52" text-anchor="middle" font-family="serif" font-size="22" fill="#3a2e20">N</text></g>`;
  s += `<text x="230" y="960" text-anchor="middle" font-family="serif" font-style="italic" font-size="34" fill="#2a2216">Sant'Ana do Breu — 1926</text>`;
  s += `<text x="850" y="560" text-anchor="middle" font-family="serif" font-size="16" fill="#2a2216">Ilha do Asilo</text>`;
  s += `<text x="600" y="990" text-anchor="middle" font-family="cursive" font-size="18" fill="#5a1a14" opacity="0.7" transform="rotate(-6 600 990)">não atravessem na lua nova</text>`;
  s += `<rect width="${S}" height="${S}" fill="none" stroke="#2a2216" stroke-width="18"/>${filmDamage(S, S, 5)}</g></svg>`;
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
    await page.setContent(`<html><body style="margin:0;background:#000">${svg}</body></html>`);
    await page.screenshot({ path: path.join(OUT, name + '.jpg'), type: 'jpeg', quality: q, clip: { x: 0, y: 0, width: w, height: h } });
  }
  let n = 0;
  for (const [name, f] of Object.entries(scenes)) { seed = name.length * 131 + 9; await render(name, f(), W, H); n++; }
  for (const [name, f] of Object.entries(portraits)) { seed = name.length * 17 + 11; await render(name, f(), 384, 384, 85); n++; }
  seed = 91; await render('mapa_breu', mapa(), 1024, 1024, 85); n++;
  await browser.close();
  console.log('Arte de terror gerada em', OUT, ':', n, 'imagens');
})();
