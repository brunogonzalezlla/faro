// Draws the Faro mark (framed sparkle with a soft halo) and the wordmark on a canvas.
// Geometry matches app/src/main/res/drawable/ic_faro_glyph.xml (100-unit box).
const FARO = {
  frame: "M27 72 H24 A8 8 0 0 1 16 64 V32 A12 12 0 0 1 28 20 H72 A12 12 0 0 1 84 32 V64 A8 8 0 0 1 76 72 H73",
  star: "M0 -26 Q3 -3 26 0 Q3 3 0 26 Q-3 3 -26 0 Q-3 -3 0 -26Z",
  white: "#F5F5F7", amber: "#F5B942", top: "#0B1222", bottom: "#1B2740",
};

function faroBackground(x, w, h) {
  const g = x.createLinearGradient(0, 0, 0, h);
  g.addColorStop(0, FARO.top); g.addColorStop(1, FARO.bottom);
  x.fillStyle = g; x.fillRect(0, 0, w, h);
}

// size: edge of the 100-unit box in px; (cx, cy): centre of the mark's visible box
function faroMark(x, size, cx, cy) {
  x.save();
  x.translate(cx - 0.5 * size, cy - 0.545 * size);   // visible box is x 13.5..86.5, y 20..89
  x.scale(size / 100, size / 100);
  const h = x.createRadialGradient(50, 72, 0, 50, 72, 24);
  h.addColorStop(0, "rgba(245,185,66,.3)"); h.addColorStop(.45, "rgba(245,185,66,.135)"); h.addColorStop(1, "rgba(245,185,66,0)");
  x.fillStyle = h; x.beginPath(); x.arc(50, 72, 24, 0, Math.PI * 2); x.fill();
  x.strokeStyle = FARO.white; x.lineWidth = 5; x.lineCap = "round"; x.lineJoin = "round";
  x.stroke(new Path2D(FARO.frame));
  x.translate(50, 72); x.scale(.66, .66); x.fillStyle = FARO.amber; x.fill(new Path2D(FARO.star));
  x.restore();
}

// Mark and "Faro" side by side, centred as a group on (cx, cy); text centred on the mark
function faroLockup(x, markSize, fontPx, cx, cy) {
  x.font = `400 ${fontPx}px "Outfit"`;
  const m = x.measureText("Faro");
  const tw = m.actualBoundingBoxRight - m.actualBoundingBoxLeft;
  const mw = 0.73 * markSize, gap = 0.148 * markSize;
  const left = cx - (mw + gap + tw) / 2;
  faroMark(x, markSize, left + mw / 2, cy);
  x.fillStyle = FARO.white; x.textBaseline = "alphabetic";
  x.fillText("Faro", left + mw + gap - m.actualBoundingBoxLeft, cy + m.actualBoundingBoxAscent / 2);
}
