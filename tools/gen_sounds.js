// Synthesizes the CardGames sound set: a deliberately subtle one — soft felt ticks, light swishes,
// a gentle chime. 16-bit PCM mono 44.1kHz WAVs into the directory given (core/ui/src/main/res/raw),
// with conservative peaks so they sit under other audio politely. Deterministic — regenerating
// gives identical files.
//
//   node tools/gen_sounds.js core/ui/src/main/res/raw
const fs = require("fs");
const path = require("path");

const SR = 44100;
const outDir = process.argv[2];
if (!outDir) {
  console.error("usage: node tools/gen_sounds.js <out dir>");
  process.exit(1);
}

function writeWav(name, samples) {
  const n = samples.length;
  const data = Buffer.alloc(n * 2);
  for (let i = 0; i < n; i++) {
    const v = Math.max(-1, Math.min(1, samples[i]));
    data.writeInt16LE(Math.round(v * 32767), i * 2);
  }
  const header = Buffer.alloc(44);
  header.write("RIFF", 0);
  header.writeUInt32LE(36 + data.length, 4);
  header.write("WAVE", 8);
  header.write("fmt ", 12);
  header.writeUInt32LE(16, 16); // PCM chunk size
  header.writeUInt16LE(1, 20); // PCM
  header.writeUInt16LE(1, 22); // mono
  header.writeUInt32LE(SR, 24);
  header.writeUInt32LE(SR * 2, 28); // byte rate
  header.writeUInt16LE(2, 32); // block align
  header.writeUInt16LE(16, 34); // bits
  header.write("data", 36);
  header.writeUInt32LE(data.length, 40);
  fs.writeFileSync(path.join(outDir, name), Buffer.concat([header, data]));
  console.log(`${name}: ${(header.length + data.length) / 1024 | 0} KB, ${(n / SR * 1000) | 0} ms`);
}

const sec = (ms) => Math.round((ms / 1000) * SR);

// Deterministic noise so regenerating gives identical files.
let seed = 0x2F6E2B1;
function rand() {
  seed = (seed * 1103515245 + 12345) & 0x7fffffff;
  return seed / 0x40000000 - 1;
}

function lowpass(samples, passes) {
  let out = samples;
  for (let p = 0; p < passes; p++) {
    const next = new Array(out.length).fill(0);
    let acc = 0;
    for (let i = 0; i < out.length; i++) {
      acc += (out[i] - acc) * 0.25;
      next[i] = acc;
    }
    out = next;
  }
  return out;
}

// A soft, felt-damped tick: tiny noise transient + a low sine "thump".
function tick({ ms, freq, noiseAmt, gain }) {
  const n = sec(ms);
  const out = new Array(n).fill(0);
  const noise = lowpass(Array.from({ length: n }, rand), 2);
  for (let i = 0; i < n; i++) {
    const t = i / SR;
    const env = Math.exp(-t * (1000 / (ms * 0.25)));
    const body = Math.sin(2 * Math.PI * freq * t) * 0.7;
    out[i] = gain * env * (body + noise[i] * noiseAmt);
  }
  return out;
}

// A quiet swish: shaped, lowpassed noise.
function swish({ ms, gain, passes }) {
  const n = sec(ms);
  const noise = lowpass(Array.from({ length: n }, rand), passes);
  const out = new Array(n).fill(0);
  for (let i = 0; i < n; i++) {
    const x = i / n;
    const env = Math.pow(Math.sin(Math.PI * x), 2);
    out[i] = gain * env * noise[i];
  }
  return out;
}

function mixAt(target, source, atMs) {
  const off = sec(atMs);
  for (let i = 0; i < source.length; i++) {
    if (off + i < target.length) target[off + i] += source[i];
  }
}

// card_place — soft felt tick (card lands on a pile)
writeWav("card_place.wav", tick({ ms: 60, freq: 180, noiseAmt: 0.5, gain: 0.38 }));

// card_flip — slightly brighter snap (face-down card turns over)
writeWav("card_flip.wav", tick({ ms: 55, freq: 320, noiseAmt: 0.8, gain: 0.34 }));

// card_deal — one short swish (stock deal)
writeWav("card_deal.wav", swish({ ms: 110, gain: 0.30, passes: 3 }));

// shuffle — three overlapping swishes (new deal / recycle)
{
  const total = new Array(sec(420)).fill(0);
  mixAt(total, swish({ ms: 140, gain: 0.26, passes: 3 }), 0);
  mixAt(total, swish({ ms: 130, gain: 0.30, passes: 2 }), 130);
  mixAt(total, swish({ ms: 150, gain: 0.24, passes: 3 }), 250);
  writeWav("shuffle.wav", total);
}

// knock — two firm low-frequency raps (gin rummy: literally knocking on the table)
{
  const total = new Array(sec(260)).fill(0);
  const rap = tick({ ms: 90, freq: 95, noiseAmt: 0.6, gain: 0.5 });
  mixAt(total, rap, 0);
  mixAt(total, rap, 130);
  writeWav("knock.wav", total);
}

// win — gentle three-note arpeggio (C5 E5 G5), soft sine with a hint of octave
const note = (freq, ms) => {
  const n = sec(ms);
  const out = new Array(n).fill(0);
  for (let i = 0; i < n; i++) {
    const t = i / SR;
    const env = Math.exp(-t * 6) * Math.min(1, t * 200);
    out[i] = 0.22 * env * (Math.sin(2 * Math.PI * freq * t) + 0.25 * Math.sin(4 * Math.PI * freq * t));
  }
  return out;
};
function arpeggio(leadMs) {
  const total = new Array(sec(leadMs + 750)).fill(0);
  mixAt(total, note(523.25, 400), leadMs);
  mixAt(total, note(659.25, 400), leadMs + 140);
  mixAt(total, note(783.99, 500), leadMs + 280);
  return total;
}
writeWav("win.wav", arpeggio(0));

// hand_won — winning a gin hand: the same arpeggio after a beat of silence, since it plays together
// with the knock and should follow the knock's two raps.
writeWav("hand_won.wav", arpeggio(300));
