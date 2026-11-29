<div align="center">
	<img src="src/main/resources/images/logo_escoffier.png" alt="Escoffier logo" width="140" style="display: block; margin: 0 auto 4px;">
	<h1 style="margin: 0 0 2px;">Escoffier</h1>
	<h4 style="margin: 0;">Cooking Management App</h4>
</div>

## About

Escoffier is a desktop application for organizing recipes and everyday kitchen inventory. It lets users save recipes with their ingredients and instructions, track ingredient quantities and expiration dates, and prepare a grocery list from items in their inventory.

When a recipe is cooked, Escoffier checks that the required ingredients are available and updates the inventory by deducting the quantities specified in the recipe. Application data is stored locally on the user's computer.

## Prerequisites

- **To run the Windows release:** Java 21 or newer.
- **To build from source:** JDK 17 or newer and Apache Maven.

## Installation

### Run from Source

Clone the repository and switch to the project directory:

```bash
git clone https://github.com/Ikkaru/Escoffier.git
cd Escoffier
```

Start the application with Maven:

```bash
mvn clean javafx:run
```

### Run a Release JAR

Download the latest Windows JAR from [GitHub Releases](https://github.com/Ikkaru/Escoffier/releases/latest). Open the downloaded file to launch it, or run it from a terminal:

```bash
java -jar <filename>.jar
```

### Build a Release JAR

From the project directory, create the executable JAR with:

```bash
mvn clean package -DskipTests
```

## Design System

<div align="center">
	<iframe style="border: 1px solid rgba(0, 0, 0, 0.1);" width="800" height="450" src="https://embed.figma.com/design/32KdPBfXsQ4D7Kw1WK6zBj/Escoffier?node-id=24-2&embed-host=share" allowfullscreen></iframe>
</div>

[Open the design system in Figma](https://www.figma.com/design/32KdPBfXsQ4D7Kw1WK6zBj/Escoffier?node-id=24-2)

## Application Screenshots

| Home | Recipe Collection |
| --- | --- |
| <img src="docs/img/Screenshot%202026-11-29%20192559.png" alt="Escoffier home screen" width="220"> | <img src="docs/img/Screenshot%202026-11-29%20192602.png" alt="Recipe collection screen" width="220"> |

| Ingredient Inventory | Recipe Details |
| --- | --- |
| <img src="docs/img/Screenshot%202026-11-29%20192604.png" alt="Ingredient inventory screen" width="220"> | <img src="docs/img/Screenshot%202026-11-29%20192623.png" alt="Recipe details screen" width="220"> |

| Cooking Steps |
| --- |
| <img src="docs/img/Screenshot%202026-11-29%20192635.png" alt="Cooking steps screen" width="220"> |

## Contributors

<div align="center">
	<span style="display: inline-block; width: 220px; text-align: center;"><strong>Rona Humaira</strong><br>L0125030</span>
	<span style="display: inline-block; width: 220px; text-align: center;"><strong>M.Affan Rifiqi Hanifa</strong><br>L0125086</span>
	<span style="display: inline-block; width: 220px; text-align: center;"><strong>Ikhsan Raditya P.</strong><br>L0125086</span>
</div>

## License

This project is licensed under the GNU General Public License v3.0 only. See [LICENSE](LICENSE) for the full license text.


