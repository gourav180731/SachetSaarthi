import React, { createContext, useContext, useEffect, useState } from "react";

export type ThemeMode = "dark" | "light" | "cyberpunk" | "system";

export type ResolvedTheme = "dark" | "light" | "cyberpunk";

export interface ThemeContextType {
  theme: ThemeMode;
  setTheme: (theme: ThemeMode) => void;
  activeTheme: ResolvedTheme;
  toggleTheme: () => void;
}

const THEME_KEY = "sachetsaarthi_theme";

const ThemeContext = createContext<ThemeContextType>({
  theme: "dark",
  setTheme: () => {},
  activeTheme: "dark",
  toggleTheme: () => {},
});

export const ThemeProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [theme, setThemeState] = useState<ThemeMode>(() => {
    const saved = localStorage.getItem(THEME_KEY) as ThemeMode;
    if (saved === "dark" || saved === "light" || saved === "cyberpunk" || saved === "system") {
      return saved;
    }
    // Backward compatibility with ChitChat key
    const chitchatSaved = localStorage.getItem("chitchat_theme") as ThemeMode;
    if (chitchatSaved === "dark" || chitchatSaved === "light" || chitchatSaved === "cyberpunk" || chitchatSaved === "system") {
      return chitchatSaved;
    }
    return "dark";
  });

  const [resolvedTheme, setResolvedTheme] = useState<ResolvedTheme>("dark");

  const setTheme = (newTheme: ThemeMode) => {
    setThemeState(newTheme);
    localStorage.setItem(THEME_KEY, newTheme);
    localStorage.setItem("chitchat_theme", newTheme);
  };

  const toggleTheme = () => {
    if (resolvedTheme === "dark") setTheme("light");
    else if (resolvedTheme === "light") setTheme("cyberpunk");
    else setTheme("dark");
  };

  useEffect(() => {
    const getSystemTheme = (): ResolvedTheme => {
      return window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches
        ? "dark"
        : "light";
    };

    const applyTheme = () => {
      const active: ResolvedTheme = theme === "system" ? getSystemTheme() : theme;
      setResolvedTheme(active);

      const root = document.documentElement;
      const body = document.body;

      root.classList.remove("dark", "light", "cyberpunk");
      body.classList.remove("dark-theme", "light-theme", "cyberpunk-theme");

      root.setAttribute("data-theme", active);
      body.setAttribute("data-theme", active);

      if (active === "dark") {
        root.classList.add("dark");
        body.classList.add("dark-theme");
      } else if (active === "cyberpunk") {
        root.classList.add("dark", "cyberpunk");
        body.classList.add("cyberpunk-theme");
      } else {
        root.classList.add("light");
        body.classList.add("light-theme");
      }
    };

    applyTheme();

    if (theme === "system" && window.matchMedia) {
      const mediaQuery = window.matchMedia("(prefers-color-scheme: dark)");
      const handleChange = () => applyTheme();
      mediaQuery.addEventListener("change", handleChange);
      return () => mediaQuery.removeEventListener("change", handleChange);
    }
  }, [theme]);

  return (
    <ThemeContext.Provider
      value={{
        theme,
        setTheme,
        activeTheme: resolvedTheme,
        toggleTheme,
      }}
    >
      {children}
    </ThemeContext.Provider>
  );
};

export const useTheme = () => useContext(ThemeContext);
