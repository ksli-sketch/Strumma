// Strumma (2026)
// © Akumaki
// GPL-3.0 License | Contributors: see git history
// Renders an SVG file to a PNG: node render.js <in.svg> <out.png> <size> <none|squircle|circle>

const { chromium } = require('playwright');
const fs = require('fs');
(async () => {
  const [,, svgPath, outPath, size, mask] = process.argv;
  const svg = fs.readFileSync(svgPath, 'utf8');
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: +size, height: +size }, deviceScaleFactor: 1 });
  const radius = mask === 'circle' ? '50%' : mask === 'squircle' ? '22%' : '0';
  await page.setContent(`<html><body style="margin:0;background:transparent"><div style="width:${size}px;height:${size}px;border-radius:${radius};overflow:hidden">${svg.replace(/width="\d+" height="\d+"/, `width="${size}" height="${size}"`)}</div></body></html>`);
  await page.screenshot({ path: outPath, omitBackground: true, clip: { x: 0, y: 0, width: +size, height: +size } });
  await browser.close();
})();
