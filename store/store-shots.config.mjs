// Play Store screenshots for Torch, rendered with ../../store-shots:
//   node ../store-shots/bin/store-shots.mjs preview store
//   node ../store-shots/bin/store-shots.mjs render store
//
// Raw captures go into screens/ (Pixel 6 Pro, 1080×2340, demo mode):
//   main-on.png        main screen, torch on at about 60%
//   lockscreen.png     controls on the lock screen after holding the power button
//   quick-settings.png quick settings panel with the Torch tile on
//   settings.png       settings screen

// Phone canvas is 1080×1920; layouts size the device in U = 1% of the short side.
const W = 1080;
const U = W / 100;

// Device geometry of the bezel frame (see store-shots src/devices.mjs).
const SCREEN_AR = 1080 / 2340;
const BEZEL = 0.03;
const deviceHeight = (dw) => dw * ((1 - 2 * BEZEL) / SCREEN_AR + 2 * BEZEL);

// Where the flash sits on a Pixel 6 Pro, seen from the front: the left end of the
// camera bar on the back. Fractions of the device's width and height.
const FLASH = { x: 0.2, y: 0.1 };

// Light from the flash: a warm glow centred on the flash, drawn behind the device.
// The slot is the layout's device container, so the position is relative to it.
const GLOW_RADIUS = 1150;
const glow = ({ left, top = 0, dw, strength = 1 }) => {
  const x = left + FLASH.x * dw;
  const y = top + FLASH.y * deviceHeight(dw);
  return `.slot::before {
    content: ""; position: absolute; z-index: -1; pointer-events: none;
    left: ${(x - GLOW_RADIUS).toFixed(0)}px; top: ${(y - GLOW_RADIUS).toFixed(0)}px;
    width: ${2 * GLOW_RADIUS}px; height: ${2 * GLOW_RADIUS}px;
    opacity: ${strength};
    background: radial-gradient(circle closest-side,
      rgba(255, 236, 190, 0.70) 0%,
      rgba(255, 196, 110, 0.42) 18%,
      rgba(240, 150, 60, 0.20) 42%,
      rgba(200, 110, 40, 0.07) 70%,
      transparent 100%);
  }`;
};

// hero-top: device 80U wide, centred, top of the slot.
const heroTop = { left: (W - 80 * U) / 2, dw: 80 * U };
// features with mirror: device 56U wide, 6% of the width off the left edge.
const featuresMirrored = { left: -W * 0.06, dw: 56 * U };

export default {
  app: {
    name: 'Torch',
    tagline: { 'en-US': 'A flashlight you can dim' },
    icon: 'icon.png',
  },
  locales: ['en-US'],
  targets: ['phone'],
  theme: {
    base: 'noir',
    bg: ['#060606', '#0d0c0b', '#151311', '#0a0a0a'],
    accent: '#ffd27a',
  },
  background: { style: 'solid', panorama: false, noise: 0.04 },
  frame: 'bezel',
  text: { align: 'center', eyebrow: 'pill' },
  output: { dir: 'out', format: 'png', structure: 'simple' },

  shots: [
    {
      layout: 'hero-top',
      screen: 'main-on.png',
      title: 'Choose *how bright*\nyour flashlight is',
      subtitle: 'A wide slider with every level your flash supports.',
      css: glow(heroTop),
    },
    {
      layout: 'features',
      mirror: true,
      align: 'right',
      screen: 'lockscreen.png',
      title: 'Hold the\n*power button*',
      features: [
        { icon: 'gesture', title: 'Hold to light', text: 'Turns on at your brightness.' },
        { icon: 'lock', title: 'No unlocking', text: 'The controls open on the lock screen.' },
        { icon: 'zap', title: 'Hold again', text: 'And the light goes off.' },
      ],
      css: glow(featuresMirrored),
    },
    {
      layout: 'hero-top',
      screen: 'quick-settings.png',
      title: 'Brightness in your\n*quick settings*',
      subtitle: 'The tile shows the level and can replace the built-in one.',
      css: glow(heroTop),
    },
    {
      layout: 'hero-top',
      screen: 'settings.png',
      title: 'Remembers your\n*brightness*',
      subtitle: 'And turns itself off when you forget to.',
    },
    {
      layout: 'statement',
      title: 'No ads.\nNo tracking.\n*Just light.*',
      chips: ['No data collected', 'Material You', 'Light & dark theme'],
    },
  ],
};
