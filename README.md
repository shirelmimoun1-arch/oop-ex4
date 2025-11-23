# Pepse Game (OOP Ex4)  
**Course:** Object-Oriented Programming — Exercise 4  
**Repository:** [oop-ex4](https://github.com/shirelmimoun1-arch/oop-ex4)  
**Authors:** Shirel Mimoun and Talia Cohen

---

## 🎮 Project Overview  
“Pepse Game” is the implementation of a 2D game engine built as part of OOP Exercise 4. 
This project is designed to demonstrate and practice object-oriented design patterns, 
game loop management, resource loading, collision detection, and rendering using Java.

The engine allows creation of game levels composed of sprites, animations, 
physics interactions and simple AI behaviors, aiming to provide a reusable framework for 2D game development.

---

## 🧱 Features  
- A main game loop with update-render separation (logic vs. drawing).  
- Sprite management: loading images / animations from resources.  
- Collision detection and response between game objects (e.g., player, enemies, obstacles).  
- Level layout defined via external data (e.g., text or JSON) for flexibility.  
- Input handling (keyboard/mouse) for controlling the player object.  
- Basic AI behavior: enemies that patrol or follow the player when in range.  
- Resource cleanup and memory safety considerations (using Java’s object-oriented features).  

---

## 🖥️ Technologies & Architecture  
- **Language:** Java   
- **Build system:** Plain Java + IntelliJ IDEA  
- **Packages & structure:**  
  - `engine`: core game loop, rendering, resource manager  
  - `gameobjects`: classes for player, enemies, obstacles  
  - `input`: keyboard/mouse event handling  
  - `levels`: level loader and layout parser  
  - `utils`: helper classes (e.g., vector math, collision utilities)  
- **Design patterns used:**  
  - Factory or Builder for creating game objects  
  - Observer for input events  
  - Singleton for resource/asset manager  
  - Strategy for AI behaviors  

---

## 🚀 How to Run  
1. Clone this repository:  
   ```bash
   git clone https://github.com/shirelmimoun1-arch/oop-ex4.git
