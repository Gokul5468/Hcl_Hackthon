// Tailwind v4 moves configuration to CSS or keeps it minimal.
// This file is optional in v4 if using CSS configuration, but kept for compatibility if needed.
/** @type {import('tailwindcss').Config} */
export default {
    content: [
        "./index.html",
        "./src/**/*.{js,ts,jsx,tsx}",
    ],
    theme: {
        extend: {},
    },
    plugins: [],
}
