# PLC Guide

The PLC Controller is a node-based programmable logic controller. Programs are
built in a visual editor and drive the controller's redstone output.

## Opening the editor

- Right-click a **PLC Controller**, or
- Aim at a controller with a **PLC Programmer** and use it.

![PLC Node Editor](images/plc-editor.png)

![PLC Editor (in-game)](images/ingame/plc-gui.png)

## Editing

- **Add \<node\>** buttons create nodes. New nodes get the next free ID.
- Click a node in the right-hand list to select it.
- **Param - / Param +** changes the selected node's parameter (clamped 0–100).
- **Input 0 / Input 1: next source** cycles which other node feeds that input
  (`-1` = no input).
- **Remove selected** deletes the selected node.
- **Send program** uploads the program to the controller. The program is saved
  in the block entity and persists.

## Node types (21)

| Node | Inputs | Default param | Behaviour |
|---|---|---|---|
| INPUT_REDSTONE | 0 | — | Reads redstone signal from below the controller |
| CONSTANT | 0 | 15 | Fixed output value (param) |
| AND / OR / XOR / NAND / NOR / XNOR | 2 | — | Boolean logic on inputs |
| NOT | 1 | — | Inverts input |
| COMPARATOR | 2 | — | Compares inputs |
| ADD / SUBTRACT | 2 | — | Arithmetic on inputs |
| THRESHOLD | 1 | — | Triggers when input passes param |
| COUNTER | 2 (uses input 0) | 5 | Counts events |
| TIMER | 0 | 20 | Time-based pulse |
| DELAY | 1 | 10 | Delays input |
| BUFFER | 1 | — | Passes input through |
| PULSE | 1 | — | Single-tick pulse |
| RANDOM | 0 | — | Random value |
| SR_LATCH | 2 | — | Set/reset latch |
| OUTPUT | 2 | — | Drives the controller's redstone signal |

## Example

Wire `INPUT_REDSTONE` (id 1) → `AND` (id 2) → `OUTPUT` (id 3), and feed the
AND's second input from a `CONSTANT` 15 node. The controller outputs the AND
result as redstone whenever it receives input.

![PLC Logic Diagram](images/plc-logic-diagram.png)

## Notes

- The controller evaluates every tick when it has a non-empty program.
- `OUTPUT` value is clamped to 0–15 (analog redstone).
- Programs are stored per-controller; each controller runs its own program.
