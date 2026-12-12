// Play Store screenshots for Torch, rendered with ../../store-shots:
//   node ../store-shots/bin/store-shots.mjs preview store
//   node ../store-shots/bin/store-shots.mjs render store
//
// Raw captures go into screens/ (Pixel 6 Pro, 1080×2340, demo mode):
//   main-on.png        main screen, torch on at about 60%
//   lockscreen.png     controls on the lock screen after holding the power button
//   quick-settings.png quick settings panel with the Torch tile on
//   settings.png       settings screen
// German captures (system language German) go into screens/de-DE/ with the same names.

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

// Feature graphic (1024×500): the same warm glow, drawn on the canvas at (x, y).
const fgGlow = (x, y, r = 460) => `.canvas::after {
  content: ""; position: absolute; z-index: -2; pointer-events: none;
  left: ${x - r}px; top: ${y - r}px; width: ${2 * r}px; height: ${2 * r}px;
  background: radial-gradient(circle closest-side,
    rgba(255, 236, 190, 0.55) 0%,
    rgba(255, 196, 110, 0.32) 18%,
    rgba(240, 150, 60, 0.15) 42%,
    rgba(200, 110, 40, 0.05) 70%,
    transparent 100%);
}`;

// hero-top: device 80U wide, centred, top of the slot.
const heroTop = { left: (W - 80 * U) / 2, dw: 80 * U };
// features with mirror: device 56U wide, 6% of the width off the left edge.
const featuresMirrored = { left: -W * 0.06, dw: 56 * U };

export default {
  app: {
    name: 'Torch',
    tagline: { 'en-US': 'A flashlight you can dim', 'de-DE': 'Eine Taschenlampe, die du dimmen kannst' },
    icon: 'icon.png',
  },
  locales: ['en-US', 'de-DE'],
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
      title: {
        'en-US': 'Choose *how bright*\nyour flashlight is',
        'de-DE': 'Stell ein, *wie hell*\ndeine Taschenlampe ist',
      },
      subtitle: {
        'en-US': 'A wide slider with every level your flash supports.',
        'de-DE': 'Ein breiter Regler mit jeder Stufe, die dein Blitz kann.',
      },
      css: glow(heroTop),
    },
    {
      layout: 'features',
      mirror: true,
      align: 'right',
      screen: 'lockscreen.png',
      title: { 'en-US': 'Hold the\n*power button*', 'de-DE': 'Halte die\n*Ein/Aus-Taste*' },
      features: [
        {
          icon: 'gesture',
          title: { 'en-US': 'Hold to light', 'de-DE': 'Halten für Licht' },
          text: { 'en-US': 'Turns on at your brightness.', 'de-DE': 'Geht mit deiner Helligkeit an.' },
        },
        {
          icon: 'lock',
          title: { 'en-US': 'No unlocking', 'de-DE': 'Ohne Entsperren' },
          text: {
            'en-US': 'The controls open on the lock screen.',
            'de-DE': 'Die Regler öffnen sich auf dem Sperrbildschirm.',
          },
        },
        {
          icon: 'zap',
          title: { 'en-US': 'Hold again', 'de-DE': 'Nochmal halten' },
          text: { 'en-US': 'And the light goes off.', 'de-DE': 'Und das Licht geht aus.' },
        },
      ],
      css: glow(featuresMirrored),
    },
    {
      layout: 'hero-top',
      screen: 'quick-settings.png',
      title: {
        'en-US': 'Brightness in your\n*quick settings*',
        'de-DE': 'Helligkeit in den\n*Schnelleinstellungen*',
      },
      subtitle: {
        'en-US': 'The tile shows the level and can replace the built-in one.',
        'de-DE': 'Die Kachel zeigt die Stufe und kann die eingebaute ersetzen.',
      },
      css: glow(heroTop),
    },
    {
      layout: 'hero-top',
      screen: 'settings.png',
      title: { 'en-US': 'Remembers your\n*brightness*', 'de-DE': 'Merkt sich deine\n*Helligkeit*' },
      subtitle: {
        'en-US': 'And turns itself off when you forget to.',
        'de-DE': 'Und schaltet sich aus, wenn du es vergisst.',
      },
    },
    {
      layout: 'statement',
      title: {
        'en-US': 'No ads.\nNo tracking.\n*Just light.*',
        'de-DE': 'Keine Werbung.\nKein Tracking.\n*Nur Licht.*',
      },
      chips: [
        { 'en-US': 'No data collected', 'de-DE': 'Keine Daten erfasst' },
        'Material You',
        { 'en-US': 'Light & dark theme', 'de-DE': 'Helles & dunkles Design' },
      ],
    },
  ],

  // Several variants to compare; the chosen one stays.
  featureGraphic: [
    { layout: 'fg-split', screens: ['main-on.png'], css: fgGlow(724, 120) },
    { layout: 'fg-split', screens: ['main-on.png', 'quick-settings.png'], css: fgGlow(650, 110) },
    { layout: 'fg-type', css: fgGlow(375, 230, 380) },
    { layout: 'fg-center', screens: ['main-on.png', 'lockscreen.png'] },
  ],
};
