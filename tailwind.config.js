/** Tailwind untuk halaman web MallFood. Build: npx tailwindcss -c tailwind.config.js -i web/tailwind-input.css -o web/style.css --minify */
module.exports = {
  content: ["./web/*.html", "./web/*.js"],
  theme: {
    extend: {
      colors: {
        brand: {
          DEFAULT: "#1F5FD0",
          dark: "#1747A0",
          navy: "#12306B",
          deep: "#0C2350",
          soft: "#E8F0FE"
        },
        ink: "#14171F",
        muted: "#5B6472",
        line: "#E2E6ED",
        canvas: "#F4F6FA"
      },
      fontFamily: {
        sans: ["Inter", "Segoe UI", "system-ui", "-apple-system", "sans-serif"]
      },
      boxShadow: {
        card: "0 2px 10px rgba(16,23,42,.06)",
        float: "0 18px 50px rgba(16,23,42,.14)"
      },
      borderRadius: {
        xl2: "1.25rem"
      }
    }
  },
  plugins: []
};
