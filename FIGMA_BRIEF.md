# Laser Dodge – Figma AI Design Brief

---

## 1. Art Style & Color Palette

**Laser Dodge** employs a **bold, flat-design aesthetic with neon accents** to emphasize the arcade reflex-action genre. The visual language is clean and geometric, with minimal skeuomorphism and high contrast to ensure rapid readability during fast-paced gameplay. Primary colors are **#1A1A2E** (deep navy-black, dominant background), **#00D9FF** (electric cyan, primary lasers and UI accents), and **#FF006E** (hot magenta, secondary accents and danger highlights). Accent colors include **#00F5FF** (bright cyan glow) and **#FFB703** (warm amber for energy/currency indicators). Typography uses **bold, geometric sans-serif fonts** (Roboto Bold, Rajdhani Bold) at high weights to command attention; UI text leans toward all-caps for arcade authenticity, while body copy uses sentence case for clarity. The overall mood is energetic, futuristic, and high-stakes—evoking 1980s arcade cabinets filtered through a cyberpunk lens.

---

## 2. App Icon — icon_512.png (512×512px)

**Background**: Radial gradient from **#0F0F23** (darkest navy, center) radiating outward to **#1A1A2E** (deep navy) at edges, with a subtle diagonal scan-line overlay texture at 8% opacity to evoke CRT monitor authenticity.

**Central Symbol**: A stylized character silhouette (stick-figure style, simplified) positioned dead-center in a bright **#00D9FF** cyan circular shield. Three laser beams in **#FF006E** magenta streak diagonally across the shield from upper-left, upper-right, and bottom-center, frozen mid-motion with motion blur trails. The character inside the shield extends one arm outward in a confident "dodge" posture.

**Glow & Shadow Effects**: The cyan shield features a glowing outer ring (2px spread, **#00F5FF** at 60% opacity) creating a neon-tube effect. A subtle drop shadow (8px blur, **#000000** at 40% opacity) sits beneath the shield for depth. The laser beams have thin glow halos (**#FF006E** at 50% opacity) to reinforce energy and movement.

**Overall Mood**: Instantaneously conveys "reflex action + laser dodge" through high contrast, motion, and neon energy; reads clearly at 192px (home screen) and 512px (Play Store listing).

---

## 3. Backgrounds (480×854 portrait)

**Distinct Zones Identified**:
1. Main Menu / Title Screen (neutral sci-fi aesthetic)
2. Lab Arena (clinical, sterile laboratory environment)
3. Space Station Arena (metallic, cosmic environment)
4. Cyber Grid Arena (digital, grid-based cyberpunk environment)

**Background Files**:
- backgrounds/bg_main.png
- backgrounds/bg_lab.png
- backgrounds/bg_space_station.png
- backgrounds/bg_cyber_grid.png

---

### backgrounds/bg_main.png (480×854)

A layered, atmospheric sci-fi void backdrop dominates this title-screen background. The lower half features a **#1A1A2E** solid deep navy foundation, while the upper half transitions into a subtle radial gradient centered at coordinates (240, 250), blending **#1A1A2E** → **#2D2D44** → **#1A1A2E**. Scattered across the entire canvas are 80–100 small dots (1–3px diameter, **#00D9FF** at varying 20–60% opacity) representing distant stars and space particles; they cluster more densely toward the upper-third to suggest depth. Two horizontal scan-line patterns (1px height, **#00F5FF** at 3% opacity) run across at y-positions 200 and 600, mimicking old CRT monitors. A soft diagonal lens-flare gradient (**#FF006E** at 8% opacity, 120px spread) sits in the upper-right corner, suggesting distant cosmic energy. The overall mood is calm, welcoming, and mysterious—establishing the game's high-tech sci-fi universe without visual noise.

---

### backgrounds/bg_lab.png (480×854)

A sterile, industrial laboratory environment with **#0D1B2A** (dark blue-gray) as the dominant field. The background is bisected by a faint vertical centerline (1.5px, **#00D9FF** at 15% opacity) running top-to-bottom, symbolizing the player's spawn position. A grid of 8×12 subtle tiles (each ~60px) overlays the canvas in **#1A3A52** (slightly lighter blue-gray), creating a clinical, modular aesthetic. Two glowing circular icons—stylized test-tubes or flasks—appear at (100, 150) and (380, 700), rendered as 40px circles in **#00D9FF** with 8px glow halos (**#00F5FF** at 40% opacity). Horizontal accent bars in **#FF006E** (2px height, 60% opacity) sit at y-positions 100 and 750, framing the arena zone. Three small corner details—geometric corner brackets in **#00D9FF** (12px × 12px, 30% opacity)—appear at top-left, top-right, and bottom-center, reinforcing the "arena boundary" concept. The overall mood is cold, precise, clinical—appropriate for a controlled laboratory setting where lasers originate from calibrated emitters.

---

### backgrounds/bg_space_station.png (480×854)

A vast, open cosmic void with metallic space-station infrastructure. The dominant color is **#0A0E27** (near-black navy), representing the vacuum of space. A horizontal band of **#1A3A52** (metallic blue-gray, 80px height) positioned at y-coordinate 300 represents a distant space-station hull or orbital ring, with 5 small circular window cutouts (8px diameter, **#00D9FF** at 50% opacity) spaced evenly across it. The upper half (sky/space) is peppered with 120+ small stars (1–2px, **#FFFFFF** at 40–70% opacity) distributed organically with denser clustering toward the corners to suggest a three-dimensional depth. A faint nebula cloud effect in **#FF006E** (radial gradient, 150px diameter, 12% opacity) floats at coordinates (420, 200), adding cosmic color without overwhelming the dark theme. A thin horizontal scan-line pattern (**#00F5FF** at 2% opacity) repeats every 8px vertically, suggesting a retro space-station aesthetic. Two small diagonal light-shafts (**#00D9FF** to transparent, 30% opacity, 40px width) emanate from the top-left and top-right corners, implying distant stars or station lighting. The overall mood is vast, cold, and foreboding—evoking the isolating danger of laser fire in the vacuum of space.

---

### backgrounds/bg_cyber_grid.png (480×854)

A digital, neon-saturated cyberpunk grid environment with **#0F0F1E** (darkest navy-black) as the base. A full-canvas isometric grid pattern fills the space: horizontal lines in **#00D9FF** (1px, 20% opacity) spaced 32px apart vertically; diagonal lines in **#FF006E** (1px, 15% opacity) at 45-degree angles spaced 48px apart, creating a perspective illusion suggesting the arena floor recedes into the distance. A central vertical dividing line in **#00F5FF** (2px, 40% opacity) runs from top to bottom at x-coordinate 240, marking player center. Four quadrant markers—small diamond shapes (12px × 12px, **#FF006E** stroked outline, 2px, 50% opacity)—appear at (100, 150), (380, 150), (100, 700), (380, 700), suggesting tactical quadrants. A faint pulsing glow effect radiates outward from the center in concentric circles (**#00D9FF** to transparent, 6–8 circles, 20% opacity each) spaced 60px apart, creating a sonar/radar aesthetic. Small floating data-fragment shapes (3–5px geometric pieces in **#00D9FF**, scattered 30+ instances at 30% opacity) drift subtly across the background, reinforcing a digital environment. The overall mood is hyper-technological, aggressive, and disorienting—perfect for the fastest, most intense laser patterns in the game.

---

## 4. UI Screens (480×854 portrait)

### main_menu.png (480×854)

Uses **backgrounds/bg_main.png**. The title "LASER DODGE" is positioned at the top-center (y ≈ 80) in **#00D9FF** cyan, rendered in Rajdhani Bold 72px, all-caps, with a thin **#FF006E** magenta drop-shadow (2px offset, 4px blur). A subtitle "SURVIVE THE BEAMS" sits 20px below the title in **#00F5FF** bright cyan, Roboto Bold 14px, slightly smaller. The primary action button "PLAY" is centered horizontally at y ≈ 320, large and prominent (120px wide, 50px tall), with a **#00D9FF** cyan background and **#0F0F23** dark text. Three icon-style quick-access buttons align horizontally at y ≈ 420, center-aligned: "HOW TO PLAY" (left), "SHOP" (center), "LEADERBOARD" (right), each 70px wide, with **#FF006E** magenta backgrounds and white text (Roboto Bold 11px). A "SETTINGS" button (gear icon concept + text) sits at bottom-right (x ≈ 410, y ≈ 800), 60px square, **#1A3A52** dark blue-gray background. The entire screen has a subtle animated shimmer effect (suggested via a light overlay texture at 5% opacity). Bottom-left corner displays "v1.0" in **#00F5FF** 10px text for version clarity.

---

### arena_select.png (480×854)

Uses **backgrounds/bg_main.png** but with reduced star opacity (50% of original) to focus attention on UI elements. The header "SELECT ARENA" is positioned at top-center (y ≈ 60) in **#00D9FF** cyan, Rajdhani Bold 48px, all-caps. Three arena selection cards are stacked vertically, evenly spaced at y ≈ 200, 400, 600, each 340px wide and 120px tall, centered horizontally. **Card 1 (Lab)**: Left-aligned text "LAB" in **#00D9FF** (Rajdhani Bold 32px), subtitle "Moderate Patterns" in white (Roboto 12px, 70% opacity), right side features a small circular lab icon preview in **#00D9FF**. Background is **#1A3A52** dark blue-gray with a 2px **#00F5FF** border. **Card 2 (Space Station)**: Identical layout, "SPACE STATION" text in **#00D9FF**, subtitle "Fast Patterns", cosmic icon preview, same border treatment. **Card 3 (Cyber Grid)**: "CYBER GRID" text in **#00D9FF**, subtitle "Complex Patterns", digital grid icon preview, same styling. Each card has a subtle hover-state indicator (inner glow effect suggested visually at 10% opacity). A "BACK" button (text only, **#FF006E** 14px) is positioned at bottom-left (x ≈ 20, y ≈ 820).

---

### game_lab.png (480×854)

Uses **backgrounds/bg_lab.png** as the arena environment. At the top-left, a "SCORE" label (**#00F5FF** 11px, Roboto Bold) sits above a large score display (e.g., "12450" in **#00D9FF**, Rajdhani Bold 28px). Directly to the right at the same vertical level (y ≈ 20–50), an "ENERGY" label (**#00F5FF** 11px) appears above the current energy balance (e.g., "480" in **#FFB703** amber, Rajdhani Bold 24px). A circular crosshair or target reticle (40px diameter, **#00D9FF** stroke at 2px, 60% opacity) is centered on the canvas (x ≈ 240, y ≈ 427) to indicate the player's spawn zone; the actual character sprite occupies this center zone during gameplay. No visible buttons on-screen during active play—only HUD text. A thin **#FF006E** health or safety indicator bar may appear at the bottom (optional, reserved for future use). At the absolute bottom-center, a small label "SWIPE TO DODGE" (**#00F5FF** 12px, Roboto, 50% opacity) provides player guidance during the first 3–5 seconds of gameplay, then fades.

---

### game_space_station.png (480×854)

Uses **backgrounds/bg_space_station.png** as the arena environment. Identical HUD layout as **game_lab.png**: "SCORE" label and value at top-left (**#00D9FF** score display), "ENERGY" label and value to the right (**#FFB703** amber energy display). The central crosshair reticle (40px diameter, **#00D9FF** stroke, 60% opacity) marks the player spawn zone. Given the space theme, a subtle secondary indicator—a concentric circular pulse animation (3 rings expanding outward, **#00F5FF** to transparent, 20% opacity)—surrounds the crosshair, suggesting radar or distance measurement. The same "SWIPE TO DODGE" guidance text appears bottom-center, fading after 5 seconds. No other on-screen buttons during play.

---

### game_cyber_grid.png (480×854)

Uses **backgrounds/bg_cyber_grid.png** as the arena environment. HUD positioning mirrors the previous game screens: "SCORE" (top-left, **#00D9FF**) and "ENERGY" (top-right, **#FFB703**) labels with their respective values in large, bold fonts. The central player zone is marked by a larger, more elaborate reticle—a digital targeting crosshair (50px × 50px, **#FF006E** outline, 2px stroke, with four small corner brackets in **#00D9FF**) at canvas center (x ≈ 240, y ≈ 427). An optional pulsing sonar-wave effect (**#00D9FF** to transparent, expanding circles, 15% opacity, 100px max radius) may animate around the crosshair to reinforce the cyber-grid aesthetic. The "SWIPE TO DODGE" guidance appears bottom-center in **#00F5FF**, 12px Roboto, fading after 5 seconds. No other buttons visible during active play.

---

### game_over.png (480×854)

Uses **backgrounds/bg_main.png** with a semi-transparent dark overlay (**#000000** at 60% opacity) covering the entire canvas to darken and focus attention on the results panel. A centered results panel (380px wide, 480px tall, positioned at y ≈ 187) features a **#1A3A52** dark blue-gray background with a 3px **#00D9FF** border and rounded corners (12px radius, suggested visually). The header "GAME OVER" is positioned at the top-center of the panel in **#FF006E** magenta, Rajdhani Bold 44px, all-caps. Below (20px gap), a "FINAL SCORE" label (**#00F5FF** 14px, Roboto Bold) appears above the large score display (e.g., "45230" in **#00D9FF**, Rajdhani Bold 40px, centered). A secondary stat line reads "ENERGY EARNED: +360" (**#FFB703** amber, Roboto Bold 16px) below the score. Two action buttons align horizontally at the panel's bottom (y ≈ 600): "RETRY" (left, 140px wide, **#00D9FF** cyan background, dark text) and "MENU" (right, 140px wide, **#FF006E** magenta background, white text). Both buttons use Roboto Bold 14px, all-caps. Optional leaderboard rank feedback ("YOU RANKED #7!") may appear in smaller text (**#FFB703**, 12px) if applicable, positioned above the action buttons.

---

### leaderboard.png (480×854)

Uses **backgrounds/bg_main.png**. The header "LEADERBOARD" is positioned at top-center (y ≈ 50) in **#00D9FF** cyan, Rajdhani Bold 44px, all-caps. A subtitle "TOP 10 ALL-TIME" sits directly below in **#00F5FF** (Roboto 12px, 70% opacity). A vertical list of 10 ranking entries begins at y ≈ 130 and extends downward, each entry 60px tall. Each entry follows this layout: **Rank number** (left-aligned, e.g., "1", **#FF006E** magenta, Rajdhani Bold 20px, 20px from left edge) | **Player name** (center-left, e.g., "ALEX", **#00D9FF** cyan, Roboto Bold 14px) | **Score value** (right-aligned, e.g., "98420", **#FFB703** amber, Roboto Bold 14px, 20px from right edge). Alternating row background colors subtly distinguish entries: odd rows (**#1A1A2E** base), even rows (**#2D2D44** slightly lighter). A thin **#00D9FF** separator line (1px, 50% opacity) divides each entry. The player's own rank (if in top 10) is highlighted with a **#FF006E** left-side accent bar (4px wide, full row height). A "BACK" button (text only, **#FF006E** 14px, Roboto Bold) is positioned at bottom-left (x ≈ 20, y ≈ 820).

---

### shop.png (480×854)

Uses **backgrounds/bg_main.png**. The header "COSMETIC SHOP" is positioned at top-center (y ≈ 40) in **#00D9FF** cyan, Rajdhani Bold 40px, all-caps. A "BALANCE: 1,240 ENERGY" indicator sits directly below (y ≈ 85) in **#FFB703** amber, Roboto Bold 14px, centered. A grid of 6 cosmetic skin cards arranges in two columns (3 rows) beginning at y ≈ 120. Each card is 180px wide × 200px tall, with a **#1A3A52** dark blue-gray background, 2px **#00D9FF** border, and 8px rounded corners. **Card Layout**: A preview area (160px × 120px) at the top displays a small character silhouette or costume preview icon in the relevant color (**#00D9FF**, **#FF006E**, **#FFB703**, etc.). Below the preview, the skin name (e.g., "NEON BLUE", **#00D9FF**, Roboto Bold 12px) is center-aligned, followed by the energy cost (e.g., "350 E", **#FFB703**, Roboto 11px) and an action button ("BUY" or "EQUIP", depending on ownership status). Purchased/equipped skins show a small **#00F5FF** checkmark icon (12px) in the top-right corner of the card. Locked or un-affordable skins display a muted appearance (60% opacity) with a "LOCKED" label. A "BACK" button is positioned at bottom-left (x ≈ 20, y ≈ 820).

---

### settings.png (480×854)

Uses **backgrounds/bg_main.png**. The header "SETTINGS" is positioned at top-center (y ≈ 50) in **#00D9FF** cyan, Rajdhani Bold 40px, all-caps. A vertical list of toggle and button options begins at y ≈ 130, left-aligned at x ≈ 40, each option row 60px tall. **Option 1 (Sound)**: Label "SOUND" (**#00F5FF**, Roboto Bold 14px) on the left; a toggle switch (40px wide, **#00D9FF** on-state or **#1A3A52** off-state) on the right (x ≈ 420). **Option 2 (Music)**: Identical layout, "MUSIC" label, toggle switch. **Option 3 (Difficulty)**: Label "DIFFICULTY" (**#00F5FF**, Roboto Bold 14px); a dropdown or multi-state selector showing current level (e.g., "NORMAL", **#00D9FF**, Roboto 12px) on the right. **Option 4 (Reset Data)**: A button-style row reading "RESET ALL DATA" (**#FF006E**, Roboto Bold 14px, left-aligned), with a "CONFIRM?" action sub-button or confirmation prompt that appears on tap (x ≈ 380). **Option 5 (Credits)**: A button-style row reading "CREDITS" (**#00F5FF**, Roboto Bold 14px, left-aligned), triggering a credits overlay on tap. Subtle divider lines (**#00D9FF**, 1px, 20% opacity) separate each option row. A "BACK" button is positioned at bottom-left (x ≈ 20, y ≈ 820).

---

### how_to_play.png (480×854)

Uses **backgrounds/bg_main.png**. The header "HOW TO PLAY" is positioned at top-center (y ≈ 40) in **#00D9FF** cyan, Rajdhani Bold 40px, all-caps. A series of three instructional panels stack vertically, beginning at y ≈ 120, each 340px wide, 150px tall, centered horizontally. **Panel 1 (Objective)**: A small circle icon in the canvas center (30px diameter, **#00D9FF** stroke) represents the player character. Surrounding it, three stylized laser beams (thin diagonal lines in **#FF006E**, angled inward) converge toward the player, illustrating incoming danger. Below the icon, text reads: "YOU are in the center. LASERS fire from edges. SURVIVE as long as possible." (**#00F5FF**, Roboto 12px, left-aligned within the panel). **Panel 2 (Swipe Mechanic)**: A hand icon (simplified, **#00D9FF**) positioned at the left side of the panel, mid-height, with a curved arrow (**#FF006E**, 2px stroke) emanating from the fingertip, pointing diagonally upward-right. To the right of the icon, text explains: "SWIPE your finger in any direction. Your character DASHES away from lasers." (**#00F5FF**, Roboto 12px). **Panel 3 (Scoring)**: A small trophy or star icon (**#FFB703** amber, 30px) sits center-top of the panel. Below, text states: "Each second survived = points. Earn ENERGY to unlock cosmetic skins in the SHOP." (**#00F5FF**, Roboto 12px, center-aligned). Each panel has a subtle **#1A3A52** background (20% opacity) to visually separate it. A "BACK" button is positioned at bottom-left (x ≈ 20, y ≈ 820).

---

## 5. Export Checklist

- backgrounds/bg_main.png (480×854)
- backgrounds/bg_lab.png (480×854)
- backgrounds/bg_space_station.png (480×854)
- backgrounds/bg_cyber_grid.png (480×854)
- ui/main_menu.png (480×854)
- ui/arena_select.png (480×854)
- ui/game_lab.png (480×854)
- ui/game_space_station.png (480×854)
- ui/game_cyber_grid.png (480×854)
- ui/game_over.png (480×854)
- ui/leaderboard.png (480×854)
- ui/shop.png (480×854)
- ui/settings.png (480×854)
- ui/how_to_play.png (480×854)
- ui/icon_512.png (512×512)

**Total Assets: 15 files**
