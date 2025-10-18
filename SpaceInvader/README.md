# 🛸 Space Invaders (Java Swing)
**SpaceInvaders** is a small Java Swing implementation of the classic Space Invaders–style arcade game.  
This README explains how to build and run the game, key gameplay features, and the implementation of the animated **“Game Over”** effect (fade-in + pop + pulsate), including optional sound effects.  

## 🧩 Overview

This project demonstrates:

- Basic 2D game design in **Java Swing / AWT**  
- Real-time rendering using `paintComponent()`  
- Game state management (player, aliens, bullets, score)  
- Simple animation logic via `javax.swing.Timer`  
- A polished **Game Over** animation sequence  

## 🚀 Features

- 👨‍🚀 Player ship: left/right movement and shooting  
- 👾 Multiple alien rows and columns that move horizontally and descend  
- 💥 Bullet–alien collision detection and scoring  
- 🔁 Level increase after clearing all aliens  
- 🔄 Restart the game by pressing any key after Game Over  
- ✨ **Animated “Game Over”** screen:
  - Smooth fade-in  
  - Pop / overshoot scaling effect  
  - Gentle pulsating while waiting for player input  
- 🔊 **Optional Game Over sound**  

## 📁 Files / Resources

| File | Purpose |
|------|---------|
| `SpaceInvaders.java` | Main game panel and logic |
| `ship.png`, `alien.png`, `alien-cyan.png`, `alien-magenta.png`, `alien-yellow.png` | Sprite images for player and aliens |
| `gameover.wav` *(optional)* | Sound effect for Game Over |
| `App.java` | Small bootstrap frame to launch the game |
| *(optional)* build / IDE project files | To compile easily in VS Code, IntelliJ, etc. |

🗂️ Place the `.png` and `.wav` assets in the **same folder/package** as the `.java` files.  

```java
getClass().getResource("./ship.png")
getClass().getResource("./gameover.wav")

🎮 Controls
Key	Action
←	Move left
→	Move right
Space	Shoot bullet
Any key (after Game Over)	Restart the game

💫 Game Over Animation & Sound — Implementation Details
The animated “Game Over” effect enhances polish and feedback at the end of a session.
It is handled by a separate Swing Timer independent of the main game loop.

Key Fields:

Field	Description
boolean gameOver	Whether the game has ended
float gameOverAlpha	Fade-in transparency (0 → 1)
float gameOverScale	Text scaling for pop/pulsate
long gameOverStartTime	Reference for sine-wave animation
Timer gameOverTimer	Timer that updates animation frames
Clip gameOverClip	Optional sound clip for Game Over

Sound Setup
Add a gameover.wav file to the same folder/package as SpaceInvaders.java.

Load the clip in triggerGameOver() using:

try {
    AudioInputStream audioStream = AudioSystem.getAudioInputStream(getClass().getResource("./gameover.wav"));
    Clip clip = AudioSystem.getClip();
    clip.open(audioStream);
    clip.start();
} catch (Exception e) {
    System.err.println("Audio resource not found: ./gameover.wav");
}
The sound will play once when Game Over is triggered.

Flow:
When the player loses, triggerGameOver() runs.
Sets gameOver = true, gameOverAlpha = 0f, gameOverScale = 0.75f.
Stops the main gameLoop.
Starts gameOverTimer (30 ms ticks) for animation.
If a valid gameover.wav exists, it plays once at the start.
Press any key to reset the game and stop the animation timer.

🎨 Customization Tips
Effect	Adjustable Variable	Suggested Range
Fade speed	gameOverAlpha += 0.04f	0.02 – 0.08
Pop intensity	Overshoot target (1.12f)	1.05 – 1.2
Pulse amplitude	0.04 * sin(t)	0.02 – 0.06
Pulse speed	Denominator in 350.0	200 – 500 ms
Frame rate	Timer delay (30 ms)	15 – 50 ms

💡 Extension Ideas
Add more sound effects (shoot, explosion)
Persist high scores
Implement multiple difficulty levels
Create new alien formations or boss waves

🤝 Contribution
Fork the repo
Create a feature branch (feature/new-animation)
Commit and push changes
Open a pull request.