/** Palette: ink-blue chrome, chalk work area, teal for actions, marker-yellow for "happening now". */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        ink: { DEFAULT: '#17233B', soft: '#24345A', line: '#33466F' },
        chalk: '#F3F5F7',
        teal: { DEFAULT: '#0F8B8D', dark: '#0B6F71' },
        marker: '#F2B705',
        alarm: '#C8423B',
        moss: '#2F7D4F',
      },
      fontFamily: { sans: ['Manrope', 'system-ui', 'Segoe UI', 'sans-serif'] },
      borderRadius: { DEFAULT: '6px' },
    },
  },
  plugins: [],
}
